/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Owns the temporary PostgreSQL pair, promotion probes and direct SQL witnesses. */
abstract class CentralDatabaseFixture {
    static final String DB_NAME = "themis";
    static final String DB_USER = "themis";
    static final String DB_PASSWORD = "central-process-db-password";
    static final String REPLICATION_PASSWORD = "central-process-replication";
    static PostgreSQLContainer primaryContainer(Network network) {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("themis-primary")
                .withDatabaseName(DB_NAME).withUsername(DB_USER).withPassword(DB_PASSWORD)
                .withExposedPorts(5432)
                .withCommand("postgres", "-c", "wal_level=replica", "-c", "max_wal_senders=10",
                        "-c", "max_replication_slots=10", "-c", "listen_addresses=*")
                .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\n", 2)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    static GenericContainer<?> standbyContainer(Network network) {
        String script = "mkdir -p \"$PGDATA\" && chown -R postgres:postgres /var/lib/postgresql/data "
                + "&& chmod 700 \"$PGDATA\" "
                + "&& exec gosu postgres bash -ec 'until pg_isready -h themis-primary -U replicator; "
                + "do sleep 1; done; PGPASSWORD=" + REPLICATION_PASSWORD
                + " pg_basebackup --dbname=\"host=themis-primary port=5432 user=replicator password="
                + REPLICATION_PASSWORD + " application_name=themis_standby\" -D \"$PGDATA\" -Fp -Xs -P -R "
                + "-S themis_standby_slot; exec postgres -D \"$PGDATA\" -c hot_standby=on'";
        return new GenericContainer<>(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("themis-standby")
                .withEnv("PGDATA", "/var/lib/postgresql/data/pgdata").withExposedPorts(5432)
                .withCommand("bash", "-ec", script)
                .waitingFor(Wait.forLogMessage(".*ready to accept read-only connections.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    static void configureReplication(GenericContainer<?> primary) throws Exception {
        run(primary, "psql", "-U", DB_USER, "-d", "postgres", "-c",
                "CREATE ROLE replicator WITH REPLICATION LOGIN ENCRYPTED PASSWORD '" + REPLICATION_PASSWORD + "'");
        run(primary, "psql", "-U", DB_USER, "-d", "postgres", "-c",
                "SELECT pg_create_physical_replication_slot('themis_standby_slot')");
        run(primary, "bash", "-ec", "printf '\\nhost replication replicator 0.0.0.0/0 scram-sha-256\\n' "
                + ">> \"$PGDATA/pg_hba.conf\"; psql -U \"$POSTGRES_USER\" -d \"$POSTGRES_DB\" "
                + "-c 'SELECT pg_reload_conf()'");
    }

    static void run(GenericContainer<?> container, String... command) throws Exception {
        var result = container.execInContainer(command);
        assertEquals(0, result.getExitCode(), result.getStdout() + result.getStderr());
    }

    static DataSource dataSource(GenericContainer<?> container) {
        return dataSource(container, DB_NAME);
    }

    static DataSource dataSource(GenericContainer<?> container, String database) {
        return dataSource(primaryDataSourceUrl(container, database));
    }

    static DataSource dataSource(String jdbcUrl) {
        return new DriverManagerDataSource(jdbcUrl, DB_USER, DB_PASSWORD);
    }

    static String primaryDataSourceUrl(GenericContainer<?> container, String database) {
        return "jdbc:postgresql://" + container.getHost() + ":" + container.getMappedPort(5432)
                + "/" + database + "?connectTimeout=5&socketTimeout=15&sslmode=disable";
    }

    static long countOperation(DataSource dataSource, UUID operationId) throws Exception {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT count(*) FROM themis_policy_revision WHERE operation_id = ?")) {
            statement.setObject(1, operationId);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new IllegalStateException("operation lookup returned no result");
                }
                return rows.getLong(1);
            }
        }
    }

    static long countEligibility(DataSource dataSource) throws Exception {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("SELECT count(*) FROM themis_policy_revision_eligibility");
             var rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new IllegalStateException("eligibility count returned no result");
            }
            return rows.getLong(1);
        }
    }

    static long countEligibility(DataSource dataSource, UUID operationId) throws Exception {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT count(*) FROM themis_policy_revision_eligibility WHERE operation_id = ?")) {
            statement.setObject(1, operationId);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new IllegalStateException("eligibility lookup returned no result");
                }
                return rows.getLong(1);
            }
        }
    }

    /** Marks a directly seeded repository row eligible through an explicitly controlled test acknowledgement. */
    static net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision commitEligibleFixture(
            JdbcPolicyRepositoryStore store, PolicyRepositoryCodec codec, PolicyRepositoryContent content,
            UUID operationId, String actorIdentity, long expectedRevision) {
        var revision = store.commit(codec.encode(content), codec.sha256(content), operationId, actorIdentity,
                expectedRevision);
        store.confirmEligibility(operationId, revision, expectedRevision == 0 ? operationId
                : store.releaseOccurrence(operationId, revision).occurrenceId());
        return revision;
    }

    static void awaitSynchronousStandby(DataSource dataSource) throws Exception {
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_standby_names = 'FIRST 1 (themis_standby)'");
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_commit = 'on'");
        executeSql(dataSource, "SELECT pg_reload_conf()");
        awaitQuery(dataSource, "SELECT count(*) FROM pg_stat_replication WHERE application_name = 'themis_standby' "
                + "AND state = 'streaming' AND sync_state = 'sync'", 1);
    }

    static void assertSynchronousStandby(DataSource dataSource) throws Exception {
        awaitQuery(dataSource, "SELECT count(*) FROM pg_stat_replication WHERE application_name = 'themis_standby' "
                + "AND state = 'streaming' AND sync_state = 'sync'", 1);
    }

    static void awaitWritable(DataSource dataSource) throws Exception {
        awaitQuery(dataSource, "SELECT CASE WHEN NOT pg_is_in_recovery() THEN 1 ELSE 0 END", 1);
    }

    static void awaitQuery(DataSource dataSource, String sql, long expected) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(40).toNanos();
        Exception lastFailure = null;
        while (System.nanoTime() < deadline) {
            try (var connection = dataSource.getConnection();
                 var statement = connection.prepareStatement(sql);
                 var rows = statement.executeQuery()) {
                if (rows.next() && rows.getLong(1) == expected) {
                    return;
                }
            } catch (Exception failure) {
                lastFailure = failure;
            }
            Thread.sleep(250);
        }
        throw new IllegalStateException("bounded PostgreSQL HA state transition did not complete", lastFailure);
    }

    static void executeSql(DataSource dataSource, String sql) throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    static void promoteStandby(GenericContainer<?> standby) throws Exception {
        run(standby, "bash", "-ec", "gosu postgres pg_ctl -D \"$PGDATA\" -w -t 30 promote");
    }

}
