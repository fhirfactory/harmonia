/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import org.junit.jupiter.api.Test;

/** Proves retries refresh retained evidence while preserving the original qualified report identity. */
class PermanentLossCoordinatorTest {
    private static final UUID EVENT_ID = UUID.fromString("223e4567-e89b-42d3-a456-426614174001");
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-10T12:00:10Z");

    @Test
    void retriesRefreshUnemittedEvidenceWithoutChangingReportIdentity() {
        BoundedLossReportRegister register = new BoundedLossReportRegister(4);
        List<LossReport> channelReports = new ArrayList<>();
        AtomicInteger primaryAttempts = new AtomicInteger();
        PersistenceAttemptListener primary = new PersistenceAttemptListener() {
            @Override
            public void onAttempt(PersistenceAttempt attempt) {
            }

            @Override
            public boolean onLossReport(LossReport report) {
                channelReports.add(report);
                return primaryAttempts.incrementAndGet() > 1;
            }
        };
        LossEvidenceVerifier verifier = (evidence, state) -> Optional.of(new LossEvidenceAssessment(
                LossBasis.VERIFIED_NO_RECOVERABLE_COPY, state.attemptNumber(), evidence.observedAt().plusSeconds(1)));
        PermanentLossCoordinator coordinator = new PermanentLossCoordinator(verifier, primary, report -> false,
                register, Clock.fixed(NOW, ZoneOffset.UTC));
        LossEvidence firstEvidence = new LossEvidence(EVENT_ID,
                UUID.fromString("323e4567-e89b-42d3-a456-426614174001"), NOW.minusSeconds(8));
        LossEvidence refreshedEvidence = new LossEvidence(EVENT_ID,
                UUID.fromString("423e4567-e89b-42d3-a456-426614174001"), NOW.minusSeconds(4));

        assertNull(coordinator.confirm(firstEvidence, status(1, DeliveryOutcome.ROLLED_BACK), true, Optional.empty()));
        LossReport original = register.find(EVENT_ID).orElseThrow();
        LossDisposition confirmed = coordinator.confirm(refreshedEvidence, status(2, DeliveryOutcome.INDETERMINATE), true,
                Optional.empty());

        assertNotNull(confirmed);
        assertEquals(original.reportId(), confirmed.report().reportId());
        assertEquals(original.reconciliationId(), confirmed.report().reconciliationId());
        assertEquals(refreshedEvidence.observedAt(), confirmed.report().evidenceObservedAt());
        assertEquals(refreshedEvidence.observedAt().plusSeconds(1), confirmed.report().verifiedAt());
        assertEquals(confirmed.report().verifiedAt(), confirmed.terminalAt());
        assertEquals(2, confirmed.report().attemptNumber());
        assertEquals(2, confirmed.report().reconciledThroughAttemptNumber());
        assertEquals(DeliveryOutcome.INDETERMINATE, confirmed.report().latestOutcome());
        assertEquals(confirmed.report(), channelReports.getLast());
        assertEquals(2, primaryAttempts.get());
        assertTrue(register.emitted(EVENT_ID));
    }

    @Test
    void staleAssessmentCannotSettleAfterTheLatestPersistenceAttempt() {
        BoundedLossReportRegister register = new BoundedLossReportRegister(4);
        LossEvidenceVerifier verifier = (evidence, state) -> Optional.of(new LossEvidenceAssessment(
                LossBasis.VERIFIED_NO_RECOVERABLE_COPY, state.attemptNumber(), NOW.minusSeconds(2)));
        PersistenceAttemptListener primary = new PersistenceAttemptListener() {
            @Override
            public void onAttempt(PersistenceAttempt attempt) {
            }

            @Override
            public boolean onLossReport(LossReport report) {
                return true;
            }
        };
        PermanentLossCoordinator coordinator = new PermanentLossCoordinator(verifier, primary, report -> false,
                register, Clock.fixed(NOW, ZoneOffset.UTC));
        LossEvidence evidence = new LossEvidence(EVENT_ID,
                UUID.fromString("323e4567-e89b-42d3-a456-426614174001"), NOW.minusSeconds(8));

        LossDisposition disposition = coordinator.confirm(evidence, status(2, DeliveryOutcome.ROLLED_BACK), true,
                Optional.of(NOW.minusSeconds(1)));

        assertNull(disposition);
        assertTrue(register.find(EVENT_ID).isEmpty());
    }

    private static PersistenceEventStatus status(long attemptNumber, DeliveryOutcome outcome) {
        return new PersistenceEventStatus(EVENT_ID, NODE_ID, attemptNumber, false, outcome, Set.of(outcome));
    }
}
