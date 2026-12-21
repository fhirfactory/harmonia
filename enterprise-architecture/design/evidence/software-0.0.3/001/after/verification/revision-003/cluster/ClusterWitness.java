/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.spec.*;
import java.sql.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import javax.crypto.KeyGenerator;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kleio.core.*;
import net.fhirfactory.harmonia.kleio.core.transport.*;
import net.fhirfactory.harmonia.model.core.information.entity.*;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationRepresentation;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.central.distribution.ClusterPolicy;
import org.jgroups.Address;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Four independent JVMs. The parent owns test topology and independent SQL
 * observations. Each child receives its own signing material via a private
 * pipe. The two producers have no database access. The live-policy profile
 * evaluates producer grants on each host. Operational assignment, evidence
 * references and route selection remain controlled fixture facts.
 */
public final class ClusterWitness {
    private static final String DATABASE = "kleio";
    private static final String ADMIN_USER = "owner";
    private static final String ADMIN_PASSWORD = UUID.randomUUID().toString();
    private static final String REPLICATION_PASSWORD = UUID.randomUUID().toString();

    /** The first two roles are writers. The remaining two are independent sending JVMs. */
    private record Node(UUID id, int port, KeyPair pair) { }

    /** Stop each child even after an assertion failure. Never leave an unfenced old writer. */
    private record Child(Process process, DataOutputStream out, Path ready) implements AutoCloseable {
        @Override public void close() throws Exception {
            if (process.isAlive()) {
                out.close();
                if (!process.waitFor(8, TimeUnit.SECONDS)) {
                    process.destroyForcibly();
                    assertTrue(process.waitFor(5, TimeUnit.SECONDS));
                }
            }
        }

        void awaitReady() throws Exception {
            long end = System.nanoTime() + Duration.ofSeconds(30).toNanos();
            while (!Files.exists(ready) && process.isAlive() && end - System.nanoTime() > 0) {
                Thread.sleep(50);
            }
            assertTrue(process.isAlive() && Files.exists(ready), "Child did not become ready");
        }
    }

    private ClusterPolicy.Distribution policy;
    private final RestartFault fault;
    private final String group = "Audit-" + UUID.randomUUID();
    private final UUID id = UUID.randomUUID();
    private final UUID operation = UUID.randomUUID();
    private final List<Node> nodes = new ArrayList<>();
    private final String password = UUID.randomUUID().toString();
    private final Path directory;

    private ClusterWitness() throws Exception {
        directory = Files.createTempDirectory(Path.of(System.getProperty("java.io.tmpdir")), "cluster-");
        fault = new RestartFault(directory);
        var signer = KeyPairGenerator.getInstance("Ed25519");
        var reserved = new ArrayList<ServerSocket>();
        try {
            for (int i = 0; i < 4; i++) {
                var socket = new ServerSocket(0);
                reserved.add(socket);
                nodes.add(new Node(UUID.randomUUID(), socket.getLocalPort(), signer.generateKeyPair()));
            }
        } finally {
            for (var socket : reserved) { socket.close(); }
        }
        var keys = KeyStore.getInstance("JCEKS");
        keys.load(null, password.toCharArray());
        keys.setKeyEntry("audit", KeyGenerator.getInstance("AES").generateKey(), password.toCharArray(), null);
        try (var out = Files.newOutputStream(directory.resolve("group.jceks"))) {
            keys.store(out, password.toCharArray());
        }
    }

    /** Pass secrets only over standard input, with no command-line or file-based private keys. */
    private Child start(int index, DataSource database) throws Exception {
        var ready = directory.resolve(UUID.randomUUID().toString());
        var process = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), ClusterWitness.class.getName(), "child")
                .redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        var out = new DataOutputStream(process.getOutputStream());
        var child = new Child(process, out, ready);
        try {
            out.writeUTF(ready.toString());
            out.writeUTF(group);
            out.writeUTF(password);
            out.writeInt(index);
            out.writeUTF(id.toString());
            out.writeUTF(operation.toString());
            out.writeUTF(Base64.getEncoder().encodeToString(nodes.get(index).pair().getPrivate().getEncoded()));
            for (var node : nodes) {
                out.writeUTF(node.id().toString());
                out.writeInt(node.port());
                out.writeUTF(Base64.getEncoder().encodeToString(node.pair().getPublic().getEncoded()));
            }
            fault.provision(out,index);
            out.writeBoolean(policy != null);
            if (policy != null) policy.send(out, index);
            if (database instanceof PGSimpleDataSource data) {
                out.writeUTF(data.getURL());
                out.writeUTF(data.getUser());
                out.writeUTF(data.getPassword());
            }
            out.flush();
            child.awaitReady();
            System.out.println("Ready role " + index + " PID " + process.pid());
            return child;
        } catch (Exception | AssertionError failed) {
            child.close();
            throw failed;
        }
    }

    /** Release both producers only when the two providers and both Satellites have joined. */
    private static void submit(Child satellite, Child central) throws Exception {
        satellite.out().writeUTF(central.ready().toString());
        satellite.out().flush();
    }

    private static void confirmed(Child satellite) throws Exception {
        assertTrue(satellite.process().waitFor(40, TimeUnit.SECONDS));
        assertEquals(0, satellite.process().exitValue(), "No exact signed receipt");
    }

    /** No shared state between the parent and a participant except synthetic configuration and a route hint. */
    private static void participant() throws Exception {
        var in = new DataInputStream(System.in);
        var ready = Path.of(in.readUTF());
        var group = in.readUTF();
        var password = in.readUTF();
        int index = in.readInt();
        var id = UUID.fromString(in.readUTF());
        var op = new AuditOperation(UUID.fromString(in.readUTF()), "synthetic", "fixed", null, 1L,
                null, null, null, null);
        var signer = KeyFactory.getInstance("Ed25519");
        var key = signer.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(in.readUTF())));
        var ids = new ArrayList<UUID>();
        var ports = new ArrayList<Integer>();
        var trust = new HashMap<String, PublicKey>();
        for (int i = 0; i < 4; i++) {
            ids.add(UUID.fromString(in.readUTF()));
            ports.add(in.readInt());
            var anchor = signer.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(in.readUTF())));
            if ((i < 2) != (index < 2)) {
                trust.put(ids.get(i).toString(), anchor);
            }
        }
        var config = new JGroupsTransportConfiguration("127.0.0.1", ports.get(index),
                ports.stream().map(p -> "127.0.0.1[" + p + "]").toList(),
                ports.stream().map(p -> "127.0.0.1/" + p).toList(),
                ready.resolveSibling("group.jceks").toString(), "JCEKS", password, "audit");
        var bytes = RestartFault.content();
        var expected = parcel(id, bytes, Map.of(10, DETECTOR));
        var owner = RestartFault.receive(in,index);
        try (var local = in.readBoolean() ? ClusterPolicy.receive(in,index) : null;
             var channel = new ProtectedAuditChannel(config, ids.get(index), key, new TrustAnchors(trust), index < 2)) {
            if (index < 2) {
                var source = new PGSimpleDataSource();
                source.setURL(in.readUTF());
                source.setUser(in.readUTF());
                source.setPassword(in.readUTF());
                if (local == null) throw new IllegalStateException("Live policy required");
                var authority = new GovernedCentralAuthority.Host() {
                    /** The fixture supplies the assignment. Each Central checks the local live session. */
                    public GovernedCentralAuthority.Assessment assess(UUID member, AuditParcel source, boolean importing) {
                        if (importing || !expected.sameAssertion(source)) throw new SecurityException();
                        var session = Objects.requireNonNull(local.sessions().get(ids.indexOf(member)));
                        var facts = new AuditEnforcement.Facts(ids.get(index),java.time.Instant.now().plusSeconds(2),
                                AuditEnforcement.Capability.AVAILABLE,AuditEnforcement.Verdict.PERMIT,
                                AuditEnforcement.Obligation.ARCHITECTURAL,true,true,true,false,true,false,false);
                        return new GovernedCentralAuthority.Assessment(session,DETECTOR,op,member,facts);
                    }
                    public CentralCapacity.Work workload(UUID member, AuditCentral.Admission ignored, AuditParcel source) {
                        return CentralCapacity.Work.LIVE;
                    }
                    public boolean mayRespond(UUID peer, AuditCentral.Admission verified, AuditParcel stored) {
                        if (index == 0) RestartFault.pause(ready.getParent());
                        return ids.subList(2,4).contains(peer) && expected.sameAssertion(stored) && op.equals(verified.operation());
                    }
                };
                var history = new HistoricalEvidence() {
                    /** This fixture owns inline bytes only. */
                    public Optional<Binding> select(AuditParcel parcel) { return Optional.empty(); }
                    public Resolution resolve(Binding binding) { throw new SecurityException(); }
                };
                AuditCentral.start(channel, group, source, component("central", index + 1),
                        KleioPersistenceStartupConfiguration.loadDefault(), history, authority, index, 2, () -> true);
                try (var output = new DataOutputStream(Files.newOutputStream(ready))) {
                    org.jgroups.util.Util.writeAddress(channel.address(), output);
                }
                in.read();
            } else {
                var source = parcel(id, bytes, Map.of(10 + index, DETECTOR));
                var host = new AuditProducerHost.Authority() {
                    volatile Address destination;
                    final java.util.concurrent.CompletableFuture<JGroupsAuditExchange.VerifiedReceipt> proof =
                            new java.util.concurrent.CompletableFuture<>();
                    /** Observe the production callback without granting or settling custody here. */
                    public void confirmed(JGroupsAuditExchange.VerifiedReceipt receipt) { proof.complete(receipt); }
                    public Address destination() { return destination; }
                    public boolean accepts(UUID member, AuditSatellite.Submission input, byte[] binding) {
                        return ids.subList(0, 2).contains(member) && MessageDigest.isEqual(binding, op.binding());
                    }
                    public AuditAgent.Configuration configuration(SoftwareComponentInstanceReference component) {
                        assertEquals(expected.getOrigin(), component);
                        return new AuditAgent.Configuration(AuditPriority.HIGH, AuditLevelAssignment.NORMAL);
                    }
                    /** Only a replayable trusted port has an assignment for this original occurrence. */
                    public AuditAgent.Decision decide(SoftwareComponentInstanceReference component, InformationUnit unit,
                            InformationRepresentation representation, Topic supplied, AuditPriority priority) {
                        throw new SecurityException("No new raw capture assignment");
                    }
                    public AuditOperation operation(AuditParcel parcel, InformationUnit unit) { return op; }
                    public boolean permitted(AuditSatellite.Submission request) {
                        return destination != null && expected.sameAssertion(request.parcel())
                                && op.equals(request.operation()) && !request.journalImport();
                    }
                    /** Supply the fixture assignment. The host independently checks its live Passport session. */
                    public AuditProducerHost.Dispatch verify(AuditSatellite.Submission request) {
                        if (!permitted(request)) throw new SecurityException();
                        return new AuditProducerHost.Dispatch(op, new AuditEnforcement.Facts(ids.get(index),
                                java.time.Instant.now().plusSeconds(2), AuditEnforcement.Capability.AVAILABLE,
                                AuditEnforcement.Verdict.PERMIT, AuditEnforcement.Obligation.ARCHITECTURAL,
                                true,true,true,false,true,false,false));
                    }
                    public void fault() { throw new AssertionError("Custody failed"); }
                    public void escalate(UUID occurrence, long age) {
                        assertEquals(expected.getIdentifier(), occurrence);
                        assertTrue(age >= AuditTiming.supplied().values().get("agent.escalation"));
                        System.err.println("Original historical fixture age triggered escalation");
                    }
                };
                try (var producer = new AuditProducerHost(expected.getOrigin(), channel, group, host,
                        java.time.Clock.systemUTC(), owner.directory(), owner.key(),
                        local == null ? null : Objects.requireNonNull(local.sessions().get(index)))) {
                    var recovery = producer.custody();
                    boolean resumed = recovery.outstanding() > 0;
                    if (resumed) {
                        assertTrue(RestartFault.enabled() && index == 2);
                        assertTrue(recovery.outstanding(id).parcel().sameAssertion(source));
                        System.err.println("PASS reopened original custody without caller resubmission");
                    }
                    Files.createFile(ready);
                    try (var route = new DataInputStream(Files.newInputStream(Path.of(in.readUTF())))) {
                        host.destination = org.jgroups.util.Util.readAddress(route);
                    }
                    if (!resumed) {
                        var first = recovery.capture(source, op, false);
                        System.err.println("Sender=" + index + " first=" + first.status());
                    }
                    var receipt = host.proof.get(30, TimeUnit.SECONDS);
                    assertTrue(receipt.matches(expected));
                    assertTrue(receipt.matchesOperation(op.binding(), false));
                    // Owner notification precedes local file settlement.
                    long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
                    while (recovery.outstanding() > 0 && end - System.nanoTime() > 0) Thread.sleep(10);
                    assertEquals(0, recovery.outstanding());
                    Files.writeString(ready, receipt.recorded().toString());
                }
            }
        }
    }

    /** Test normal convergence first. Then fence every original writer and repeat after promotion. */
    public static void main(String[] args) throws Exception {
        if (args.length != 0) {
            participant();
            return;
        }
        var witness = new ClusterWitness();
        if ("live".equals(System.getenv("KLEIO_WITNESS_POLICY"))) {
            ClusterPolicy.run(witness.directory, policy -> {
                witness.policy = policy;
                witness.exercise();
            });
        } else throw new IllegalArgumentException("Set KLEIO_WITNESS_POLICY=live");
    }

    private void exercise() throws Exception {
        try (var network = Network.newNetwork(); var primary = primaryContainer(network);
             var standby = standbyContainer(network)) {
            primary.start();
            var owner = dataSource(primary, ADMIN_USER, ADMIN_PASSWORD);
            String writerKey = UUID.randomUUID().toString();
            try (var in = ClusterWitness.class.getResourceAsStream("/db/kleio-audit-schema.sql")) {
                executeSql(owner, new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            }
            executeSql(owner, "CREATE ROLE writer LOGIN PASSWORD '" + writerKey + "'");
            executeSql(owner, "GRANT USAGE ON SCHEMA kleio TO writer");
            executeSql(owner, "GRANT SELECT, INSERT ON kleio.audit_context, kleio.audit_value, "
                    + "kleio.audit_context_route, kleio.audit_context_security, kleio.audit_context_source_label TO writer");
            String readerKey = UUID.randomUUID().toString();
            String observerKey = UUID.randomUUID().toString();
            executeSql(owner, "CREATE ROLE reader LOGIN PASSWORD '" + readerKey + "'");
            executeSql(owner, "CREATE ROLE observer LOGIN PASSWORD '" + observerKey + "'");
            executeSql(owner, "GRANT USAGE ON SCHEMA kleio TO reader, observer");
            executeSql(owner, "GRANT SELECT ON kleio.audit_context, kleio.audit_value, kleio.audit_context_route, "
                    + "kleio.audit_context_security, kleio.audit_context_source_label TO reader");
            executeSql(owner, "GRANT SELECT ON kleio.audit_context, kleio.audit_value TO observer");
            configureReplication(primary);
            standby.start();
            awaitSynchronousStandby(owner);
            var before = dataSource(primary, "writer", writerKey);
            var after = dataSource(standby, "writer", writerKey);
            var reader = dataSource(standby, "reader", readerKey);
            var observer = dataSource(standby, "observer", observerKey);
            var primaryReader = dataSource(primary, "reader", readerKey);
            awaitQuery(observer, "SELECT CASE WHEN NOT has_table_privilege('kleio.audit_context','INSERT') "
                    + "AND NOT has_table_privilege('kleio.audit_context_route','SELECT') THEN 1 ELSE 0 END", 1);
            awaitQuery(primaryReader, "SELECT CASE WHEN NOT has_table_privilege('kleio.audit_value','INSERT') "
                    + "AND NOT has_table_privilege('kleio.audit_context','UPDATE') THEN 1 ELSE 0 END", 1);
            System.out.println("PASS distinct writer, read-only reconstruction and isolated observation privileges");
            AuditParcel established;
            try (var a = start(0, before); var b = start(1, before);
                 var x = start(2, null); var y = start(3, null)) {
                submit(x, a);
                if (RestartFault.enabled()) fault.interrupt(x.process(), id);
                submit(y, b);
                try {
                    if (!RestartFault.enabled()) confirmed(x);
                    confirmed(y);
                } finally {
                    // Keep only fixed PostgreSQL diagnostic categories. Never emit SQL or parameter values.
                    String diagnostics = primary.getLogs();
                    for (String reason : List.of("lock timeout", "statement timeout", "deadlock detected")) {
                        System.out.println("Database " + reason + " count=" + diagnostics.lines()
                                .filter(line -> line.contains("ERROR:") && line.contains(reason)).count());
                    }
                }
                awaitQuery(observer, "SELECT count(*) FROM kleio.audit_context WHERE pg_is_in_recovery()", 1);
                established = store(reader).retrieve(id).orElseThrow();
                assertArrayEquals(RestartFault.content(), established.getInformation().getContent().getData().orElseThrow());
                assertEquals(1, store(primaryReader).retrieve(id).stream().count());
                assertEquals(2, established.getRouting().size());
                if (!RestartFault.enabled()) assertEquals(definedTime(established), Files.readString(x.ready()));
                assertEquals(definedTime(established), Files.readString(y.ready()));
                System.out.println("PASS two independent senders, two Central instances, one synchronous immutable event");
            }
            primary.stop();
            assertFalse(primary.isRunning());
            promoteStandby(standby);
            awaitWritable(after);
            try (var recovered = start(1, after); var x = start(2, null)) {
                assertEquals(RestartFault.enabled(), fault.pending(id));
                submit(x, recovered);
                confirmed(x);
                assertEquals(definedTime(established), Files.readString(x.ready()));
                assertFalse(fault.pending(id));
                assertEquals(collect(reader), established);
                awaitQuery(observer, "SELECT count(*) FROM kleio.audit_context", 1);
                awaitQuery(observer, "SELECT count(*) FROM kleio.audit_value", 1);
                System.out.println("PASS new peer processes after promotion confirmed original receipt time, route and Value");
            }
        }
    }

    private AuditParcel collect(DataSource source) {
        return store(source).retrieve(id).orElseThrow();
    }

    private static String definedTime(AuditParcel assertion) {
        return assertion.getTimePersisted().orElseThrow().toString();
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
