/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Test-only PostgreSQL HA, protected key and bounded transition fixtures shared by process scenarios. */
final class CentralProcessHaSupport {
    static final String DB_NAME = "themis";
    static final String DB_USER = "themis";
    static final String DB_PASSWORD = "central-process-db-password";
    static final String REPLICATION_PASSWORD = "central-process-replication";
    static final String JGROUPS_PASSWORD = "themis-jgroups-test-password";
    static final String SIGNING_PASSWORD = "central-process-signing-password";
    static final String DEPLOYMENT_IDENTITY_KEY_ID = "deployment-test-key";
    static final String ADMIN_IDENTITY = "oidc:" + "b".repeat(64);
    static final String OPERATOR_IDENTITY = "oidc:" + "c".repeat(64);

    private CentralProcessHaSupport() {
    }

    static Path createSigningKeyStore(Path path) throws Exception {
        Path keytool = Path.of(System.getProperty("java.home"), "bin", "keytool");
        Process process = new ProcessBuilder(keytool.toString(), "-genkeypair", "-alias", "central-live-key",
                "-keyalg", "Ed25519", "-storetype", "PKCS12", "-keystore", path.toString(), "-storepass",
                SIGNING_PASSWORD, "-keypass", SIGNING_PASSWORD, "-dname", "CN=Themis Central Test",
                "-validity", "3650", "-noprompt").redirectErrorStream(true).start();
        if (!process.waitFor(20, java.util.concurrent.TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IllegalStateException("bounded keytool generation timed out");
        }
        if (process.exitValue() != 0) {
            throw new IllegalStateException("test signing keystore generation failed: "
                    + new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
        }
        Files.setPosixFilePermissions(path, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        return path;
    }

    static Path writeBootstrapPolicy(Path path, PolicyRepositoryCodec codec) throws IOException {
        Files.write(path, codec.encode(ThemisCentralSatelliteSupport.bootstrapPolicyContent()));
        protect(path);
        return path;
    }

    static Path writeProtected(Path path, String value) throws IOException {
        Files.writeString(path, value);
        protect(path);
        return path;
    }


    static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }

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
        store.confirmEligibility(operationId, revision, UUID.randomUUID());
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


    static int availablePort() throws IOException {
        try (var socket = new java.net.ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    static int uniquePort(int... others) throws IOException {
        int candidate;
        boolean used;
        do {
            candidate = availablePort();
            used = false;
            for (int other : others) {
                if (other == candidate) {
                    used = true;
                    break;
                }
            }
        } while (used);
        return candidate;
    }


    static ProcessFixtures seedAuthority(DataSource dataSource, Path directory,
                                         PrivateKey deploymentIdentityPrivateKey) throws Exception {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
        var validator = new net.fhirfactory.harmonia.themis.core.validation.PolicyValidator();
        PolicyRepositoryContent content = new AuthorisationDictionaryGenerator(json, repositoryCodec, validator)
                .loadDefaultPolicyRepository();
        JdbcPolicyRepositoryStore store = new JdbcPolicyRepositoryStore(dataSource);
        JdbcPassportLedger ledger = new JdbcPassportLedger(dataSource);
        var eligibility = new net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility(dataSource);
        store.initialize();
        ledger.initialize();
        eligibility.initialize();
        commitEligibleFixture(store, repositoryCodec, content, UUID.randomUUID(), "process-fixture-bootstrap", 0);
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("INSERT INTO themis_identity_role_assignment "
                     + "(assignment_id, identity_id, role_id, granted_by) VALUES (?, ?, ?, ?)")) {
            for (Map.Entry<String, List<String>> identityRoles : Map.of(
                    ADMIN_IDENTITY, List.of("role.themis-administrator"),
                    OPERATOR_IDENTITY, List.of("role.themis-operator")).entrySet()) {
                for (String role : identityRoles.getValue()) {
                    statement.setObject(1, UUID.randomUUID());
                    statement.setString(2, identityRoles.getKey());
                    statement.setString(3, role);
                    statement.setString(4, "process-fixture-bootstrap");
                    statement.executeUpdate();
                }
            }
        }
        Path signingStore = directory.resolve("central-process-signing.p12");
        char[] password = SIGNING_PASSWORD.toCharArray();
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (var input = Files.newInputStream(signingStore)) {
            keyStore.load(input, password);
        }
        PrivateKey privateKey = (PrivateKey) keyStore.getKey("central-live-key", password);
        PassportSigner signer = new PassportSigner(privateKey, "central-live-key", new PassportCodec(json),
                new Ed25519SignatureService());
        Instant issuedAt = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        Passport administrator = new Passport(UUID.randomUUID(), ADMIN_IDENTITY, "role.themis-administrator",
                issuedAt.minusSeconds(1), issuedAt.plusSeconds(3600), ledger.currentAuthorityEpoch());
        Passport operator = new Passport(UUID.randomUUID(), OPERATOR_IDENTITY, "role.themis-operator",
                issuedAt.minusSeconds(1), issuedAt.plusSeconds(3600), ledger.currentAuthorityEpoch());
        SignedPassport signedAdministrator = signer.sign(administrator);
        SignedPassport signedOperator = signer.sign(operator);
        ledger.register(administrator);
        ledger.register(operator);
        Arrays.fill(password, '\0');
        return new ProcessFixtures(json, repositoryCodec, content, new PassportCodec(json), signedAdministrator,
                signedOperator, privateKey, deploymentIdentityPrivateKey);
    }

    static int competingLoads(JGroupsCentralManagementClient clientA, JGroupsCentralManagementClient clientB,
                              PolicyRepositoryContent candidate, SignedPassport administrator) throws Exception {
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CountDownLatch release = new CountDownLatch(1);
        try {
            Future<RepositoryRevision> left = workers.submit(() -> {
                release.await();
                return clientA.load(candidate, UUID.randomUUID(), 1, administrator);
            });
            Future<RepositoryRevision> right = workers.submit(() -> {
                release.await();
                return clientB.load(candidate, UUID.randomUUID(), 1, administrator);
            });
            release.countDown();
            return (loadCompleted(left) ? 1 : 0) + (loadCompleted(right) ? 1 : 0);
        } finally {
            release.countDown();
            workers.shutdownNow();
            if (!workers.awaitTermination(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("bounded competing-load workers did not terminate");
            }
        }
    }

    private static boolean loadCompleted(Future<RepositoryRevision> result) throws Exception {
        try {
            return result.get(30, TimeUnit.SECONDS).number() == 2;
        } catch (ExecutionException failed) {
            if (failed.getCause() instanceof CentralManagementFailureException) {
                return false;
            }
            throw failed;
        }
    }

    static Path writeConfiguration(Path directory, String nodeId, int bindPort, int peerPort,
                                   int managerPortA, int managerPortB, String jdbcUrl,
                                   Path databaseSecret, Path jgroupsSecret, Path transportStore,
                                   Path signingStore, Path signingSecret, Path journalSecret,
                                   Path deploymentTrustFile, Path bootstrapPolicy) throws IOException {
        return writeConfiguration(directory, "themis-process-cluster", nodeId, bindPort,
                List.of(bindPort, peerPort), List.of(managerPortA, managerPortB), jdbcUrl, databaseSecret,
                jgroupsSecret, transportStore, signingStore, signingSecret, journalSecret, deploymentTrustFile,
                bootstrapPolicy);
    }

    static Path writeConfiguration(Path directory, String clusterName, String nodeId, int bindPort,
                                   List<Integer> centralPorts, List<Integer> managerPorts, String jdbcUrl,
                                   Path databaseSecret, Path jgroupsSecret, Path transportStore,
                                   Path signingStore, Path signingSecret, Path journalSecret,
                                   Path deploymentTrustFile, Path bootstrapPolicy) throws IOException {
        return writeConfiguration(directory, clusterName, nodeId, bindPort, centralPorts, managerPorts, jdbcUrl,
                List.of(), databaseSecret, jgroupsSecret, transportStore, signingStore, signingSecret, journalSecret,
                deploymentTrustFile, bootstrapPolicy);
    }

    static Path writeConfiguration(Path directory, String clusterName, String nodeId, int bindPort,
                                   List<Integer> centralPorts, List<Integer> managerPorts, String jdbcUrl,
                                   List<String> memberJdbcUrls, Path databaseSecret, Path jgroupsSecret,
                                   Path transportStore, Path signingStore, Path signingSecret, Path journalSecret,
                                   Path deploymentTrustFile, Path bootstrapPolicy) throws IOException {
        Path nodeDirectory = Files.createDirectories(directory.resolve(nodeId));
        Path journalDirectory = Files.createDirectories(nodeDirectory.resolve("journal"));
        Files.setPosixFilePermissions(journalDirectory, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE));
        String identity = "oidc:" + "a".repeat(64);
        Path config = nodeDirectory.resolve("central.properties");
        String initialHosts = centralPorts.stream().map(port -> "127.0.0.1[" + port + "]")
                .collect(java.util.stream.Collectors.joining(","));
        String allowedMemberHosts = java.util.stream.Stream.concat(centralPorts.stream(), managerPorts.stream())
                .map(port -> "127.0.0.1/" + port).collect(java.util.stream.Collectors.joining(","));
        String memberJdbcUrlProperty = memberJdbcUrls.isEmpty() ? "" : "database.memberJdbcUrls="
                + String.join(",", memberJdbcUrls) + "\n";
        Files.writeString(config, """
                central.nodeId=%s
                central.clusterName=%s
                central.heartbeatIntervalMillis=500
                database.jdbcUrl=%s
                %s
                database.username=%s
                database.passwordFile=%s
                transport.bindAddress=127.0.0.1
                transport.bindPort=%d
                transport.initialHosts=%s
                transport.allowedMemberHosts=%s
                transport.keyStore=%s
                transport.keyStoreType=JCEKS
                transport.passwordFile=%s
                transport.keyAlias=themis-test
                signing.keyStore=%s
                signing.keyStoreType=PKCS12
                signing.passwordFile=%s
                signing.keyAlias=central-live-key
                identity.issuer=%s
                identity.audience=themis-central
                identity.jwksUri=%s
                deploymentIdentity.keyId=%s
                deploymentIdentity.publicKeyFile=%s
                journal.file=%s
                journal.hmacKeyFile=%s
                bootstrap.policyFile=%s
                bootstrap.roleId=bootstrap-role
                bootstrap.identityIds=%s
                satellite.identityBindings=satellite-test=%s
                passport.maximumLifetimeSeconds=7200
                """.formatted(nodeId, clusterName, jdbcUrl, memberJdbcUrlProperty, DB_USER, databaseSecret, bindPort,
                initialHosts,
                allowedMemberHosts, transportStore, jgroupsSecret, signingStore, signingSecret,
                "https://identity.example.invalid/realms/harmonia",
                "https://identity.example.invalid/realms/harmonia/protocol/openid-connect/certs",
                DEPLOYMENT_IDENTITY_KEY_ID, deploymentTrustFile, journalDirectory.resolve("occurrences.jsonl"),
                journalSecret, bootstrapPolicy, identity, identity));
        return config;
    }


    static JGroupsCentralManagementClient managementClient(String memberId, String targetCentralId,
                                                            int memberPort, int managerPortA, int managerPortB,
                                                            int centralPortA, int centralPortB, Path transportStore,
                                                            Path jgroupsSecret, CentralManagementMessageCodec codec)
            throws IOException {
        return managementClient(memberId, targetCentralId, memberPort, List.of(managerPortA, managerPortB),
                List.of(centralPortA, centralPortB), transportStore, jgroupsSecret, codec);
    }

    static JGroupsCentralManagementClient managementClient(String memberId, String targetCentralId,
                                                            int memberPort, List<Integer> managerPorts,
                                                            List<Integer> centralPorts, Path transportStore,
                                                            Path jgroupsSecret, CentralManagementMessageCodec codec)
            throws IOException {
        String password = Files.readString(jgroupsSecret).strip();
        List<String> initialHosts = centralPorts.stream().map(port -> "127.0.0.1[" + port + "]").toList();
        List<String> allowedHosts = java.util.stream.Stream.concat(centralPorts.stream(), managerPorts.stream())
                .map(port -> "127.0.0.1/" + port).toList();
        var configuration = new JGroupsTransportConfiguration("127.0.0.1", memberPort, initialHosts,
                allowedHosts, transportStore.toString(), "JCEKS", password, "themis-test");
        return new JGroupsCentralManagementClient(memberId, targetCentralId, "themis-process-cluster",
                configuration, codec, Duration.ofSeconds(20));
    }

    static Process startCentral(Path config, Path log) throws Exception {
        return startCentral(config, log, true);
    }

    static Process startCentral(Path config, Path log, boolean processingPermission) throws Exception {
        return startCentral(config, log, processingPermission, null);
    }

    static Process startCentral(Path config, Path log, boolean processingPermission,
                                boolean essentialProcessingPermission) throws Exception {
        return startCentral(config, log, processingPermission, essentialProcessingPermission,
                null, null, null, null);
    }

    static Process startCentral(Path config, Path log, boolean processingPermission, String blockedAuditOperationId)
            throws Exception {
        return startCentral(config, log, processingPermission, blockedAuditOperationId, null, null, null);
    }

    static Process startCentral(Path config, Path log, boolean processingPermission, String blockedAuditOperationId,
                                Path auditWithholdFile, Path acknowledgementLog, Path processingPermissionFile)
            throws Exception {
        return startCentral(config, log, processingPermission, processingPermission, blockedAuditOperationId,
                auditWithholdFile, acknowledgementLog, processingPermissionFile);
    }

    static Process startCentral(Path config, Path log, boolean processingPermission,
                                boolean essentialProcessingPermission, String blockedAuditOperationId,
                                Path auditWithholdFile, Path acknowledgementLog, Path processingPermissionFile)
            throws Exception {
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        Path withholdPath = auditWithholdFile == null ? auditWithholdFile(log) : auditWithholdFile;
        Path acknowledgementPath = acknowledgementLog == null ? auditAcknowledgementLog(log) : acknowledgementLog;
        Path permissionPath = processingPermissionFile == null ? processingPermissionFile(log)
                : processingPermissionFile;
        ProcessBuilder command = new ProcessBuilder(java.toString(),
                "-Dthemis.test.processing-permission=" + processingPermission,
                "-Dthemis.test.essential-processing-permission=" + essentialProcessingPermission);
        command.command().add("-Dthemis.test.control-signal-file="
                + log.getParent().resolve("central-control-signals.log"));
        command.command().add("-Dthemis.test.post-commit-audit-operation-file="
                + log.resolveSibling(log.getFileName() + ".audit-operation-id"));
        command.command().add("-Dthemis.test.audit-withhold-operation-id-file=" + withholdPath);
        command.command().add("-Dthemis.test.audit-acknowledgement-log-file=" + acknowledgementPath);
        command.command().add("-Dthemis.test.processing-permission-file=" + permissionPath);
        if (blockedAuditOperationId != null) {
            command.command().add("-Dthemis.test.post-commit-audit-operation-id=" + blockedAuditOperationId);
        }
        command.command().addAll(List.of("-cp", classpath,
                "net.fhirfactory.harmonia.themis.central.launch.ThemisCentralApplication", config.toString()));
        return command.redirectErrorStream(true).redirectOutput(log.toFile()).start();
    }

    static Path auditWithholdFile(Path log) {
        return log.resolveSibling(log.getFileName() + ".audit-withhold");
    }

    static Path auditAcknowledgementLog(Path log) {
        return log.resolveSibling(log.getFileName() + ".audit-acknowledgements");
    }

    static Path processingPermissionFile(Path log) {
        return log.resolveSibling(log.getFileName() + ".processing-permission");
    }

    static void awaitStatus(Process process, Path log, String status, int timeoutSeconds) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(timeoutSeconds).toNanos();
        while (System.nanoTime() < deadline) {
            if (Files.exists(log) && Files.readString(log).contains(status)) {
                return;
            }
            if (!process.isAlive()) {
                throw new IllegalStateException("Central process exited before readiness: " + Files.readString(log));
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("Central readiness timed out: "
                + (Files.exists(log) ? Files.readString(log) : "no startup output"));
    }



    static void stop(Process process) throws InterruptedException {
        if (process == null || !process.isAlive()) {
            return;
        }
        process.destroy();
        if (!process.waitFor(5, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Central child process did not terminate within the bounded interval");
            }
        }
    }

    record ProcessFixtures(CanonicalJsonCodec json, PolicyRepositoryCodec repositoryCodec,
                           PolicyRepositoryContent initialContent, PassportCodec passportCodec,
                           SignedPassport administratorPassport, SignedPassport operatorPassport,
                           PrivateKey signingPrivateKey, PrivateKey deploymentIdentityPrivateKey) {
    }

    private static void protect(Path path) throws IOException {
        Files.setPosixFilePermissions(path, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
    }

    static PolicyRepositoryContent withPolicyName(PolicyRepositoryContent source, String suffix) {
        java.util.TreeMap<String, NamedPolicy> policies = new java.util.TreeMap<>(source.policies());
        NamedPolicy current = policies.get("policy.themis-infrastructure");
        if (current == null || suffix == null || suffix.isBlank()) {
            throw new IllegalArgumentException("process candidate requires a named infrastructure policy");
        }
        policies.put(current.id(), new NamedPolicy(current.id(), current.name() + " " + suffix));
        return new PolicyRepositoryContent(source.softwareRelease(), policies, source.profileItems(),
                source.profiles(), source.roles());
    }
}