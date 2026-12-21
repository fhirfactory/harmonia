/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Disposable HA witness. Use the established Echo PostgreSQL 16.5 fixture topology
 * with the Kleio schema and separate writer grants. No production writer election.
 */
public final class FailoverWitness {
    private static final String DATABASE = "kleio";
    private static final String ADMIN_USER = "owner";
    private static final String ADMIN_PASSWORD = UUID.randomUUID().toString();
    private static final String REPLICATION_PASSWORD = UUID.randomUUID().toString();

    /** Only containers created here are stopped. Prove synchronous membership before writing. */
    public static void main(String[] args) throws Exception {
        try (var network = Network.newNetwork(); var primary = primaryContainer(network);
             var standby = standbyContainer(network)) {
            primary.start();
            var owner = dataSource(primary, ADMIN_USER, ADMIN_PASSWORD);
            String writerKey = UUID.randomUUID().toString();
            try (var in = FailoverWitness.class.getResourceAsStream("/db/kleio-audit-schema.sql")) {
                executeSql(owner, new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            }
            executeSql(owner, "CREATE ROLE writer LOGIN PASSWORD '" + writerKey + "'");
            executeSql(owner, "GRANT USAGE ON SCHEMA kleio TO writer");
            executeSql(owner, "GRANT SELECT, INSERT ON kleio.audit_context, kleio.audit_value, "
                    + "kleio.audit_context_route, kleio.audit_context_security, kleio.audit_context_source_label TO writer");
            configureReplication(primary);
            standby.start();
            awaitSynchronousStandby(owner);
            var before = dataSource(primary, "writer", writerKey);
            var after = dataSource(standby, "writer", writerKey);
            var original = parcel(UUID.randomUUID(), PAYLOAD, Map.of(1, DETECTOR));
            var result = store(PostgreSqlAuditStoreFaultInjection.loseCommitAcknowledgement(before))
                    .establish(original, DETECTOR);
            assertEquals(AuditPersistenceResult.FailureCode.COMMIT_OUTCOME_UNCERTAIN, result.failureCode().orElseThrow());
            awaitQuery(after, "SELECT count(*) FROM kleio.audit_context WHERE pg_is_in_recovery()", 1);
            var established = store(after).retrieve(original.getIdentifier()).orElseThrow();
            assertTrue(defined(original, established));
            System.out.println("Synchronous standby recovered exact committed assertion after lost acknowledgement");
            primary.stop();
            assertFalse(primary.isRunning());
            promoteStandby(standby);
            awaitWritable(after);
            var next = new PostgreSqlAuditEventStore(after, component("second-central", 7), new AuditEventMapper());
            var retry = parcel(original.getIdentifier(), PAYLOAD, Map.of(4, DETECTOR));
            assertEquals(established, next.establish(retry, DETECTOR).persistedParcel().orElseThrow());
            var conflict = parcel(original.getIdentifier(), new byte[]{42}, Map.of());
            assertEquals(AuditPersistenceResult.FailureCode.CONFLICTING_ASSERTION,
                    next.establish(conflict, DETECTOR).failureCode().orElseThrow());
            assertEquals(established, next.retrieve(original.getIdentifier()).orElseThrow());
            awaitQuery(after, "SELECT count(*) FROM kleio.audit_context", 1);
            awaitQuery(after, "SELECT count(*) FROM kleio.audit_value", 1);
            System.out.println("PASS fenced writer, promoted standby, original time and route, exact retry, conflict, one Context and Value");
        }
    }

    private static boolean defined(net.fhirfactory.harmonia.model.core.information.entity.AuditParcel original,
                                   net.fhirfactory.harmonia.model.core.information.entity.AuditParcel established) {
        return original.sameAssertion(established) && established.getTimePersisted().isPresent();
    }
    private static PostgreSQLContainer primaryContainer(Network network) {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("kleio-primary")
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
                + "&& exec gosu postgres bash -ec 'until pg_isready -h kleio-primary -U replicator; "
                + "do sleep 1; done; PGPASSWORD=" + REPLICATION_PASSWORD
                + " pg_basebackup --dbname=\"host=kleio-primary port=5432 user=replicator password="
                + REPLICATION_PASSWORD + " application_name=kleio_standby\" -D \"$PGDATA\" -Fp -Xs -P -R "
                + "-S kleio_standby_slot; exec postgres -D \"$PGDATA\" -c hot_standby=on'";
        return new GenericContainer<>(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("kleio-standby")
                .withEnv("PGDATA", "/var/lib/postgresql/data/pgdata").withExposedPorts(5432)
                .withCommand("bash", "-ec", script)
                .waitingFor(Wait.forLogMessage(".*ready to accept read-only connections.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    private static void configureReplication(GenericContainer<?> primary) throws Exception {
        run(primary, "psql", "-U", ADMIN_USER, "-d", "postgres", "-c",
                "CREATE ROLE replicator WITH REPLICATION LOGIN ENCRYPTED PASSWORD '" + REPLICATION_PASSWORD + "'");
        run(primary, "psql", "-U", ADMIN_USER, "-d", "postgres", "-c",
                "SELECT pg_create_physical_replication_slot('kleio_standby_slot')");
        run(primary, "bash", "-ec", "printf '\\nhost replication replicator 0.0.0.0/0 scram-sha-256\\n' "
                + ">> \"$PGDATA/pg_hba.conf\"; psql -U \"$POSTGRES_USER\" -d \"$POSTGRES_DB\" "
                + "-c 'SELECT pg_reload_conf()'");
    }

    private static void awaitSynchronousStandby(DataSource dataSource) throws Exception {
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_standby_names = 'FIRST 1 (kleio_standby)'");
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_commit = 'on'");
        executeSql(dataSource, "SELECT pg_reload_conf()");
        awaitQuery(dataSource, "SELECT count(*) FROM pg_stat_replication WHERE application_name = 'kleio_standby' "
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

}
