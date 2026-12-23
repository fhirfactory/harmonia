/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import org.junit.jupiter.api.Test;

/** Verifies event-keyed report reuse, retained uncertainty and bounded emitted eviction. */
class BoundedLossReportRegisterTest {
    @Test
    void retainsUnemittedReportsAndEvictsOnlyTheOldestEmittedReport() {
        BoundedLossReportRegister register = new BoundedLossReportRegister(2);
        LossReport emitted = report("c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6",
                "223e4567-e89b-42d3-a456-426614174001");
        LossReport firstUnemitted = report("9e7d6c5b-a4f3-4e2d-b1c0-f9e8d7c6b5a4",
                "223e4567-e89b-42d3-a456-426614174002");
        LossReport secondUnemitted = report("a4b5c6d7-e8f9-4012-8345-6789abcdef01",
                "223e4567-e89b-42d3-a456-426614174003");
        LossReport afterEviction = report("f1e2d3c4-b5a6-4789-8abc-def012345678",
                "223e4567-e89b-42d3-a456-426614174004");

        assertEquals(emitted, register.retainOrGet(emitted).orElseThrow());
        assertTrue(register.markEmitted(emitted.eventId()));
        assertEquals(firstUnemitted, register.retainOrGet(firstUnemitted).orElseThrow());
        assertEquals(firstUnemitted, register.retainOrGet(report("b4c5d6e7-f8a9-4012-8345-6789abcdef02",
                firstUnemitted.eventId().toString())).orElseThrow());
        assertEquals(secondUnemitted, register.retainOrGet(secondUnemitted).orElseThrow());
        assertEquals(1, register.evictedEmittedReports());
        assertEquals(List.of(firstUnemitted, secondUnemitted), register.snapshot());
        assertFalse(register.retainOrGet(afterEviction).isPresent());

        assertEquals(firstUnemitted, register.find(firstUnemitted.eventId()).orElseThrow());
        assertEquals(List.of(secondUnemitted, firstUnemitted), register.snapshot());
        assertEquals(1, register.evictedEmittedReports());
    }

    @Test
    void replayAccessKeepsAHotEventRetainedUntilCapacityDistinctReportsIntervene() {
        BoundedLossReportRegister register = new BoundedLossReportRegister(3);
        LossReport hot = report("c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6",
                "223e4567-e89b-42d3-a456-426614174001");
        retainAndEmit(register, hot);
        retainAndEmit(register, report("9e7d6c5b-a4f3-4e2d-b1c0-f9e8d7c6b5a4",
                "223e4567-e89b-42d3-a456-426614174002"));
        retainAndEmit(register, report("a4b5c6d7-e8f9-4012-8345-6789abcdef01",
                "223e4567-e89b-42d3-a456-426614174003"));

        register.find(hot.eventId());
        List<String> replayChurnIds = List.of("f1e2d3c4-b5a6-4789-8abc-def012345678",
                "b4c5d6e7-f8a9-4012-8345-6789abcdef02", "d4e5f6a7-b8c9-4012-8345-6789abcdef03");
        for (int index = 0; index < replayChurnIds.size(); index++) {
            retainAndEmit(register, report("323e4567-e89b-42d3-a456-42661417400" + (index + 1),
                    replayChurnIds.get(index)));
            assertTrue(register.find(hot.eventId()).isPresent());
        }

        List<String> postAccessIds = List.of("e5f6a7b8-c9d0-4123-8456-789abcdef013",
                "f6a7b8c9-d0e1-4234-8567-89abcdef0124", "a7b8c9d0-e1f2-4345-8678-9abcdef01235");
        for (int index = 0; index < postAccessIds.size(); index++) {
            retainAndEmit(register, report("423e4567-e89b-42d3-a456-42661417400" + (index + 1),
                    postAccessIds.get(index)));
        }

        assertTrue(register.find(hot.eventId()).isEmpty());
        LossReport renewed = report("523e4567-e89b-42d3-a456-426614174001", hot.eventId().toString());
        assertEquals(renewed, register.retainOrGet(renewed).orElseThrow());
        assertNotEquals(hot.reportId(), renewed.reportId());
    }

    private static void retainAndEmit(BoundedLossReportRegister register, LossReport report) {
        assertEquals(report, register.retainOrGet(report).orElseThrow());
        assertTrue(register.markEmitted(report.eventId()));
    }

    private static LossReport report(String reportId, String eventId) {
        return new LossReport(UUID.fromString(reportId),
                UUID.fromString(eventId),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174010"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174011"),
                LossBasis.VERIFIED_NO_RECOVERABLE_COPY, Instant.EPOCH, Instant.EPOCH, 1, 1,
                DeliveryOutcome.ROLLED_BACK, Set.of(DeliveryOutcome.ROLLED_BACK));
    }
}
