/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Exercises fixture-limited STORE-0007 loss bases and keeps component evidence distinct from live loss proof. */
class LogCentralPermanentLossTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");
    private final BlockingQueue<PersistenceAttempt> attempts = new LinkedBlockingQueue<>();
    private LogCentralPersistenceService persistence;

    @AfterEach
    void tearDown() {
        if (persistence != null) {
            persistence.close();
        }
    }

    @Test
    void recoverableRollbackRetainsResponsibilityUntilDuplicateTolerantRecovery() throws Exception {
        LogCentralPersistenceServiceTest.TestDataSource dataSource =
                new LogCentralPersistenceServiceTest.TestDataSource(
                        new LogCentralPersistenceServiceTest.Fault(false, true, false, false));
        LogEvent event = event();
        UUID evidenceId = UUID.randomUUID();
        FixtureRecoveryWitness witness = new FixtureRecoveryWitness(new FixtureRecoveryWitness.Facts(event.eventId(),
                event.originatingNodeId(), evidenceId, NOW, NOW, true, true, true,
                true, false, false, false, 1));
        persistence = start(dataSource, witness);

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        PersistenceAttempt rollback = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(rollback);
        assertEquals(DeliveryOutcome.ROLLED_BACK, rollback.outcome());
        awaitNotWriting(event.eventId());

        assertFalse(persistence.confirmPermanentLoss(new LossEvidence(event.eventId(), evidenceId, NOW)));
        assertEquals(1, persistence.pendingCount());
        PersistenceAttempt replay = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(replay);
        assertEquals(DeliveryOutcome.COMMITTED, replay.outcome());
        assertTrue(persistence.lossReports().isEmpty());
        awaitPendingCount(0);
    }

    @Test
    void retryExhaustionOutageMissingRowAndUnreconciledBasesCannotReleaseWork() throws Exception {
        LogCentralPersistenceServiceTest.TestDataSource dataSource =
                new LogCentralPersistenceServiceTest.TestDataSource(
                        new LogCentralPersistenceServiceTest.Fault(true, false, false, false));
        Map<UUID, LossBasis> bases = Map.of(
                UUID.fromString("123e4567-e89b-42d3-a456-426614174091"), LossBasis.RETRY_EXHAUSTION,
                UUID.fromString("123e4567-e89b-42d3-a456-426614174092"),
                LossBasis.TEMPORARY_INFRASTRUCTURE_IMPAIRMENT,
                UUID.fromString("123e4567-e89b-42d3-a456-426614174093"), LossBasis.MISSING_ROW_ONLY,
                UUID.fromString("123e4567-e89b-42d3-a456-426614174094"),
                LossBasis.INDETERMINATE_UNRECONCILED);
        LossEvidenceVerifier verifier = (evidence, state) -> Optional.of(new LossEvidenceAssessment(
                bases.get(evidence.evidenceId()), state.attemptNumber(), NOW));
        persistence = start(dataSource, verifier);
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        PersistenceAttempt outage = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(outage);
        assertEquals(DeliveryOutcome.PENDING, outage.outcome());
        awaitNotWriting(event.eventId());
        for (UUID evidenceId : bases.keySet()) {
            assertFalse(persistence.confirmPermanentLoss(new LossEvidence(event.eventId(), evidenceId, NOW)));
        }

        PersistenceAttempt recovered = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(recovered);
        assertEquals(DeliveryOutcome.COMMITTED, recovered.outcome());
        assertTrue(persistence.lossReports().isEmpty());
        awaitPendingCount(0);
    }

    @Test
    void indeterminateCommitNeedsACompleteReconciliationWatermarkBeforeLoss() throws Exception {
        LogCentralPersistenceServiceTest.TestDataSource dataSource =
                new LogCentralPersistenceServiceTest.TestDataSource(
                        new LogCentralPersistenceServiceTest.Fault(false, false, false, true));
        LogEvent event = event();
        UUID evidenceId = UUID.randomUUID();
        FixtureRecoveryWitness witness = new FixtureRecoveryWitness(new FixtureRecoveryWitness.Facts(event.eventId(),
                event.originatingNodeId(), evidenceId, NOW, NOW, false, false, false,
                false, false, false, true, 0));
        persistence = start(dataSource, witness);

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        PersistenceAttempt uncertain = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(uncertain);
        assertEquals(DeliveryOutcome.INDETERMINATE, uncertain.outcome());
        awaitNotWriting(event.eventId());
        assertFalse(persistence.confirmPermanentLoss(new LossEvidence(event.eventId(), evidenceId, NOW)));

        PersistenceAttempt replay = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(replay);
        assertEquals(DeliveryOutcome.COMMITTED, replay.outcome());
        assertTrue(replay.attemptNumber() > uncertain.attemptNumber());
        assertTrue(persistence.lossReports().isEmpty());
        awaitPendingCount(0);
    }

    private LogCentralPersistenceService start(LogCentralPersistenceServiceTest.TestDataSource dataSource,
                                               LossEvidenceVerifier verifier) {
        persistence = new LogCentralPersistenceService(dataSource, 1, 1, 1, Duration.ofSeconds(1),
                Clock.fixed(NOW, ZoneOffset.UTC), attempts::add, verifier);
        persistence.start();
        return persistence;
    }

    private static LogEvent event() {
        return new LogEventFactory(NODE_ID, Clock.fixed(NOW, ZoneOffset.UTC)).create(LogSeverity.ERROR,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private void awaitNotWriting(UUID eventId) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (System.nanoTime() < deadline) {
            var status = persistence.status(eventId);
            if (status.isPresent() && !status.get().writing()) {
                return;
            }
            Thread.sleep(2);
        }
        throw new AssertionError("pending event did not reach a recoverable wait state");
    }

    private void awaitPendingCount(int expected) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (System.nanoTime() < deadline) {
            if (persistence.pendingCount() == expected) {
                return;
            }
            Thread.sleep(2);
        }
        throw new AssertionError("pending event count did not reach its expected value");
    }
}