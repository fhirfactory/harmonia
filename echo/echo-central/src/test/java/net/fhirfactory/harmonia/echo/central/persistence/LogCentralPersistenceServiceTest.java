/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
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

/** Exercises JDBC transaction classification, retained responsibility, bounded pressure and evidence-gated loss. */
class LogCentralPersistenceServiceTest {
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
    void confirmedRollbackAndLaterCommitRemainSeparateAttempts() throws Exception {
        TestDataSource dataSource = new TestDataSource(new Fault(false, true, false, false));
        persistence = start(dataSource, 2, 1, Duration.ofMillis(10), (evidence, state) -> Optional.empty());
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));

        PersistenceAttempt rollback = attempts.poll(2, TimeUnit.SECONDS);
        PersistenceAttempt commit = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(rollback);
        assertNotNull(commit);
        assertEquals(DeliveryOutcome.ROLLED_BACK, rollback.outcome());
        assertEquals(DeliveryOutcome.COMMITTED, commit.outcome());
        assertEquals(event.eventId(), rollback.eventId());
        assertEquals(event.eventId(), commit.eventId());
        assertFalse(rollback.attemptId().equals(commit.attemptId()));
        assertEquals(1, dataSource.rollbackCount.get());
        assertEquals(1, dataSource.confirmedCommitCount.get());
        awaitPendingCount(0);
    }

    @Test
    void uncertainCommitIsNotRewrittenWhenASeparateReplayCommits() throws Exception {
        TestDataSource dataSource = new TestDataSource(new Fault(false, false, false, true));
        persistence = start(dataSource, 1, 1, Duration.ofMillis(10), (evidence, state) -> Optional.empty());
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));

        PersistenceAttempt uncertain = attempts.poll(2, TimeUnit.SECONDS);
        PersistenceAttempt replay = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(uncertain);
        assertNotNull(replay);
        assertEquals(DeliveryOutcome.INDETERMINATE, uncertain.outcome());
        assertEquals(DeliveryOutcome.COMMITTED, replay.outcome());
        assertEquals(event.eventId(), uncertain.eventId());
        assertEquals(event.eventId(), replay.eventId());
        assertFalse(uncertain.attemptId().equals(replay.attemptId()));
        assertEquals(1, dataSource.confirmedCommitCount.get());
        awaitPendingCount(0);
    }

    @Test
    void unavailableConnectionStaysPendingAndRecoversWithoutFalseRollback() throws Exception {
        TestDataSource dataSource = new TestDataSource(new Fault(true, false, false, false));
        persistence = start(dataSource, 1, 1, Duration.ofMillis(10), (evidence, state) -> Optional.empty());
        LogEvent event = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, event));

        PersistenceAttempt unavailable = attempts.poll(2, TimeUnit.SECONDS);
        PersistenceAttempt committed = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(unavailable);
        assertNotNull(committed);
        assertEquals(DeliveryOutcome.PENDING, unavailable.outcome());
        assertEquals(DeliveryOutcome.COMMITTED, committed.outcome());
        assertEquals(0, dataSource.rollbackCount.get());
        awaitPendingCount(0);
    }

    @Test
    void inFlightBatchCountsAgainstCapacityUntilCommit() throws Exception {
        CountDownLatch commitEntered = new CountDownLatch(1);
        CountDownLatch allowCommit = new CountDownLatch(1);
        TestDataSource dataSource = new TestDataSource(new Fault(false, false, false, false),
                commitEntered, allowCommit);
        persistence = start(dataSource, 1, 1, Duration.ofMillis(10), (evidence, state) -> Optional.empty());
        LogEvent first = event();

        assertTrue(TestSatelliteAttestations.admit(persistence, first));
        assertTrue(commitEntered.await(2, TimeUnit.SECONDS));
        assertFalse(TestSatelliteAttestations.admit(persistence, event()));
        allowCommit.countDown();
        PersistenceAttempt committed = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(committed);
        assertEquals(DeliveryOutcome.COMMITTED, committed.outcome());
        awaitPendingCount(0);
        assertTrue(TestSatelliteAttestations.admit(persistence, event()));
        assertNotNull(attempts.poll(2, TimeUnit.SECONDS));
        awaitPendingCount(0);
    }

    @Test
    void rollbackFailureRemainsIndeterminateUntilASeparateCommit() throws Exception {
        TestDataSource dataSource = new TestDataSource(new Fault(false, true, true, false));
        persistence = start(dataSource, 1, 1, Duration.ofMillis(10), (evidence, state) -> Optional.empty());

        assertTrue(TestSatelliteAttestations.admit(persistence, event()));

        PersistenceAttempt uncertain = attempts.poll(2, TimeUnit.SECONDS);
        PersistenceAttempt committed = attempts.poll(2, TimeUnit.SECONDS);
        assertNotNull(uncertain);
        assertNotNull(committed);
        assertEquals(DeliveryOutcome.INDETERMINATE, uncertain.outcome());
        assertEquals(DeliveryOutcome.COMMITTED, committed.outcome());
        awaitPendingCount(0);
    }

    @Test
    void permanentLossRequiresIndependentPositiveEvidence() throws Exception {
        TestDataSource dataSource = new TestDataSource(new Fault(false, true, false, false));
        UUID positiveEvidenceId = UUID.fromString("123e4567-e89b-42d3-a456-426614174099");
        LogEvent event = event();
        FixtureRecoveryWitness witness = new FixtureRecoveryWitness(new FixtureRecoveryWitness.Facts(event.eventId(),
                event.originatingNodeId(), positiveEvidenceId, NOW, NOW, true, true, true,
                false, false, false, false, 1));
        LossEvidenceVerifier verifier = (evidence, state) -> evidence.evidenceId().equals(positiveEvidenceId)
                ? witness.assess(evidence, state) : Optional.empty();
        ByteArrayOutputStream console = new ByteArrayOutputStream();
        PrintStream originalError = System.err;
        System.setErr(new PrintStream(console, true, StandardCharsets.UTF_8));
        PersistenceAttemptListener primaryChannel = new PersistenceAttemptListener() {
            @Override
            public void onAttempt(PersistenceAttempt attempt) {
                attempts.add(attempt);
            }

            @Override
            public boolean onLossReport(LossReport report) {
                throw new IllegalStateException("SYNTHETIC_MRN_MARKER");
            }
        };
        persistence = start(dataSource, 1, 1, Duration.ofSeconds(1), verifier, primaryChannel);

        try {
            assertTrue(TestSatelliteAttestations.admit(persistence, event));
            PersistenceAttempt rollback = attempts.poll(2, TimeUnit.SECONDS);
            assertNotNull(rollback);
            assertEquals(DeliveryOutcome.ROLLED_BACK, rollback.outcome());
            awaitNotWriting(event.eventId());
            assertFalse(persistence.confirmPermanentLoss(new LossEvidence(event.eventId(),
                    UUID.fromString("123e4567-e89b-42d3-a456-426614174098"), NOW)));
            assertEquals(1, persistence.pendingCount());
            assertTrue(persistence.confirmPermanentLoss(new LossEvidence(event.eventId(), positiveEvidenceId, NOW)));

            PersistenceAttempt loss = attempts.poll(2, TimeUnit.SECONDS);
            assertNotNull(loss);
            assertEquals(DeliveryOutcome.CONFIRMED_LOSS, loss.outcome());
            awaitPendingCount(0);
            assertEquals(1, persistence.lossReports().size());
            LossReport report = persistence.lossReports().getFirst();
            assertEquals(event.eventId(), report.eventId());
            assertEquals(event.originatingNodeId(), report.originatingNodeId());
            assertEquals(LossBasis.VERIFIED_NO_RECOVERABLE_COPY, report.basis());
            assertTrue(report.observedOutcomes().contains(DeliveryOutcome.ROLLED_BACK));
            assertTrue(console.toString(StandardCharsets.UTF_8).contains("HARMONIA_ECHO_CONFIRMED_LOSS"));
            assertFalse(console.toString(StandardCharsets.UTF_8).contains("SYNTHETIC_MRN_MARKER"));
        } finally {
            System.setErr(originalError);
        }
    }


    private LogCentralPersistenceService start(TestDataSource dataSource, int capacity, int batchSize,
                                               Duration retryDelay, LossEvidenceVerifier lossVerifier) {
        return start(dataSource, capacity, batchSize, retryDelay, lossVerifier, attempts::add);
    }

    private LogCentralPersistenceService start(TestDataSource dataSource, int capacity, int batchSize,
                                               Duration retryDelay, LossEvidenceVerifier lossVerifier,
                                               PersistenceAttemptListener listener) {
        LogCentralPersistenceService service = new LogCentralPersistenceService(dataSource, capacity, batchSize, 1,
                retryDelay, Clock.fixed(NOW, ZoneOffset.UTC), listener, lossVerifier);
        service.start();
        return service;
    }

    private static LogEvent event() {
        return new LogEventFactory(NODE_ID, Clock.fixed(NOW, ZoneOffset.UTC)).create(LogSeverity.ERROR,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private void awaitNotWriting(UUID eventId) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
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
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (System.nanoTime() < deadline) {
            if (persistence.pendingCount() == expected) {
                return;
            }
            Thread.sleep(2);
        }
        throw new AssertionError("pending event count did not reach its expected value");
    }

    record Fault(boolean connectionFailure, boolean executeFailure, boolean rollbackFailure, boolean commitUnknown) {
    }

    static final class TestDataSource implements DataSource {
        private final List<Fault> faults;
        private final boolean alwaysConnectionFailure;
        private final AtomicInteger connectionCalls = new AtomicInteger();
        private final AtomicInteger rollbackCount = new AtomicInteger();
        private final AtomicInteger confirmedCommitCount = new AtomicInteger();
        private final CountDownLatch commitEntered;
        private final CountDownLatch allowCommit;

        TestDataSource(Fault... faults) {
            this(List.of(faults), false, new CountDownLatch(0), new CountDownLatch(0));
        }

        TestDataSource(boolean alwaysConnectionFailure) {
            this(List.of(), alwaysConnectionFailure, new CountDownLatch(0), new CountDownLatch(0));
        }

        TestDataSource(Fault fault, CountDownLatch commitEntered, CountDownLatch allowCommit) {
            this(List.of(fault), false, commitEntered, allowCommit);
        }

        TestDataSource(List<Fault> faults, boolean alwaysConnectionFailure,
                       CountDownLatch commitEntered, CountDownLatch allowCommit) {
            this.faults = new ArrayList<>(faults);
            this.alwaysConnectionFailure = alwaysConnectionFailure;
            this.commitEntered = commitEntered;
            this.allowCommit = allowCommit;
        }

        @Override
        public Connection getConnection() throws SQLException {
            int call = connectionCalls.getAndIncrement();
            Fault fault = call < faults.size() ? faults.get(call) : new Fault(false, false, false, false);
            if (alwaysConnectionFailure || fault.connectionFailure()) {
                throw new SQLException("synthetic connection unavailable");
            }
            return proxy(Connection.class, new ConnectionHandler(fault));
        }

        @Override
        public Connection getConnection(String username, String password) throws SQLException {
            return getConnection();
        }

        @Override
        public java.io.PrintWriter getLogWriter() {
            return null;
        }

        @Override
        public void setLogWriter(java.io.PrintWriter out) {
        }

        @Override
        public void setLoginTimeout(int seconds) {
        }

        @Override
        public int getLoginTimeout() {
            return 0;
        }

        @Override
        public java.util.logging.Logger getParentLogger() {
            return java.util.logging.Logger.getGlobal();
        }

        @Override
        public <T> T unwrap(Class<T> iface) throws SQLException {
            throw new SQLException("not a wrapper");
        }

        @Override
        public boolean isWrapperFor(Class<?> iface) {
            return false;
        }

        private final class ConnectionHandler implements InvocationHandler {
            private final Fault fault;

            private ConnectionHandler(Fault fault) {
                this.fault = fault;
            }

            @Override
            public Object invoke(Object proxy, Method method, Object[] arguments) throws Throwable {
                return switch (method.getName()) {
                    case "setAutoCommit", "close" -> null;
                    case "prepareStatement" -> proxy(PreparedStatement.class, new StatementHandler(fault));
                    case "commit" -> commit(fault);
                    case "rollback" -> rollback(fault);
                    case "isClosed" -> false;
                    case "getAutoCommit" -> false;
                    case "isWrapperFor" -> false;
                    case "unwrap" -> throw new SQLException("not a wrapper");
                    default -> defaultValue(method.getReturnType());
                };
            }
        }

        private Object commit(Fault fault) throws SQLException {
            commitEntered.countDown();
            try {
                allowCommit.await(2, TimeUnit.SECONDS);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                throw new SQLException("synthetic commit gate interrupted");
            }
            if (fault.commitUnknown()) {
                throw new SQLException("synthetic commit response lost");
            }
            confirmedCommitCount.incrementAndGet();
            return null;
        }

        private Object rollback(Fault fault) throws SQLException {
            if (fault.rollbackFailure()) {
                throw new SQLException("synthetic rollback unresolved");
            }
            rollbackCount.incrementAndGet();
            return null;
        }

        private final class StatementHandler implements InvocationHandler {
            private final Fault fault;
            private int batchSize;

            private StatementHandler(Fault fault) {
                this.fault = fault;
            }

            @Override
            public Object invoke(Object proxy, Method method, Object[] arguments) throws Throwable {
                return switch (method.getName()) {
                    case "setObject", "setTimestamp", "setString", "setBytes", "setInt", "close" -> null;
                    case "addBatch" -> {
                        batchSize++;
                        yield null;
                    }
                    case "executeBatch" -> {
                        if (fault.executeFailure()) {
                            throw new SQLException("synthetic statement execution failed");
                        }
                        int[] counts = new int[batchSize];
                        java.util.Arrays.fill(counts, 1);
                        yield counts;
                    }
                    case "isClosed" -> false;
                    case "isWrapperFor" -> false;
                    case "unwrap" -> throw new SQLException("not a wrapper");
                    default -> defaultValue(method.getReturnType());
                };
            }
        }

        private static <T> T proxy(Class<T> type, InvocationHandler handler) {
            return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
        }

        private static Object defaultValue(Class<?> type) {
            if (!type.isPrimitive() || type == void.class) {
                return null;
            }
            if (type == boolean.class) {
                return false;
            }
            if (type == char.class) {
                return '\0';
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            if (type == float.class) {
                return 0.0f;
            }
            return 0.0d;
        }
    }
}