/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Sender, replay, and scope checks for process-local protected PostgreSQL probe batches. */
class PostgresProbeEvidenceRegistryTest {
    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");
    private static final Set<String> MEMBERS = Set.of("pg-primary", "pg-standby");
    private static final Set<String> CENTRALS = Set.of("central-a", "central-b");

    @Test
    @DisplayName("KYBERNETES-HALT-0002.02 probe batch wire data retains member roles and timelines")
    void protectedProbeBatchRoundTrips() {
        PostgresProbeBatch original = batch("central-a", "Harmonia", NOW, 8);

        assertEquals(original, PostgresProbeBatch.fromWireMap(original.toWireMap()));
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.02 only mapped current Central probe batches are accepted")
    void registryRejectsSenderReplayAndScopeMismatch() {
        PostgresProbeEvidenceRegistry registry = new PostgresProbeEvidenceRegistry("Harmonia", MEMBERS,
                CENTRALS, Duration.ofSeconds(5), Clock.fixed(NOW, ZoneOffset.UTC));
        PostgresProbeBatch current = batch("central-a", "Harmonia", NOW, 8);
        assertTrue(registry.accept("central-a", current));
        assertFalse(registry.accept("central-b", current));
        assertFalse(registry.accept("central-a", batch("central-a", "Other", NOW, 8)));
        assertFalse(registry.accept("central-a", batch("central-a", "Harmonia", NOW.minusSeconds(6), 8)));
        assertFalse(registry.accept("central-a", batch("central-a", "Harmonia", NOW.minusSeconds(1), 8)));
        assertEquals(2, registry.currentEvidence().size());
    }

    private static PostgresProbeBatch batch(String centralId, String scope, Instant at, long timeline) {
        List<DatabaseMemberEvidence> evidence = List.of(
                new DatabaseMemberEvidence(scope, "pg-primary", centralId, true, true, true,
                        DatabaseMemberRole.PRIMARY, timeline, false, at, at.plusSeconds(5), true),
                new DatabaseMemberEvidence(scope, "pg-standby", centralId, true, true, false,
                        DatabaseMemberRole.STANDBY, timeline, false, at, at.plusSeconds(5), true));
        return new PostgresProbeBatch(centralId, scope, at, evidence);
    }
}