/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.sql.Statement;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;
import net.fhirfactory.harmonia.kybernetes.central.repository.AuthoritativePostgres;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerImageName;

/**
 * Live PostgreSQL 16.5 streaming-replication pair. Proves, against real database processes, that a promoted
 * standby's newer timeline fences the former primary at the Kybernetes writer boundary, that a functioning survivor
 * does not qualify as pair loss, and that independently observed loss of both members produces a database-independent
 * SYSTEM_HALT directive. This is a single-host container pair, not a production HA manager (e.g. Patroni) test.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PostgresHaFailoverLiveIT {
    private static final DockerImageName IMAGE = DockerImageName.parse("postgres:16.5");
    private static final String USER = "kyb";
    private static final String PASSWORD = "kybernetes-ha-live-password";
    private static final Set<String> MEMBERS = Set.of("pg-a", "pg-b");
    private static final Set<String> OBSERVERS = Set.of("central-a", "central-b");
    private static final Duration LIFETIME = Duration.ofSeconds(30);
    private static final Clock CLOCK = Clock.systemUTC();
    private static Network network;
    private static GenericContainer<?> primary;
    private static GenericContainer<?> standby;
    private static DataSource primarySource;
    private static DataSource standbySource;
    private static Map<String, String> memberAddresses;
    private static PostgresTimelineFence fence;

    @BeforeAll
    static void startPair() throws Exception {
        network = Network.newNetwork();
        primary = new GenericContainer<>(IMAGE).withNetwork(network).withNetworkAliases("pg-a")
                .withEnv("POSTGRES_USER", USER).withEnv("POSTGRES_PASSWORD", PASSWORD)
                .withEnv("POSTGRES_DB", "kybernetes")
                .withCopyToContainer(Transferable.of(
                        "#!/bin/bash\necho 'host replication all all scram-sha-256' >> \"$PGDATA/pg_hba.conf\"\n",
                        0755), "/docker-entrypoint-initdb.d/10-replication.sh")
                .withCommand("postgres", "-c", "wal_level=replica", "-c", "max_wal_senders=5",
                        "-c", "hot_standby=on", "-c", "wal_keep_size=64")
                .withExposedPorts(5432)
                .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\n", 2)
                        .withStartupTimeout(Duration.ofMinutes(2)));
        primary.start();
        standby = new GenericContainer<>(IMAGE).withNetwork(network).withNetworkAliases("pg-b")
                .withEnv("PGPASSWORD", PASSWORD).withEnv("PGDATA", "/var/lib/postgresql/data/pgdata")
                .withCommand("bash", "-c", "until gosu postgres pg_basebackup -h pg-a -U " + USER
                        + " -D /var/lib/postgresql/data/pgdata -R -X stream; do sleep 1; done;"
                        + " exec gosu postgres postgres -D /var/lib/postgresql/data/pgdata")
                .withExposedPorts(5432)
                .waitingFor(Wait.forLogMessage(".*ready to accept read-only connections.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(2)));
        standby.start();
        primarySource = source(primary);
        standbySource = source(standby);
        memberAddresses = Map.of(serverAddress(primarySource), "pg-a", serverAddress(standbySource), "pg-b");
        fence = new PostgresTimelineFence("Harmonia", MEMBERS, OBSERVERS, LIFETIME, CLOCK);
    }

    @AfterAll
    static void stopPair() {
        for (GenericContainer<?> container : new GenericContainer<?>[] {standby, primary}) {
            if (container != null && container.isRunning()) {
                container.stop();
            }
        }
        if (network != null) {
            network.close();
        }
    }

    @Test
    @Order(1)
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-STATE-0001 live pair: only the primary is accepted as authoritative writer")
    void initialPrimaryIsTheOnlyAuthoritativeWriter() throws Exception {
        fence.observe(probeAll());
        assertTrue(fence.authorizeWriter("pg-a", 1).permitted());
        try (Connection writer = postgres(primarySource).openWriter(); Statement statement = writer.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS ha_probe (id INT PRIMARY KEY)");
            statement.execute("INSERT INTO ha_probe VALUES (1) ON CONFLICT DO NOTHING");
        }
        SQLException refused = assertThrows(SQLException.class, () -> postgres(standbySource).openWriter());
        assertEquals("ENDPOINT_IN_RECOVERY", refused.getMessage());
        assertTrue(awaitReplicated(), "standby did not replay the primary write");
    }

    @Test
    @Order(2)
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-STATE-0001 live promotion fences the former primary below the new timeline")
    void promotionFencesFormerPrimary() throws Exception {
        try (Connection connection = standbySource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("SELECT pg_promote(true, 60)");
            statement.execute("CHECKPOINT");
        }
        List<DatabaseMemberEvidence> evidence = probeAll();
        DatabaseMemberEvidence promoted = evidence.stream()
                .filter(row -> row.memberId().equals("pg-b")).findFirst().orElseThrow();
        assertEquals(DatabaseMemberRole.PRIMARY, promoted.role());
        assertTrue(promoted.timeline() > 1, "promotion must create a newer timeline");
        fence.observe(evidence);

        SQLNonTransientConnectionException fenced = assertThrows(SQLNonTransientConnectionException.class,
                () -> postgres(primarySource).openWriter());
        assertEquals("WRITER_TIMELINE_FENCED", fenced.getMessage());
        try (Connection writer = postgres(standbySource).openWriter(); Statement statement = writer.createStatement();
             ResultSet result = statement.executeQuery("SELECT count(*) FROM ha_probe")) {
            assertTrue(result.next());
            assertEquals(1, result.getInt(1));
        }
    }

    @Test
    @Order(3)
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-HALT-0002.01 functioning database survivor does not produce SYSTEM_HALT")
    void survivorPreventsGlobalHalt() {
        primary.stop();
        List<ControlDirective> published = new ArrayList<>();
        DatabaseIndependentHaltCoordinator coordinator = coordinator(published);

        HaltPropagationState state = coordinator.evaluatePairLoss(probeAll(), 3, 5);

        assertFalse(state.halted());
        assertEquals(PairLossCondition.SURVIVOR_DEGRADED, state.pairCondition());
        assertTrue(published.isEmpty());
    }

    @Test
    @Order(4)
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("KYBERNETES-HALT-0002.02/.03 live pair loss needs two observers and halts without PostgreSQL")
    void confirmedPairLossHaltsWithoutDatabase() {
        standby.stop();
        List<ControlDirective> published = new ArrayList<>();
        DatabaseIndependentHaltCoordinator coordinator = coordinator(published);
        coordinator.updateKnownRecipients(Set.of("agent-a:1", "agent-b:1"));

        List<DatabaseMemberEvidence> oneObserver = probe("central-a");
        assertEquals(PairLossCondition.INSUFFICIENT,
                coordinator.evaluatePairLoss(oneObserver, 3, 5).pairCondition());
        assertTrue(published.isEmpty());

        HaltPropagationState halted = coordinator.evaluatePairLoss(probeAll(), 3, 5);

        assertTrue(halted.halted());
        assertEquals(PairLossCondition.CONFIRMED, halted.pairCondition());
        assertEquals(Set.of("agent-a:1", "agent-b:1"), halted.unconfirmedRecipientIds());
        assertEquals(ControlDirective.Action.SYSTEM_HALT, published.getLast().action());
        assertEquals(published.getLast(), ControlDirective.fromWireMap(published.getLast().toWireMap()));
    }

    private static DatabaseIndependentHaltCoordinator coordinator(List<ControlDirective> published) {
        return new DatabaseIndependentHaltCoordinator("central-a", "Harmonia", MEMBERS, LIFETIME,
                new PairLossQualifier(), published::add, CLOCK);
    }

    private static List<DatabaseMemberEvidence> probeAll() {
        List<DatabaseMemberEvidence> evidence = new ArrayList<>();
        OBSERVERS.forEach(observer -> evidence.addAll(probe(observer)));
        return evidence;
    }

    private static List<DatabaseMemberEvidence> probe(String observer) {
        return List.of(new PostgresMemberProbe("Harmonia", "pg-a", observer, primarySource, LIFETIME, CLOCK).probe(),
                new PostgresMemberProbe("Harmonia", "pg-b", observer, standbySource, LIFETIME, CLOCK).probe());
    }

    private static AuthoritativePostgres postgres(DataSource source) {
        return new AuthoritativePostgres(source, fence, new MappedPostgresMemberIdentityResolver(memberAddresses));
    }

    private static boolean awaitReplicated() throws Exception {
        Instant deadline = Instant.now().plusSeconds(30);
        while (Instant.now().isBefore(deadline)) {
            try (Connection connection = standbySource.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery("SELECT count(*) FROM ha_probe")) {
                if (result.next() && result.getInt(1) == 1) {
                    return true;
                }
            } catch (SQLException notYetReplicated) {
                // The table may not have replayed yet; retry within the bounded deadline.
            }
            Thread.sleep(200);
        }
        return false;
    }

    private static String serverAddress(DataSource source) throws SQLException {
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT inet_server_addr()::text")) {
            result.next();
            return result.getString(1);
        }
    }

    private static DataSource source(GenericContainer<?> container) {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL("jdbc:postgresql://" + container.getHost() + ":" + container.getMappedPort(5432)
                + "/kybernetes?connectTimeout=2&socketTimeout=5&loginTimeout=3&sslmode=disable");
        source.setUser(USER);
        source.setPassword(PASSWORD);
        return source;
    }
}
