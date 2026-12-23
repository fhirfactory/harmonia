/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCache;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseMemberRole;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresMemberProbe;
import net.fhirfactory.harmonia.kybernetes.central.control.KybernetesThemisControlSink;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcRegistrationLeaseReader;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconciler;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Live PostgreSQL tests for target immutability, concurrency, rollback and lost-commit recovery. */
class TargetRevisionStoreLiveIT {
    private static final String NAMESPACE = "urn:harmonia:kybernetes:operational-target-state:v1";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-13T08:00:00Z"), ZoneOffset.UTC);
    private static final Duration AUTHORITY_LEASE = Duration.ofSeconds(5);
    private static PostgreSQLContainer database;
    private static DataSource source;

    /** Verify the scoped Themis report and immutable historical replay across clearance. */
    @Test @Timeout(60) void integrityReports() throws Exception { IntegrityReplayChecks.verify(source, CLOCK); }
    @BeforeAll
    static void startDatabase() {
        database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName("kybernetes")
                .withUsername("kybernetes_admin")
                .withPassword("kybernetes-live-admin-password");
        database.start();
        PGSimpleDataSource postgres = new PGSimpleDataSource();
        postgres.setURL("jdbc:postgresql://" + database.getHost() + ":" + database.getMappedPort(5432)
                + "/kybernetes?connectTimeout=3&socketTimeout=10&sslmode=disable");
        postgres.setUser("kybernetes_admin");
        postgres.setPassword("kybernetes-live-admin-password");
        source = postgres;
    }

    @AfterAll
    static void stopDatabase() {
        if (database != null) {
            database.stop();
        }
    }

    @BeforeEach
    void resetKybernetesSchema() throws SQLException {
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
            for (String table : List.of("kybernetes_target_operation", "kybernetes_effective_target",
                    "kybernetes_control_cause", "kybernetes_control_operation", "kybernetes_current_state_epoch",
                    "kybernetes_component_observation", "kybernetes_registration_history",
                    "kybernetes_component_registration", "kybernetes_control_state",
                    "kybernetes_target_revision")) {
                statement.execute("DROP TABLE IF EXISTS " + table + " CASCADE");
            }
        }
    }

    @Test
    @Timeout(value = 8, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-TARGET-0003.01/.02 controlled PostgreSQL commit response recovery")
    void revisionsAreAtomicImmutableAndReconciledAfterLostCommitResponses() throws Exception {
        JdbcTargetRevisionStore store = store(source);
        store.initializeSchema();
        TargetAuthoritySnapshot initial = store.readAuthority();
        assertNull(initial.targetRevision());
        assertEquals(ControlState.NONE, initial.controlState());

        byte[] firstDocument = xml("database", "durability");
        UUID firstOperation = UUID.randomUUID();
        TargetActivationResult first = store.activate(firstOperation, 0, "admin.initial", firstDocument);
        assertEquals(TargetActivationResult.Status.ACTIVATED, first.status());
        assertEquals(1L, first.revision());
        assertEquals(2L, first.controlEpoch());
        assertEquals(1L, store.activate(firstOperation, 0, "admin.initial", firstDocument).revision());

        byte[] secondDocument = xml("gateway", "admission");
        TargetActivationResult second = store.activate(UUID.randomUUID(), 1, "admin.initial", secondDocument);
        assertEquals(TargetActivationResult.Status.ACTIVATED, second.status());
        assertEquals(2L, second.revision());

        TargetActivationResult rollback = store.rollback(UUID.randomUUID(), 2, 1, "admin.rollback");
        assertEquals(TargetActivationResult.Status.ACTIVATED, rollback.status());
        assertEquals(3L, rollback.revision());
        TargetRevision restored = store.revision(3).orElseThrow();
        assertEquals(1L, restored.rollbackFromRevision());
        assertEquals(firstDocument.length, restored.document().length);
        assertTrue(java.util.Arrays.equals(firstDocument, restored.document()));
        byte[] attemptedMutation = restored.document();
        attemptedMutation[0] = 0;
        assertNotEquals(0, store.revision(3).orElseThrow().document()[0]);

        UUID staleOperation = UUID.randomUUID();
        TargetActivationResult stale = store.activate(staleOperation, 2, "admin.initial", secondDocument);
        assertEquals(TargetActivationResult.Status.REJECTED, stale.status());
        assertEquals("STALE_EXPECTED_REVISION", stale.reasonCode());
        TargetActivationResult reused = store.activate(staleOperation, 3, "admin.initial", firstDocument);
        assertEquals(TargetActivationResult.Status.REJECTED, reused.status());
        assertEquals("OPERATION_ID_REUSED", reused.reasonCode());

        List<TargetActivationResult> concurrent = activateConcurrently(store, 3);
        assertEquals(1, concurrent.stream().filter(value -> value.status() == TargetActivationResult.Status.ACTIVATED).count());
        assertEquals(1, concurrent.stream().filter(value -> value.status() == TargetActivationResult.Status.REJECTED).count());
        assertEquals(4L, store.readAuthority().targetRevision());

        UUID committedButResponseLost = UUID.randomUUID();
        JdbcTargetRevisionStore lostCommitStore = store(new CommitResponseFaultDataSource(source, 2, true));
        TargetActivationResult recoveredCommit = lostCommitStore.activate(committedButResponseLost, 4,
                "admin.initial", xml("metrics", "observe"));
        assertEquals(TargetActivationResult.Status.ACTIVATED, recoveredCommit.status());
        assertEquals(TargetActivationResult.Status.ACTIVATED, lostCommitStore.resolve(committedButResponseLost).status());
        assertEquals(5L, recoveredCommit.revision());

        UUID rolledBackButResponseLost = UUID.randomUUID();
        JdbcTargetRevisionStore retryStore = store(new CommitResponseFaultDataSource(source, 2, false));
        TargetActivationResult recoveredRetry = retryStore.activate(rolledBackButResponseLost, 5,
                "admin.initial", xml("central", "control"));
        assertEquals(TargetActivationResult.Status.ACTIVATED, recoveredRetry.status());
        assertEquals(6L, recoveredRetry.revision());
        assertEquals(6L, store.readAuthority().targetRevision());
        assertEquals(6, revisionCount());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-REGISTRY-0001 identity, expiry, stale observation and new incarnation")
    void registrationAndCurrentStatePreserveIncarnationsAndFreshness() throws Exception {
        JdbcCurrentStateStore store = new JdbcCurrentStateStore(new AuthoritativePostgres(source),
                new MutableClock(CLOCK.instant()), Duration.ofSeconds(5), Duration.ofSeconds(30),
                Duration.ofSeconds(1), AUTHORITY_LEASE);
        new JdbcTargetRevisionStore(new AuthoritativePostgres(source), new TargetXmlCodec(), CLOCK,
                AUTHORITY_LEASE).initializeSchema();
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174002"));

        UUID firstRegistrationOperation = UUID.randomUUID();
        RegistrationResult first = store.register(firstRegistrationOperation, reference, "intermediary-ergon");
        assertEquals(RegistrationResult.Status.ACCEPTED, first.status());
        assertEquals(1L, first.identity().incarnation());
        RegistrationResult repeat = store.register(UUID.randomUUID(), reference, "intermediary-ergon");
        assertEquals(first.identity(), repeat.identity());
        assertEquals(StateUpdateResult.Status.ACCEPTED, store.heartbeat(first.identity()).status());

        Instant observedAt = CLOCK.instant();
        ComponentObservation available = new ComponentObservation(first.identity(), "intermediary-ergon",
                java.util.Set.of("process"), Availability.AVAILABLE, EvidenceQuality.VERIFIED,
                observedAt, observedAt.plusSeconds(4));
        assertEquals(StateUpdateResult.Status.ACCEPTED, store.observe(first.identity(), available).status());
        assertEquals(StateUpdateResult.Status.ACCEPTED, store.observe(first.identity(), available).status());
        ComponentObservation misidentified = new ComponentObservation(first.identity(), "gateway",
                java.util.Set.of("process"), Availability.AVAILABLE, EvidenceQuality.VERIFIED,
                observedAt.plusSeconds(1), observedAt.plusSeconds(4));
        assertEquals("COMPONENT_ID_MISMATCH", store.observe(first.identity(), misidentified).reasonCode());
        ComponentObservation stale = new ComponentObservation(first.identity(), "intermediary-ergon",
                java.util.Set.of("process"), Availability.UNAVAILABLE, EvidenceQuality.VERIFIED,
                observedAt.minusSeconds(1), observedAt.plusSeconds(3));
        assertEquals("STALE_OBSERVATION", store.observe(first.identity(), stale).reasonCode());
        assertEquals("process", store.readCurrentState().observations().get(0).capabilities().iterator().next());

        UUID deregistrationOperation = UUID.randomUUID();
        assertEquals(RegistrationResult.Status.ACCEPTED,
                store.deregister(deregistrationOperation, first.identity(), "intermediary-ergon").status());
        assertEquals(RegistrationResult.Status.ACCEPTED,
                store.deregister(deregistrationOperation, first.identity(), "intermediary-ergon").status());
        assertEquals(Availability.UNAVAILABLE, store.readCurrentState().observations().get(0).availability());
        assertEquals(StateUpdateResult.Status.REJECTED, store.heartbeat(first.identity()).status());
        assertEquals(StateUpdateResult.Status.REJECTED, store.observe(first.identity(), available).status());

        RegistrationResult restarted = store.register(UUID.randomUUID(), reference, "intermediary-ergon");
        assertEquals(RegistrationResult.Status.ACCEPTED, restarted.status());
        assertEquals(2L, restarted.identity().incarnation());
        assertEquals(RegistrationResult.Status.REJECTED,
                store.register(firstRegistrationOperation, reference, "intermediary-ergon").status());
        assertEquals(EvidenceQuality.UNVERIFIED, store.readCurrentState().observations().get(0).quality());

        ControlPlaneSnapshotReader reader = new ControlPlaneSnapshotReader(new AuthoritativePostgres(source),
                new TargetXmlCodec(), CLOCK, AUTHORITY_LEASE, Duration.ofSeconds(30));
        var sourceSnapshot = reader.read();
        StateCache cache = new StateCache(new SynkrisisReconciler(), CLOCK);
        assertTrue(cache.refresh(sourceSnapshot, false));
        assertTrue(cache.current().isPresent());
        cache.invalidate();
        assertTrue(cache.current().isEmpty());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-REGISTRY-0001 expired registration lease cannot be renewed")
    void leaseReaderRejectsExpiredRegistrationWithoutRenewal() throws Exception {
        MutableClock clock = new MutableClock(CLOCK.instant());
        JdbcCurrentStateStore store = new JdbcCurrentStateStore(new AuthoritativePostgres(source), clock,
                Duration.ofSeconds(2), Duration.ofSeconds(10), Duration.ofSeconds(1), AUTHORITY_LEASE);
        new JdbcTargetRevisionStore(new AuthoritativePostgres(source), new TargetXmlCodec(), CLOCK,
                AUTHORITY_LEASE).initializeSchema();
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174203"));
        RegistrationResult registered = store.register(UUID.randomUUID(), reference, "intermediary-ergon");
        assertEquals(RegistrationResult.Status.ACCEPTED, registered.status());

        JdbcRegistrationLeaseReader reader = new JdbcRegistrationLeaseReader(new AuthoritativePostgres(source), clock);
        assertTrue(reader.currentLeaseUntil(registered.identity(), "intermediary-ergon").isPresent());
        clock.advance(Duration.ofSeconds(3));

        assertTrue(reader.currentLeaseUntil(registered.identity(), "intermediary-ergon").isEmpty());
        assertEquals(StateUpdateResult.Status.REJECTED, store.heartbeat(registered.identity()).status());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-STATE-0001 direct PostgreSQL probe verifies primary read/write capability")
    void directPostgresProbeReadsRoleTimelineAndWriteCapability() throws Exception {
        new JdbcTargetRevisionStore(new AuthoritativePostgres(source), new TargetXmlCodec(), CLOCK,
                AUTHORITY_LEASE).initializeSchema();
        PostgresMemberProbe probe = new PostgresMemberProbe("Harmonia", "pg-primary", "central-a", source,
                Duration.ofSeconds(5), CLOCK);

        var result = probe.probe();

        assertEquals(DatabaseMemberRole.PRIMARY, result.role());
        assertTrue(result.readFunctional());
        assertTrue(result.authoritativeWriter());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-CONTROL-0001 Themis can hold globally but cannot request SYSTEM_HALT")
    void themisControlSinkPersistsHoldAndRejectsHaltRequest() throws Exception {
        new JdbcTargetRevisionStore(new AuthoritativePostgres(source), new TargetXmlCodec(), CLOCK,
                AUTHORITY_LEASE).initializeSchema();
        JdbcControlStateStore controls = new JdbcControlStateStore(new AuthoritativePostgres(source), CLOCK);
        java.util.concurrent.atomic.AtomicReference<StateChangeNotice> notice = new java.util.concurrent.atomic.AtomicReference<>();
        AtomicInteger invalidations = new AtomicInteger();
        KybernetesThemisControlSink sink = new KybernetesThemisControlSink("central-a", controls,
                () -> 0L, () -> 1L, value -> notice.set(value), () -> invalidations.incrementAndGet(), CLOCK);

        sink.request(ControlSignal.HOLD_GLOBAL, "THEMIS_INTEGRITY_FAILURE");

        assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());
        assertEquals(2, notice.get().controlEpoch());
        assertEquals("THEMIS_INTEGRITY_FAILURE", notice.get().reasonCode());
        assertEquals(1, invalidations.get());
        assertThrows(IllegalArgumentException.class,
                () -> sink.request(ControlSignal.SYSTEM_HALT, "THEMIS_INTEGRITY_FAILURE"));
        assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-CONTROL-0001/RECOVERY-0001 controlled hold and verified clear")
    void controlTransitionsRequireThemisAndVerifiedRecoveryEvidence() throws Exception {
        new JdbcTargetRevisionStore(new AuthoritativePostgres(source), new TargetXmlCodec(), CLOCK,
                AUTHORITY_LEASE).initializeSchema();
        JdbcControlStateStore store = new JdbcControlStateStore(new AuthoritativePostgres(source), CLOCK);
        JdbcControlStateStore.ControlStateValue initial = store.current();
        if (initial.state() != ControlState.NONE) {
            ControlStateResult recovered = store.clearAfterVerifiedRecovery(UUID.randomUUID(),
                    initial.controlEpoch(), "passport-recovery", () -> true);
            assertEquals(ControlStateResult.Status.APPLIED, recovered.status());
        }
        JdbcControlStateStore.ControlStateValue normal = store.current();
        UUID deniedOperation = UUID.randomUUID();
        ControlStateResult deniedHold = store.holdGlobal(deniedOperation, normal.controlEpoch(),
                "passport-operator", false);
        assertEquals(ControlStateResult.Status.REJECTED, deniedHold.status());
        assertEquals("THEMIS_AUTHORIZATION_REQUIRED", deniedHold.reasonCode());
        assertEquals(normal.controlEpoch(), store.current().controlEpoch());

        UUID holdOperation = UUID.randomUUID();
        ControlStateResult held = store.holdGlobal(holdOperation, normal.controlEpoch(), "passport-operator", true);
        assertEquals(ControlStateResult.Status.APPLIED, held.status());
        assertEquals(ControlState.HOLD_GLOBAL, held.state());
        assertEquals(ControlStateResult.Status.APPLIED,
                store.holdGlobal(holdOperation, normal.controlEpoch(), "passport-operator", true).status());

        ControlStateResult deniedRecovery = store.clearAfterVerifiedRecovery(UUID.randomUUID(),
                held.controlEpoch(), "passport-operator", () -> false);
        assertEquals(ControlStateResult.Status.REJECTED, deniedRecovery.status());
        ControlStateResult recovered = store.clearAfterVerifiedRecovery(UUID.randomUUID(),
                held.controlEpoch(), "passport-operator", () -> true);
        assertEquals(ControlStateResult.Status.APPLIED, recovered.status());
        assertEquals(ControlState.NONE, recovered.state());
    }

    private static List<TargetActivationResult> activateConcurrently(JdbcTargetRevisionStore store,
                                                                     long expectedRevision) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<TargetActivationResult>> futures = new ArrayList<>();
        try {
            for (String id : List.of("ergon-a", "ergon-b")) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("concurrent activation barrier timed out");
                    }
                    return store.activate(UUID.randomUUID(), expectedRevision, "admin.concurrent",
                            xml(id, "process"));
                }));
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            return List.of(futures.get(0).get(20, TimeUnit.SECONDS), futures.get(1).get(20, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    private static JdbcTargetRevisionStore store(DataSource dataSource) {
        return new JdbcTargetRevisionStore(new AuthoritativePostgres(dataSource), new TargetXmlCodec(),
                CLOCK, AUTHORITY_LEASE);
    }

    private static byte[] xml(String id, String capability) {
        String text = "<operational-target-state xmlns=\"" + NAMESPACE + "\" targetId=\"harmonia\">"
                + "<requirement id=\"requirement-" + id + "\" componentId=\"" + id
                + "\" minimumInstances=\"1\"><capability>"
                + capability + "</capability></requirement></operational-target-state>";
        return text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private static int revisionCount() throws SQLException {
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM kybernetes_target_revision")) {
            if (!result.next()) {
                throw new SQLException("TARGET_REVISION_COUNT_MISSING", "55000");
            }
            return result.getInt(1);
        }
    }

    /** Advance evidence age deterministically without sleeping through validity periods. */
    private static final class MutableClock extends Clock {
        private final java.util.concurrent.atomic.AtomicReference<Instant> instant;

        private MutableClock(Instant initial) {
            instant = new java.util.concurrent.atomic.AtomicReference<>(initial);
        }

        private void advance(Duration duration) {
            instant.updateAndGet(current -> current.plus(duration));
        }

        /** Identify the zone used for deterministic evidence timestamps. */
        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        /** Keep the fixture clock’s time source independent of presentation zone. */
        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        /** Sample the current test time at this enforcement boundary. */
        @Override
        public Instant instant() {
            return instant.get();
        }
    }

    /** Interrupt acknowledgement independently of the actual database commit outcome. */
    private static final class CommitResponseFaultDataSource implements DataSource {
        private final DataSource delegate;
        private final int triggerCommit;
        private final boolean commitBeforeLosingResponse;
        private final AtomicInteger commitCount = new AtomicInteger();

        private CommitResponseFaultDataSource(DataSource delegate, int triggerCommit,
                                              boolean commitBeforeLosingResponse) {
            this.delegate = delegate;
            this.triggerCommit = triggerCommit;
            this.commitBeforeLosingResponse = commitBeforeLosingResponse;
        }

        /** Use the current fixture database endpoint for this acquisition. */
        @Override
        public Connection getConnection() throws SQLException {
            return wrap(delegate.getConnection());
        }

        /** Use the current fixture database endpoint for this acquisition. */
        @Override
        public Connection getConnection(String username, String password) throws SQLException {
            return wrap(delegate.getConnection(username, password));
        }

        private Connection wrap(Connection connection) {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, arguments) -> {
                        if (method.getName().equals("commit") && method.getParameterCount() == 0
                                && commitCount.incrementAndGet() == triggerCommit) {
                            if (commitBeforeLosingResponse) {
                                connection.commit();
                            } else {
                                connection.rollback();
                            }
                            throw new SQLException("COMMIT_RESPONSE_LOST", "08006");
                        }
                        try {
                            return method.invoke(connection, arguments);
                        } catch (InvocationTargetException failure) {
                            throw failure.getCause();
                        }
                    });
        }

        /** Expose the underlying data source’s diagnostic sink to JDBC clients. */
        @Override
        public java.io.PrintWriter getLogWriter() throws SQLException {
            return delegate.getLogWriter();
        }

        /** Keep diagnostic configuration with the underlying JDBC provider. */
        @Override
        public void setLogWriter(java.io.PrintWriter writer) throws SQLException {
            delegate.setLogWriter(writer);
        }

        /** Set the provider acquisition limit without changing the transaction budget. */
        @Override
        public void setLoginTimeout(int seconds) throws SQLException {
            delegate.setLoginTimeout(seconds);
        }

        /** Read the provider acquisition limit independently of transaction timing. */
        @Override
        public int getLoginTimeout() throws SQLException {
            return delegate.getLoginTimeout();
        }

        /** Keep the underlying driver’s logging hierarchy and unsupported-operation behaviour. */
        @Override
        public java.util.logging.Logger getParentLogger() throws java.sql.SQLFeatureNotSupportedException {
            return delegate.getParentLogger();
        }

        /** Resolve the requested JDBC provider through the underlying data source. */
        @Override
        public <T> T unwrap(Class<T> type) throws SQLException {
            if (type.isInstance(this)) {
                return type.cast(this);
            }
            return delegate.unwrap(type);
        }

        /** Check provider support without acquiring a database connection. */
        @Override
        public boolean isWrapperFor(Class<?> type) throws SQLException {
            return type.isInstance(this) || delegate.isWrapperFor(type);
        }
    }
}
