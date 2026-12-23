/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventQuery;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventQueryService;
import net.fhirfactory.harmonia.echo.central.retrieval.RetrievedLogEvent;
import net.fhirfactory.harmonia.echo.central.retrieval.SourceProvenanceStatus;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Live synchronous primary/standby PostgreSQL evidence using the repository's existing Testcontainers topology. */
class LogCentralPostgreSQLHaLiveIT {
    private static final String DATABASE = "echo";
    private static final String ADMIN_USER = "echo_admin";
    private static final String ADMIN_PASSWORD = "echo-live-admin-password";
    private static final String WRITER_USER = "echo_writer";
    private static final String WRITER_PASSWORD = "echo-live-writer-password";
    private static final String READER_USER = "echo_reader";
    private static final String READER_PASSWORD = "echo-live-reader-password";
    private static final String REPLICATION_PASSWORD = "echo-live-replication-password";
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");

    @Test
    @Timeout(value = 5, unit = TimeUnit.MINUTES)
    @DisplayName("LOGGING-STORE-0001/0005 commits replicate and recover after primary promotion")
    void committedLogEventsAreQueryableFromTheSynchronousStandby() throws Exception {
        Network network = Network.newNetwork();
        PostgreSQLContainer primary = null;
        GenericContainer<?> standby = null;
        LogCentralPersistenceService persistence = null;
        SwitchableDataSource writer = null;
        try {
            primary = primaryContainer(network);
            primary.start();
            configureReplication(primary);
            DataSource administrative = dataSource(primary, ADMIN_USER, ADMIN_PASSWORD);
            applySchema(administrative);
            applyProvenanceMigration(primary);
            createLeastPrivilegeRoles(administrative);

            standby = standbyContainer(network);
            standby.start();
            awaitSynchronousStandby(administrative);

            writer = new SwitchableDataSource(dataSource(primary, WRITER_USER, WRITER_PASSWORD));
            DataSource readerPrimary = dataSource(primary, READER_USER, READER_PASSWORD);
            DataSource readerStandby = dataSource(standby, READER_USER, READER_PASSWORD);
            BlockingQueue<PersistenceAttempt> attempts = new LinkedBlockingQueue<>();
            AtomicInteger observerCalls = new AtomicInteger();
            persistence = new LogCentralPersistenceService(writer, 16, 4, 2, Duration.ofMillis(20),
                    Clock.fixed(NOW, ZoneOffset.UTC), attempt -> {
                        observerCalls.incrementAndGet();
                        attempts.add(attempt);
                    }, (evidence, state) -> java.util.Optional.empty());
            persistence.start();

            UUID nodeId = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
            LogEventFactory factory = new LogEventFactory(nodeId, Clock.fixed(NOW, ZoneOffset.UTC));
            LogEvent first = factory.create(LogSeverity.ERROR, LogComponent.APPLICATION,
                    LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
            LogEvent second = factory.create(LogSeverity.INFO, LogComponent.ECHO_SATELLITE,
                    LogOperation.EVENT_FORWARD, LogClassification.DELIVERY_PENDING);
            assertTrue(TestSatelliteAttestations.admit(persistence, first));
            assertTrue(TestSatelliteAttestations.admit(persistence, second));
            awaitCommitted(attempts, Set.of(first.eventId(), second.eventId()), persistence,
                    readerPrimary, observerCalls);
            awaitPendingCount(persistence, 0);

            LogEventQueryService primaryQueries = new LogEventQueryService(readerPrimary, 10, Duration.ofDays(1),
                    TestSatelliteAttestations.verifier(nodeId));
            LogEventQueryService standbyQueries = new LogEventQueryService(readerStandby, 10, Duration.ofDays(1),
                    TestSatelliteAttestations.verifier(nodeId));
            RoleRetrievalScope retrievalScope = new RoleRetrievalScope(
                    Set.of(nodeId), NOW.minusSeconds(1), NOW.plusSeconds(1));
            LogEventQuery byOrigin = new LogEventQuery(Set.of(nodeId), NOW.minusSeconds(1), NOW.plusSeconds(1));
            LogEventQuery byTime = new LogEventQuery(Set.of(nodeId), NOW, NOW.plusSeconds(1));
            LogEventQuery combined = new LogEventQuery(Set.of(nodeId), NOW.minusSeconds(1), NOW.plusSeconds(1));
            assertEquals(2, primaryQueries.query(byOrigin, retrievalScope).size());
            assertEquals(2, primaryQueries.query(byTime, retrievalScope).size());
            List<RetrievedLogEvent> replicated = standbyQueries.query(combined, retrievalScope);
            assertEquals(2, replicated.size());
            assertTrue(replicated.stream().allMatch(
                    event -> event.sourceProvenance() == SourceProvenanceStatus.VERIFIED));
            assertTrue(replicated.stream().anyMatch(event -> event.event().eventId().equals(first.eventId())));
            assertTrue(replicated.stream().anyMatch(event -> event.event().eventId().equals(second.eventId())));

            SwitchableDataSource activeWriter = writer;
            assertThrows(SQLException.class, () -> verifyWriterCannotRead(activeWriter));
            assertThrows(SQLException.class, () -> verifyReaderCannotWrite(readerPrimary));

            LogEvent recovered = factory.create(LogSeverity.WARN, LogComponent.ECHO_CENTRAL,
                    LogOperation.PERSISTENCE_WRITE, LogClassification.DEPENDENCY_UNAVAILABLE);
            primary.stop();
            primary = null;
            assertTrue(TestSatelliteAttestations.admit(persistence, recovered));
            awaitOutcome(attempts, recovered.eventId(), DeliveryOutcome.PENDING, Duration.ofSeconds(15));

            promoteStandby(standby);
            DataSource promotedAdministrative = dataSource(standby, ADMIN_USER, ADMIN_PASSWORD);
            awaitWritable(promotedAdministrative);
            writer.switchTo(dataSource(standby, WRITER_USER, WRITER_PASSWORD));
            awaitCommitted(attempts, Set.of(recovered.eventId()), persistence, readerStandby, observerCalls);
            awaitPendingCount(persistence, 0);

            List<RetrievedLogEvent> afterPromotion = standbyQueries.query(combined, retrievalScope);
            assertEquals(3, afterPromotion.size());
            assertTrue(afterPromotion.stream().allMatch(
                    event -> event.sourceProvenance() == SourceProvenanceStatus.VERIFIED));
            assertTrue(afterPromotion.stream().anyMatch(event -> event.event().eventId().equals(recovered.eventId())));
            assertThrows(SQLException.class, () -> verifyReaderCannotWrite(readerStandby));
        } finally {
            if (primary == null && standby != null && writer != null) {
                try {
                    DataSource promotedAdministrative = dataSource(standby, ADMIN_USER, ADMIN_PASSWORD);
                    try {
                        awaitWritable(promotedAdministrative);
                    } catch (Exception notPromotedYet) {
                        promoteStandby(standby);
                        awaitWritable(promotedAdministrative);
                    }
                    writer.switchTo(dataSource(standby, WRITER_USER, WRITER_PASSWORD));
                } catch (Exception unavailable) {
                    // A failure in the test-controlled promotion remains a failed/unresolved live test outcome.
                }
            }
            if (persistence != null) {
                persistence.close();
            }
            if (standby != null) {
                standby.stop();
            }
            if (primary != null) {
                primary.stop();
            }
            network.close();
        }
    }

    private static PostgreSQLContainer primaryContainer(Network network) {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("echo-primary")
                .withDatabaseName(DATABASE).withUsername(ADMIN_USER).withPassword(ADMIN_PASSWORD)
                .withExposedPorts(5432)
                .withCommand("postgres", "-c", "wal_level=replica", "-c", "max_wal_senders=10",
                        "-c", "max_replication_slots=10", "-c", "listen_addresses=*")
                .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\n", 2)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    private static GenericContainer<?> standbyContainer(Network network) {
        String script = "mkdir -p \"$PGDATA\" && chown -R postgres:postgres /var/lib/postgresql/data "
                + "&& chmod 700 \"$PGDATA\" "
                + "&& exec gosu postgres bash -ec 'until pg_isready -h echo-primary -U replicator; "
                + "do sleep 1; done; PGPASSWORD=" + REPLICATION_PASSWORD
                + " pg_basebackup --dbname=\"host=echo-primary port=5432 user=replicator password="
                + REPLICATION_PASSWORD + " application_name=echo_standby\" -D \"$PGDATA\" -Fp -Xs -P -R "
                + "-S echo_standby_slot; exec postgres -D \"$PGDATA\" -c hot_standby=on'";
        return new GenericContainer<>(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("echo-standby")
                .withEnv("PGDATA", "/var/lib/postgresql/data/pgdata").withExposedPorts(5432)
                .withCommand("bash", "-ec", script)
                .waitingFor(Wait.forLogMessage(".*ready to accept read-only connections.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    private static void configureReplication(GenericContainer<?> primary) throws Exception {
        run(primary, "psql", "-U", ADMIN_USER, "-d", "postgres", "-c",
                "CREATE ROLE replicator WITH REPLICATION LOGIN ENCRYPTED PASSWORD '" + REPLICATION_PASSWORD + "'");
        run(primary, "psql", "-U", ADMIN_USER, "-d", "postgres", "-c",
                "SELECT pg_create_physical_replication_slot('echo_standby_slot')");
        run(primary, "bash", "-ec", "printf '\\nhost replication replicator 0.0.0.0/0 scram-sha-256\\n' "
                + ">> \"$PGDATA/pg_hba.conf\"; psql -U \"$POSTGRES_USER\" -d \"$POSTGRES_DB\" "
                + "-c 'SELECT pg_reload_conf()'");
    }

    private static void applySchema(DataSource dataSource) throws Exception {
        String schema;
        try (InputStream input = LogCentralPostgreSQLHaLiveIT.class.getResourceAsStream("/db/log-event-schema.sql")) {
            if (input == null) {
                throw new IllegalStateException("LogEvent schema resource is missing");
            }
            schema = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        String executable = schema.lines().filter(line -> !line.stripLeading().startsWith("--"))
                .collect(java.util.stream.Collectors.joining("\n"));
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            for (String command : executable.split(";")) {
                if (!command.isBlank()) {
                    statement.execute(command);
                }
            }
        }
    }

    private static void createLeastPrivilegeRoles(DataSource administrative) throws Exception {
        executeSql(administrative, "CREATE ROLE " + WRITER_USER + " LOGIN PASSWORD '" + WRITER_PASSWORD + "'");
        executeSql(administrative, "CREATE ROLE " + READER_USER + " LOGIN PASSWORD '" + READER_PASSWORD + "'");
        executeSql(administrative, "GRANT CONNECT ON DATABASE " + DATABASE + " TO " + WRITER_USER + ", " + READER_USER);
        executeSql(administrative, "GRANT USAGE ON SCHEMA logging TO " + WRITER_USER + ", " + READER_USER);
        executeSql(administrative, "GRANT INSERT ON logging.log_event TO " + WRITER_USER);
        executeSql(administrative, "GRANT USAGE, SELECT ON SEQUENCE logging.log_event_storage_sequence_seq TO "
                + WRITER_USER);
        executeSql(administrative, "GRANT SELECT ON logging.log_event TO " + READER_USER);
        executeSql(administrative, "GRANT SELECT ON logging.log_event_provenance_epoch, "
                + "logging.log_event_provenance_cutover TO " + READER_USER);
        executeSql(administrative, "GRANT EXECUTE ON FUNCTION logging.log_event_historical_digest(BIGINT, BIGINT) "
                + "TO " + READER_USER);
    }

    private static void applyProvenanceMigration(GenericContainer<?> container) throws Exception {
        container.copyFileToContainer(MountableFile.forClasspathResource(
                "db/log-event-migration-001-source-provenance.sql"),
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
        run(container, "psql", "-U", ADMIN_USER, "-d", DATABASE, "-v", "ON_ERROR_STOP=1", "-f",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
    }

    private static void awaitSynchronousStandby(DataSource dataSource) throws Exception {
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_standby_names = 'FIRST 1 (echo_standby)'");
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_commit = 'on'");
        executeSql(dataSource, "SELECT pg_reload_conf()");
        awaitQuery(dataSource, "SELECT count(*) FROM pg_stat_replication WHERE application_name = 'echo_standby' "
                + "AND state = 'streaming' AND sync_state = 'sync'", 1);
    }

    private static void promoteStandby(GenericContainer<?> standby) throws Exception {
        run(standby, "bash", "-ec", "gosu postgres pg_ctl -D \"$PGDATA\" -w -t 30 promote");
    }

    private static void awaitWritable(DataSource dataSource) throws Exception {
        awaitQuery(dataSource, "SELECT CASE WHEN NOT pg_is_in_recovery() THEN 1 ELSE 0 END", 1);
    }

    private static void awaitQuery(DataSource dataSource, String sql, long expected) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
        while (System.nanoTime() < deadline) {
            try (Connection connection = dataSource.getConnection();
                 var statement = connection.prepareStatement(sql);
                 var rows = statement.executeQuery()) {
                if (rows.next() && rows.getLong(1) == expected) {
                    return;
                }
            } catch (SQLException unavailable) {
                // Continue only within the explicit bounded topology wait.
            }
            Thread.sleep(250);
        }
        throw new IllegalStateException("synchronous PostgreSQL standby did not reach its bounded ready state");
    }

    private static void awaitCommitted(BlockingQueue<PersistenceAttempt> attempts, Set<UUID> eventIds,
                                       LogCentralPersistenceService persistence, DataSource diagnosticReader,
                                       AtomicInteger observerCalls) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
        Map<UUID, List<DeliveryOutcome>> observed = new HashMap<>();
        Set<UUID> committed = new HashSet<>();
        List<String> allObserved = new ArrayList<>();
        while (System.nanoTime() < deadline) {
            PersistenceAttempt attempt = attempts.poll(100, TimeUnit.MILLISECONDS);
            if (attempt != null) {
                allObserved.add(attempt.eventId() + ":" + attempt.attemptId() + ":" + attempt.outcome());
                if (eventIds.contains(attempt.eventId())) {
                    observed.computeIfAbsent(attempt.eventId(), ignored -> new ArrayList<>()).add(attempt.outcome());
                    if (attempt.outcome() == DeliveryOutcome.COMMITTED) {
                        committed.add(attempt.eventId());
                    }
                }
            }
            if (committed.containsAll(eventIds)) {
                return;
            }
        }
        throw new IllegalStateException("LogEvent did not reach a confirmed commit within the bounded test interval; "
                + "expected=" + eventIds + ", observed=" + observed + ", allObserved=" + allObserved
                + ", active=" + eventIds.stream().map(id -> persistence.status(id).toString()).toList()
                + ", statistics=" + persistence.statistics()
                + ", externalObserverCalls=" + observerCalls.get()
                + ", storedRows=" + eventIds.stream().map(id -> storedRows(diagnosticReader, id)).toList());
    }

    private static long storedRows(DataSource reader, UUID eventId) {
        try (Connection connection = reader.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT count(*) FROM logging.log_event WHERE event_id = ?")) {
            statement.setObject(1, eventId);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? rows.getLong(1) : -1;
            }
        } catch (SQLException unavailable) {
            return -1;
        }
    }

    private static void awaitPendingCount(LogCentralPersistenceService persistence, int expected) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (System.nanoTime() < deadline) {
            if (persistence.pendingCount() == expected) {
                return;
            }
            Thread.sleep(5);
        }
        throw new IllegalStateException("Log-Persistence did not drain within the bounded test interval");
    }

    private static void awaitOutcome(BlockingQueue<PersistenceAttempt> attempts, UUID eventId,
                                     DeliveryOutcome expected, Duration timeout) throws Exception {
        long deadline = System.nanoTime() + timeout.toNanos();
        List<DeliveryOutcome> outcomes = new ArrayList<>();
        while (System.nanoTime() < deadline) {
            PersistenceAttempt attempt = attempts.poll(100, TimeUnit.MILLISECONDS);
            if (attempt != null && eventId.equals(attempt.eventId())) {
                outcomes.add(attempt.outcome());
                if (attempt.outcome() == expected) {
                    return;
                }
            }
        }
        throw new IllegalStateException("expected bounded persistence outcome was not observed: " + outcomes);
    }

    private static void verifyWriterCannotRead(DataSource writer) throws SQLException {
        try (Connection connection = writer.getConnection();
             var statement = connection.prepareStatement("SELECT count(*) FROM logging.log_event")) {
            statement.executeQuery();
        }
    }

    private static void verifyReaderCannotWrite(DataSource reader) throws SQLException {
        try (Connection connection = reader.getConnection();
             var statement = connection.prepareStatement("INSERT INTO logging.log_event "
                     + "(event_id, originating_node_id, occurred_at, severity, component, operation, "
                     + "classification, source_signature, source_signature_format, source_provenance) "
                     + "SELECT event_id, originating_node_id, occurred_at, severity, component, operation, "
                     + "classification, source_signature, source_signature_format, source_provenance "
                     + "FROM logging.log_event LIMIT 1")) {
            statement.executeUpdate();
        }
    }

    private static DataSource dataSource(GenericContainer<?> container, String username, String password) {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL("jdbc:postgresql://" + container.getHost() + ":" + container.getMappedPort(5432)
                + "/" + DATABASE + "?connectTimeout=3&socketTimeout=10&sslmode=disable");
        source.setUser(username);
        source.setPassword(password);
        return source;
    }

    private static void executeSql(DataSource dataSource, String sql) throws SQLException {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static void run(GenericContainer<?> container, String... command) throws Exception {
        var result = container.execInContainer(command);
        assertEquals(0, result.getExitCode(), "database topology setup did not complete successfully");
    }

    /** Switch the exercised writer connection after the controlled database failure. */
    private static final class SwitchableDataSource implements DataSource {
        private final AtomicReference<DataSource> delegate;

        private SwitchableDataSource(DataSource initial) {
            delegate = new AtomicReference<>(initial);
        }

        private void switchTo(DataSource next) {
            delegate.set(next);
        }

        /** Use the current fixture database endpoint for this acquisition. */
        @Override
        public Connection getConnection() throws SQLException {
            return delegate.get().getConnection();
        }

        /** Use the current fixture database endpoint for this acquisition. */
        @Override
        public Connection getConnection(String username, String password) throws SQLException {
            return delegate.get().getConnection(username, password);
        }

        /** Expose the underlying data source’s diagnostic sink to JDBC clients. */
        @Override
        public PrintWriter getLogWriter() throws SQLException {
            return delegate.get().getLogWriter();
        }

        /** Keep diagnostic configuration with the underlying JDBC provider. */
        @Override
        public void setLogWriter(PrintWriter out) throws SQLException {
            delegate.get().setLogWriter(out);
        }

        /** Set the provider acquisition limit without changing the transaction budget. */
        @Override
        public void setLoginTimeout(int seconds) throws SQLException {
            delegate.get().setLoginTimeout(seconds);
        }

        /** Read the provider acquisition limit independently of transaction timing. */
        @Override
        public int getLoginTimeout() throws SQLException {
            return delegate.get().getLoginTimeout();
        }

        /** Keep the underlying driver’s logging hierarchy and unsupported-operation behaviour. */
        @Override
        public java.util.logging.Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return delegate.get().getParentLogger();
        }

        /** Resolve the requested JDBC provider through the underlying data source. */
        @Override
        public <T> T unwrap(Class<T> iface) throws SQLException {
            return delegate.get().unwrap(iface);
        }

        /** Check provider support without acquiring a database connection. */
        @Override
        public boolean isWrapperFor(Class<?> iface) throws SQLException {
            return delegate.get().isWrapperFor(iface);
        }
    }
}
