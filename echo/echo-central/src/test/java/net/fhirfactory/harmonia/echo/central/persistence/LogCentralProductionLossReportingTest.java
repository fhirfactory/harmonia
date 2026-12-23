/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import javax.sql.DataSource;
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

/**
 * C3.4 regression for Candidate 002 review B7. It drives the production {@link LogCentralPersistenceService} writer
 * through scripted JDBC outcomes and an explicit fixture recovery witness, without the test calling
 * {@code confirmPermanentLoss}. Only an evidence-supported permanent-loss assessment may produce the PHI-safe
 * qualified report and release responsibility; commit, rollback with a recoverable copy, indeterminate commit,
 * temporary outage, retry exhaustion and a missing row alone must not.
 *
 * <p>Fixture limit: the witness stipulates its facts. These tests do not prove that an actual PostgreSQL HA pair
 * was permanently unrecoverable; they prove the production reporting path consumes such evidence correctly.</p>
 */
class LogCentralProductionLossReportingTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private final AtomicReference<Mode> mode = new AtomicReference<>(Mode.ROLLBACK);
    private final List<PersistenceAttempt> attempts = new CopyOnWriteArrayList<>();
    private final List<LossReport> primaryReports = new CopyOnWriteArrayList<>();
    private final AtomicInteger primaryEmissionAttempts = new AtomicInteger();
    private LogCentralPersistenceService persistence;

    @AfterEach
    void tearDown() {
        mode.set(Mode.COMMIT);
        if (persistence != null) {
            persistence.close();
        }
    }

    @Test
    void evidenceSupportedPermanentLossIsReportedByTheProductionWriterPath() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> state.latestOutcome() == DeliveryOutcome.ROLLED_BACK
                ? LossBasis.VERIFIED_NO_RECOVERABLE_COPY : LossBasis.INDETERMINATE_UNRECONCILED, 0);
        persistence = start(witness, true, 4);
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));

        await(() -> persistence.pendingCount() == 0, "accepted event was not released by qualified loss");
        assertEquals(1, persistence.lossReports().size());
        LossReport report = persistence.lossReports().getFirst();
        assertEquals(event.eventId(), report.eventId());
        assertEquals(LossBasis.VERIFIED_NO_RECOVERABLE_COPY, report.basis());
        assertTrue(report.observedOutcomes().contains(DeliveryOutcome.ROLLED_BACK));
        assertEquals(List.of(report), primaryReports);
        assertTrue(attempts.stream().anyMatch(attempt -> attempt.outcome() == DeliveryOutcome.CONFIRMED_LOSS
                && attempt.eventId().equals(event.eventId())));
        assertEquals(1L, persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
    }

    @Test
    void replayAfterQualifiedLossReusesItsReportWithoutReleasingCapacityTwice() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        persistence = start(witness, true, 1);
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        await(() -> persistence.pendingCount() == 0, "first accepted responsibility was not released");
        assertEquals(1, persistence.statistics().capacityAvailable());
        assertEquals(1, primaryReports.size());
        LossReport original = primaryReports.getFirst();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        await(() -> persistence.pendingCount() == 0, "replayed responsibility was not released");

        assertEquals(1, primaryReports.size());
        assertEquals(original, persistence.lossReports().getFirst());
        assertEquals(1, persistence.statistics().capacityAvailable());
        assertEquals(2L, persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
    }

    @Test
    void replayTerminalTimestampDoesNotPrecedeItsOwnRollback() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        persistence = start(witness, true, 1);
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        await(() -> persistence.pendingCount() == 0, "initial responsibility was not released");
        Instant originalVerification = primaryReports.getFirst().verifiedAt();
        Thread.sleep(20);

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        await(() -> persistence.pendingCount() == 0, "replayed responsibility was not released");

        List<PersistenceAttempt> eventAttempts = attempts.stream()
                .filter(attempt -> attempt.eventId().equals(event.eventId())).toList();
        PersistenceAttempt replayRollback = eventAttempts.get(eventAttempts.size() - 2);
        PersistenceAttempt replayTerminal = eventAttempts.getLast();
        assertEquals(DeliveryOutcome.ROLLED_BACK, replayRollback.outcome());
        assertEquals(DeliveryOutcome.CONFIRMED_LOSS, replayTerminal.outcome());
        assertTrue(replayRollback.observedAt().isAfter(originalVerification));
        assertFalse(replayTerminal.observedAt().isBefore(replayRollback.observedAt()),
                "replay terminal observation precedes its own rollback");
        assertEquals(1, primaryReports.size(), "same-process replay reuses its emitted report");
        assertEquals(1, persistence.statistics().capacityAvailable());
    }

    @Test
    void boundedRecreationAllowsOneDuplicatePerLifecycleButStartupAndReplayDoNotMultiplyReports() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        LogEvent event = event();
        List<UUID> reportIds = new ArrayList<>();

        for (int lifecycle = 0; lifecycle < 3; lifecycle++) {
            if (persistence != null) {
                persistence.close();
            }
            attempts.clear();
            mode.set(Mode.ROLLBACK);
            int reportsBeforeStartup = primaryReports.size();
            persistence = start(witness, true, 1);
            assertEquals(reportsBeforeStartup, primaryReports.size(), "startup alone cannot recreate a report");

            for (int replay = 0; replay < (lifecycle == 2 ? 5 : 1); replay++) {
                assertTrue(TestSatelliteAttestations.admit(persistence, event));
                await(() -> persistence.pendingCount() == 0, "qualified replay was not terminally released");
                assertEquals(1, persistence.statistics().capacityAvailable());
            }

            assertEquals(reportsBeforeStartup + 1, primaryReports.size(),
                    "one service lifecycle may emit at most one report for the retained event");
            LossReport report = primaryReports.getLast();
            assertEquals(event.eventId(), report.eventId());
            reportIds.add(report.reportId());
            assertEquals(lifecycle == 2 ? 5L : 1L,
                    persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
        }

        assertEquals(3, reportIds.size());
        assertEquals(3, reportIds.stream().distinct().count(), "restart duplicates remain bounded by recreations");
    }

    @Test
    void explicitConfirmationCannotCompeteAfterAutomaticReportBeforeTerminalRelease() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        AtomicBoolean explicitAttempted = new AtomicBoolean();
        AtomicBoolean duplicateAccepted = new AtomicBoolean();
        persistence = start(witness, true, 1, attempt -> {
            if (attempt.outcome() == DeliveryOutcome.CONFIRMED_LOSS
                    && explicitAttempted.compareAndSet(false, true)) {
                duplicateAccepted.set(persistence.confirmPermanentLoss(new LossEvidence(attempt.eventId(),
                        UUID.randomUUID(), Instant.now())));
            }
        });
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        await(() -> persistence.pendingCount() == 0, "automatic loss disposition did not release its event");

        assertTrue(explicitAttempted.get());
        assertFalse(duplicateAccepted.get());
        assertFalse(persistence.confirmPermanentLoss(new LossEvidence(event.eventId(), UUID.randomUUID(),
                Instant.now())));
        assertEquals(1, persistence.lossReports().stream().filter(report -> report.eventId().equals(event.eventId()))
                .count());
        assertEquals(1L, persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
        assertEquals(1, persistence.statistics().capacityAvailable());
    }

    @Test
    void primaryReportFailureUsesTheIndependentEssentialConsole() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        ByteArrayOutputStream console = new ByteArrayOutputStream();
        PrintStream originalError = System.err;
        System.setErr(new PrintStream(console, true, StandardCharsets.UTF_8));
        try {
            persistence = start(witness, false, 4);
            LogEvent event = event();

            assertTrue(TestSatelliteAttestations.admit(persistence, event));

            await(() -> persistence.pendingCount() == 0, "qualified loss was not released through the alternate");
            String output = console.toString(StandardCharsets.UTF_8);
            assertTrue(output.contains("HARMONIA_ECHO_CONFIRMED_LOSS"));
            assertTrue(output.contains("eventId=" + event.eventId()));
            assertTrue(primaryReports.isEmpty());
        } finally {
            System.setErr(originalError);
        }
    }

    @Test
    void failedPrimaryAndEssentialEmissionRetainsReportAndEventUntilCommit() throws Exception {
        mode.set(Mode.ROLLBACK);
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        PrintStream originalError = System.err;
        System.setErr(new PrintStream(new OutputStream() {
            @Override
            public void write(int value) throws IOException {
                throw new IOException("diagnostic output unavailable");
            }
        }, true, StandardCharsets.UTF_8));
        try {
            persistence = start(witness, false, 4);
            LogEvent event = event();
            assertTrue(TestSatelliteAttestations.admit(persistence, event));

            await(() -> attempts.size() >= 3, "writer did not retry after both report channels failed");

            assertEquals(1, persistence.pendingCount());
            assertEquals(1, persistence.lossReports().size());
            UUID retainedReportId = persistence.lossReports().getFirst().reportId();
            assertTrue(primaryReports.isEmpty());
            mode.set(Mode.COMMIT);
            await(() -> persistence.pendingCount() == 0, "event did not commit after report output recovered");
            assertFalse(persistence.lossReports().stream().anyMatch(report -> report.reportId().equals(retainedReportId)));
        } finally {
            System.setErr(originalError);
        }
        assertTrue(persistence.lossReports().isEmpty());
    }

    @Test
    void automaticReportAttemptsAreCappedAndExplicitConfirmationCanResolveRetainedResponsibility() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        PrintStream originalError = System.err;
        System.setErr(new PrintStream(new OutputStream() {
            @Override
            public void write(int value) throws IOException {
                throw new IOException("diagnostic output unavailable");
            }
        }, true, StandardCharsets.UTF_8));
        try {
            persistence = start(witness, false, 4);
            LogEvent event = event();
            assertTrue(TestSatelliteAttestations.admit(persistence, event));

            await(() -> attempts.size() >= 10, "writer did not continue bounded retries after reporting failed");

            assertEquals(3, primaryEmissionAttempts.get());
            assertEquals(3, witness.requests.get());
            assertEquals(1, persistence.pendingCount());
            assertEquals(1, persistence.lossReports().size());
            LossReport retained = persistence.lossReports().getFirst();
            assertTrue(primaryReports.isEmpty());

            mode.set(Mode.OUTAGE);
            System.setErr(originalError);
            LossEvidence explicitEvidence = new LossEvidence(event.eventId(), UUID.randomUUID(), Instant.now());
            await(() -> persistence.confirmPermanentLoss(explicitEvidence),
                    "explicit confirmation did not resolve after reporting recovered");

            LossReport confirmed = persistence.lossReports().getFirst();
            assertEquals(retained.reportId(), confirmed.reportId());
            assertEquals(retained.reconciliationId(), confirmed.reconciliationId());
            assertEquals(explicitEvidence.observedAt(), confirmed.evidenceObservedAt());
            assertEquals(4, primaryEmissionAttempts.get());
            assertEquals(0, persistence.pendingCount());
            assertEquals(4, persistence.statistics().capacityAvailable());
        } finally {
            System.setErr(originalError);
        }
    }

    @Test
    void temporaryOutageRetryExhaustionAndMissingRowCannotEstablishLoss() throws Exception {
        for (LossBasis basis : List.of(LossBasis.TEMPORARY_INFRASTRUCTURE_IMPAIRMENT, LossBasis.RETRY_EXHAUSTION,
                LossBasis.MISSING_ROW_ONLY, LossBasis.RECOVERABLE_COPY_PRESENT)) {
            attempts.clear();
            mode.set(basis == LossBasis.TEMPORARY_INFRASTRUCTURE_IMPAIRMENT ? Mode.OUTAGE : Mode.ROLLBACK);
            RecordingWitness witness = new RecordingWitness(state -> basis, 0);
            persistence = start(witness, true, 4);
            LogEvent event = event();

            assertTrue(TestSatelliteAttestations.admit(persistence, event));
            await(() -> attempts.size() >= 5, "writer did not retry the impaired event");

            assertEquals(1, persistence.pendingCount(), basis.name());
            assertTrue(persistence.lossReports().isEmpty(), basis.name());
            mode.set(Mode.COMMIT);
            await(() -> persistence.pendingCount() == 0, "recoverable event did not commit after restoration");
            assertTrue(persistence.lossReports().isEmpty(), basis.name());
            assertTrue(primaryReports.isEmpty(), basis.name());
            persistence.close();
            persistence = null;
        }
    }

    @Test
    void indeterminateCommitWithoutCompleteReconciliationCannotEstablishLoss() throws Exception {
        mode.set(Mode.INDETERMINATE);
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 1);
        persistence = start(witness, true, 4);

        assertTrue(TestSatelliteAttestations.admit(persistence, event()));
        await(() -> attempts.size() >= 4, "writer did not retry the indeterminate event");

        assertEquals(1, persistence.pendingCount());
        assertTrue(persistence.lossReports().isEmpty());
        mode.set(Mode.COMMIT);
        await(() -> persistence.pendingCount() == 0, "indeterminate event did not replay after restoration");
        assertTrue(persistence.lossReports().isEmpty());
    }

    @Test
    void confirmedCommitAndUnavailableWitnessNeverProduceLoss() throws Exception {
        mode.set(Mode.COMMIT);
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        persistence = start(witness, true, 4);

        assertTrue(TestSatelliteAttestations.admit(persistence, event()));
        await(() -> persistence.pendingCount() == 0, "committed event was not released");
        assertEquals(0, witness.requests.get());
        assertTrue(persistence.lossReports().isEmpty());
        persistence.close();

        attempts.clear();
        mode.set(Mode.ROLLBACK);
        persistence = start((evidence, state) -> {
            throw new IllegalStateException("SYNTHETIC_MRN_MARKER witness unavailable");
        }, true, 4);
        assertTrue(TestSatelliteAttestations.admit(persistence, event()));
        await(() -> attempts.size() >= 4, "writer did not retry while the witness was unavailable");
        assertEquals(1, persistence.pendingCount());
        assertTrue(persistence.lossReports().isEmpty());
    }

    @Test
    void reportLifecycleRemainsBoundedWithoutBlockingLaterQualifiedLoss() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        persistence = start(witness, true, 512);
        Set<UUID> admitted = ConcurrentHashMap.newKeySet();

        for (int index = 0; index < 300; index++) {
            LogEvent event = event();
            assertTrue(TestSatelliteAttestations.admit(persistence, event));
            admitted.add(event.eventId());
        }

        await(() -> persistence.pendingCount() == 0, "later qualified losses were blocked by retained reports");
        assertEquals(300, primaryReports.size());
        assertEquals(admitted, primaryReports.stream().map(LossReport::eventId)
                .collect(java.util.stream.Collectors.toSet()));
        assertTrue(persistence.lossReports().size() <= 256);
    }

    @Test
    void sameProcessEvictionAndReplayKeepsDuplicateReportsBoundedByAdmissions() throws Exception {
        RecordingWitness witness = new RecordingWitness(state -> LossBasis.VERIFIED_NO_RECOVERABLE_COPY, 0);
        persistence = start(witness, true, 512);
        LogEvent replayed = event();
        int admissions = 0;

        assertTrue(TestSatelliteAttestations.admit(persistence, replayed));
        admissions++;
        await(() -> persistence.pendingCount() == 0, "initial replay responsibility was not released");

        for (int cycle = 0; cycle < 2; cycle++) {
            for (int index = 0; index < 256; index++) {
                assertTrue(TestSatelliteAttestations.admit(persistence, event()));
                admissions++;
            }
            await(() -> persistence.pendingCount() == 0, "churn responsibilities were not released");
            assertFalse(persistence.lossReports().stream().anyMatch(report -> report.eventId().equals(replayed.eventId())));

            assertTrue(TestSatelliteAttestations.admit(persistence, replayed));
            admissions++;
            await(() -> persistence.pendingCount() == 0, "replayed responsibility was not released");
            long replayReports = primaryReports.stream().filter(report -> report.eventId().equals(replayed.eventId()))
                    .map(LossReport::reportId).distinct().count();
            assertTrue(replayReports <= cycle + 2, "reports exceeded replayed accepted responsibilities");
            assertEquals(512, persistence.statistics().capacityAvailable());
        }

        long replayAdmissions = 3;
        long replayReportCount = primaryReports.stream().filter(report -> report.eventId().equals(replayed.eventId()))
                .map(LossReport::reportId).distinct().count();
        assertEquals(replayAdmissions, replayReportCount,
                "bounded repetition after report eviction corresponds one-for-one with new responsibility");
        assertEquals((long) admissions, persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
        int reportsAfterSettling = primaryReports.size();
        Thread.sleep(150);
        assertEquals(reportsAfterSettling, primaryReports.size(), "no report repeats without a new admission");
        assertEquals(0, persistence.pendingCount());
        assertEquals(512, persistence.statistics().capacityAvailable());
    }

    private LogCentralPersistenceService start(LossEvidenceVerifier witness, boolean primaryEmits, int capacity) {
        return start(witness, primaryEmits, capacity, attempt -> { });
    }

    private LogCentralPersistenceService start(LossEvidenceVerifier witness, boolean primaryEmits, int capacity,
                                               java.util.function.Consumer<PersistenceAttempt> attemptObserver) {
        PersistenceAttemptListener listener = new PersistenceAttemptListener() {
            @Override
            public void onAttempt(PersistenceAttempt attempt) {
                attempts.add(attempt);
                attemptObserver.accept(attempt);
            }

            @Override
            public boolean onLossReport(LossReport report) {
                primaryEmissionAttempts.incrementAndGet();
                if (primaryEmits) {
                    primaryReports.add(report);
                }
                return primaryEmits;
            }
        };
        LogCentralPersistenceService service = new LogCentralPersistenceService(dataSource(), capacity,
                Math.min(capacity, 64), 2, Duration.ofMillis(5), Clock.systemUTC(), listener, witness);
        service.start();
        return service;
    }

    private static LogEvent event() {
        return new LogEventFactory(NODE_ID, Clock.systemUTC()).create(LogSeverity.ERROR, LogComponent.APPLICATION,
                LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private static void await(BooleanSupplier condition, String failure) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < deadline) {
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(5);
        }
        throw new AssertionError(failure);
    }

    /** Scripted JDBC fixture; each mode names the transaction phase whose real JDBC outcome is simulated. */
    private DataSource dataSource() {
        return (DataSource) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {DataSource.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getConnection" -> {
                        if (mode.get() == Mode.OUTAGE) {
                            throw new SQLException("synthetic PostgreSQL outage");
                        }
                        yield connection();
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == arguments[0];
                    case "toString" -> "ScriptedDataSource";
                    default -> throw new SQLException("unsupported fixture operation");
                });
    }

    private Connection connection() {
        AtomicInteger rows = new AtomicInteger();
        return (Connection) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "setAutoCommit", "rollback", "close" -> null;
                    case "prepareStatement" -> {
                        if (mode.get() == Mode.ROLLBACK) {
                            throw new SQLException("synthetic statement failure before commit");
                        }
                        yield statement(rows);
                    }
                    case "commit" -> {
                        if (mode.get() == Mode.INDETERMINATE) {
                            throw new SQLException("synthetic lost commit response");
                        }
                        yield null;
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == arguments[0];
                    case "toString" -> "ScriptedConnection";
                    default -> throw new SQLException("unsupported fixture operation");
                });
    }

    private PreparedStatement statement(AtomicInteger rows) {
        return (PreparedStatement) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {PreparedStatement.class}, (proxy, method, arguments) -> switch (method.getName()) {
                    case "setObject", "setTimestamp", "setString", "setBytes", "setInt", "close" -> null;
                    case "addBatch" -> {
                        rows.incrementAndGet();
                        yield null;
                    }
                    case "executeBatch" -> {
                        int[] result = new int[rows.get()];
                        java.util.Arrays.fill(result, 1);
                        yield result;
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == arguments[0];
                    case "toString" -> "ScriptedStatement";
                    default -> throw new SQLException("unsupported fixture operation");
                });
    }

    private enum Mode {
        COMMIT,
        ROLLBACK,
        OUTAGE,
        INDETERMINATE
    }

    /** Fixture witness whose stipulated basis is applied to the production writer's reconciliation request. */
    private static final class RecordingWitness implements LossEvidenceVerifier {
        private final java.util.function.Function<PersistenceEventStatus, LossBasis> basis;
        private final long unreconciledAttempts;
        private final AtomicInteger requests = new AtomicInteger();
        private final List<UUID> evidenceIds = new ArrayList<>();

        private RecordingWitness(java.util.function.Function<PersistenceEventStatus, LossBasis> basis,
                                 long unreconciledAttempts) {
            this.basis = basis;
            this.unreconciledAttempts = unreconciledAttempts;
        }

        @Override
        public synchronized Optional<LossEvidenceAssessment> assess(LossEvidence evidence,
                                                                    PersistenceEventStatus currentState) {
            requests.incrementAndGet();
            assertFalse(evidenceIds.contains(evidence.evidenceId()));
            evidenceIds.add(evidence.evidenceId());
            Instant verifiedAt = Instant.now();
            if (verifiedAt.isBefore(evidence.observedAt())) {
                verifiedAt = evidence.observedAt();
            }
            return Optional.of(new LossEvidenceAssessment(basis.apply(currentState),
                    Math.max(0, currentState.attemptNumber() - unreconciledAttempts), verifiedAt));
        }
    }
}
