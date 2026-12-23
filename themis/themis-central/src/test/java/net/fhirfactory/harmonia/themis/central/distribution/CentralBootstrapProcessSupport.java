/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.Instant;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Protected properties-file construction for the independent production Bootstrap process scenario. */
final class CentralBootstrapProcessSupport {
    private static final AtomicInteger NEXT_JGROUPS_TEST_PORT = new AtomicInteger(18_000);
    private CentralBootstrapProcessSupport() {
    }

    static Path writeConfiguration(Path directory, String centralId, String clusterName,
                                   int centralPort, int managementPort, String jdbcUrl,
                                   Path databasePassword, Path transportStore, Path transportPassword,
                                   Path signingStore, Path signingPassword, Path deploymentPublicKey,
                                   Path journalKey, Path bootstrapPolicy, Path initialRepository,
                                   Path bootstrapEvidence, String bootstrapIdentityId,
                                   List<String> initialRoleAssignments, String satelliteIdentityId,
                                   String identityIssuer, String jwksUri) throws IOException {
        Path nodeDirectory = Files.createDirectories(directory.resolve(centralId));
        Path journalDirectory = Files.createDirectories(nodeDirectory.resolve("journal"));
        Files.setPosixFilePermissions(journalDirectory, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE));
        Path config = nodeDirectory.resolve("central.properties");
        Files.writeString(config, """
                central.nodeId=%s
                central.clusterName=%s
                central.heartbeatIntervalMillis=500
                database.jdbcUrl=%s
                database.username=%s
                database.passwordFile=%s
                transport.bindAddress=127.0.0.1
                transport.bindPort=%d
                transport.initialHosts=127.0.0.1[%d]
                transport.allowedMemberHosts=127.0.0.1/%d,127.0.0.1/%d
                transport.keyStore=%s
                transport.keyStoreType=JCEKS
                transport.passwordFile=%s
                transport.keyAlias=themis-test
                signing.keyStore=%s
                signing.keyStoreType=PKCS12
                signing.passwordFile=%s
                signing.keyAlias=central-live-key
                identity.issuer=%s
                identity.audience=themis-api
                identity.jwksUri=%s
                deploymentIdentity.keyId=%s
                deploymentIdentity.publicKeyFile=%s
                journal.file=%s
                journal.hmacKeyFile=%s
                bootstrap.policyFile=%s
                bootstrap.roleId=bootstrap-role
                bootstrap.identityIds=%s
                bootstrap.initialRepositoryFile=%s
                bootstrap.identityEvidenceFile=%s
                bootstrap.initialRoleAssignments=%s
                satellite.identityBindings=satellite-bootstrap=%s
                passport.maximumLifetimeSeconds=7200
                """.formatted(centralId, clusterName, jdbcUrl, CentralProcessHaSupport.DB_USER,
                databasePassword, centralPort, centralPort, centralPort, managementPort, transportStore,
                transportPassword, signingStore, signingPassword, identityIssuer, jwksUri,
                CentralProcessHaSupport.DEPLOYMENT_IDENTITY_KEY_ID, deploymentPublicKey,
                journalDirectory.resolve("occurrences.jsonl"), journalKey, bootstrapPolicy,
                bootstrapIdentityId, initialRepository, bootstrapEvidence,
                String.join(",", initialRoleAssignments), satelliteIdentityId));
        return config;
    }

    static FreshBootstrapProcess startFreshBootstrap(Path directory, String centralId, String clusterName,
                                                     int centralPort, int managerPort, String jdbcUrl,
                                                     Path databasePassword, Path transportStore,
                                                     Path transportPassword, Path signingStore,
                                                     Path signingPassword, Path deploymentPublicKey,
                                                     Path journalKey, Path bootstrapPolicy,
                                                     KeycloakProviderFixture keycloak,
                                                     CentralProcessHaSupport.ProcessFixtures fixtures)
            throws Exception {
        PreparedBootstrap prepared = prepareFreshBootstrap(directory, centralId, clusterName, centralPort,
                managerPort, jdbcUrl, databasePassword, transportStore, transportPassword, signingStore,
                signingPassword, deploymentPublicKey, journalKey, bootstrapPolicy, keycloak, fixtures);
        return startPreparedBootstrap(prepared, keycloak, fixtures, null, null);
    }

    static PreparedBootstrap prepareFreshBootstrap(Path directory, String centralId, String clusterName,
                                                   int centralPort, int managerPort, String jdbcUrl,
                                                   Path databasePassword, Path transportStore,
                                                   Path transportPassword, Path signingStore,
                                                   Path signingPassword, Path deploymentPublicKey,
                                                   Path journalKey, Path bootstrapPolicy,
                                                   KeycloakProviderFixture keycloak,
                                                   CentralProcessHaSupport.ProcessFixtures fixtures)
            throws Exception {
        Path nodeDirectory = Files.createDirectories(directory.resolve(centralId));
        Path initialRepository = nodeDirectory.resolve("initial-repository.json");
        Files.write(initialRepository, fixtures.repositoryCodec().encode(fixtures.initialContent()));
        Files.setPosixFilePermissions(initialRepository, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        String bootstrapEvidence = keycloak.authenticate("themis-live-bootstrap", "themis-live-bootstrap-password");
        String administratorEvidence = keycloak.authenticate("themis-live-admin", "themis-live-admin-password");
        String userEvidence = keycloak.authenticate("themis-live-user", "themis-live-password");
        var bootstrapIdentity = keycloak.verifier.verify(bootstrapEvidence);
        var userIdentity = keycloak.verifier.verify(userEvidence);
        Path bootstrapEvidenceFile = CentralProcessHaSupport.writeProtected(
                nodeDirectory.resolve("bootstrap-identity.jwt"), bootstrapEvidence);
        Path administratorEvidenceFile = CentralProcessHaSupport.writeProtected(
                nodeDirectory.resolve("administrator-identity.jwt"), administratorEvidence);
        Path userEvidenceFile = CentralProcessHaSupport.writeProtected(
                nodeDirectory.resolve("user-identity.jwt"), userEvidence);
        List<String> assignments = List.of(
                "role.themis-administrator=" + administratorEvidenceFile,
                "role.themis-operator=" + userEvidenceFile,
                "role.themis-satellite-agent=" + userEvidenceFile,
                "role.patient-reader=" + userEvidenceFile);
        Path config = writeConfiguration(directory, centralId, clusterName, centralPort, managerPort,
                jdbcUrl, databasePassword, transportStore, transportPassword, signingStore, signingPassword,
                deploymentPublicKey, journalKey, bootstrapPolicy, initialRepository, bootstrapEvidenceFile,
                bootstrapIdentity.identityId(), assignments, userIdentity.identityId(), keycloak.issuer,
                keycloak.jwksUri.toString());
        return new PreparedBootstrap(directory, centralId, clusterName, centralPort, managerPort, config,
                transportStore, transportPassword, databasePassword, bootstrapEvidence, administratorEvidence,
                userEvidence, bootstrapIdentity.identityId(), userIdentity.identityId());
    }

    static FreshBootstrapProcess startPreparedBootstrap(PreparedBootstrap prepared,
                                                        KeycloakProviderFixture keycloak,
                                                        CentralProcessHaSupport.ProcessFixtures fixtures,
                                                        Path auditWithholdFile, Path acknowledgementLog)
            throws Exception {
        Path log = prepared.directory().resolve(prepared.centralId() + ".log");
        // Only the prepared recovery launch gets import permission. Fresh launches and all preceding
        // denied restart attempts retain ordinary submission authority alone.
        String recoverySource = acknowledgementLog == null ? null : prepared.centralId();
        Process central = CentralProcessHaSupport.startCentral(prepared.configuration(), log, true, true, null,
                auditWithholdFile, acknowledgementLog, null, recoverySource);
        try {
            CentralProcessHaSupport.awaitStatus(central, log, "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            if (recoverySource != null && Files.readAllLines(acknowledgementLog).stream()
                    .noneMatch(line -> line.startsWith("IMPORT_PERMITTED operationId="))) {
                throw new IllegalStateException("Missing independent Bootstrap import confirmation");
            }
            assertNoSecretMarkers(log, prepared.bootstrapEvidence(), prepared.administratorEvidence(),
                    prepared.userEvidence(), prepared.databasePassword().toString());
            var transport = new JGroupsTransportConfiguration("127.0.0.1", prepared.managerPort(),
                    List.of("127.0.0.1[" + prepared.centralPort() + "]"),
                    List.of("127.0.0.1/" + prepared.centralPort(), "127.0.0.1/" + prepared.managerPort()),
                    prepared.transportStore().toString(), "JCEKS",
                    Files.readString(prepared.transportPassword()).strip(), "themis-test");
            var codec = new CentralManagementMessageCodec(fixtures.json(), fixtures.repositoryCodec(),
                    fixtures.passportCodec());
            JGroupsCentralManagementClient client = new JGroupsCentralManagementClient(
                    "bootstrap-manager-" + prepared.centralId(), prepared.centralId(), prepared.clusterName(),
                    transport, codec,
                    Duration.ofSeconds(20));
            try {
                client.start();
                SignedPassport administrator = client.issue(prepared.administratorEvidence(), "role.themis-administrator",
                        Duration.ofMinutes(30));
                SignedPassport operator = client.issue(prepared.userEvidence(), "role.themis-operator", Duration.ofMinutes(30));
                RepositoryRevision revision = client.currentSnapshot(administrator).revision();
                if (!"OPERATIONAL".equals(client.readiness(operator).status().name())) {
                    throw new IllegalStateException("Bootstrap initial Roles do not grant current status readiness");
                }
                return new FreshBootstrapProcess(central, client, administrator, operator,
                        prepared.bootstrapEvidence(), prepared.administratorEvidence(), prepared.userEvidence(),
                        prepared.bootstrapIdentityId(), prepared.userIdentityId(), revision);
            } catch (Exception failure) {
                client.close();
                throw failure;
            }
        } catch (Exception failure) {
            CentralProcessHaSupport.stop(central);
            throw failure;
        }
    }

    static Path alternateBootstrapConfiguration(PreparedBootstrap prepared, Path directory, String centralId,
                                                int centralPort, int managerPort, String bootstrapIdentityId)
            throws IOException {
        Path nodeDirectory = Files.createDirectories(directory.resolve(centralId));
        Path journalDirectory = Files.createDirectories(nodeDirectory.resolve("journal"));
        Files.setPosixFilePermissions(journalDirectory, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE));
        java.util.Properties properties = new java.util.Properties();
        try (var input = Files.newInputStream(prepared.configuration())) {
            properties.load(input);
        }
        properties.setProperty("central.nodeId", centralId);
        properties.setProperty("central.clusterName", prepared.clusterName());
        properties.setProperty("transport.bindPort", Integer.toString(centralPort));
        properties.setProperty("transport.initialHosts", "127.0.0.1[" + centralPort + "]");
        properties.setProperty("transport.allowedMemberHosts", "127.0.0.1/" + centralPort
                + ",127.0.0.1/" + managerPort);
        properties.setProperty("journal.file", journalDirectory.resolve("occurrences.jsonl").toString());
        properties.setProperty("bootstrap.identityIds", bootstrapIdentityId);
        Path config = nodeDirectory.resolve("central.properties");
        try (var output = Files.newOutputStream(config)) {
            properties.store(output, null);
        }
        return config;
    }


    static PostgreSQLContainer recoveryDatabase(Network network) {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("themis-recovered")
                .withDatabaseName(CentralProcessHaSupport.DB_NAME)
                .withUsername(CentralProcessHaSupport.DB_USER)
                .withPassword(CentralProcessHaSupport.DB_PASSWORD)
                .withExposedPorts(5432)
                .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    static boolean fileContains(Path file, String marker) {
        try {
            return Files.exists(file) && Files.readString(file).contains(marker);
        } catch (IOException unavailable) {
            return false;
        }
    }

    static long countLogLines(Path file, String marker) throws IOException {
        if (!Files.exists(file)) {
            return 0;
        }
        return Files.readAllLines(file).stream().filter(line -> line.contains(marker)).count();
    }

    static void assertNoSecretMarkers(Path log, String... markers) throws IOException {
        String output = Files.readString(log);
        for (String marker : markers) {
            assertFalse(output.contains(marker), "non-clinical process log disclosed a protected marker");
        }
    }

    static int reservePort(Set<Integer> reserved) throws IOException {
        while (true) {
            int candidate = NEXT_JGROUPS_TEST_PORT.getAndIncrement();
            if (candidate > 19_999) {
                throw new IOException("bounded JGroups test port range is exhausted");
            }
            if (!reserved.add(candidate)) {
                continue;
            }
            try (var socket = new java.net.ServerSocket(candidate)) {
                return candidate;
            } catch (IOException alreadyBound) {
                reserved.remove(candidate);
            }
        }
    }

    static void await(Condition condition, Duration timeout, String description) throws Exception {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (condition.isMet()) {
                return;
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("bounded wait expired while awaiting " + description);
    }

    static void awaitStartupFailure(Process process, Path log, Duration timeout, String description) throws Exception {
        if (!process.waitFor(timeout.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS)) {
            process.destroyForcibly();
            process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            throw new IllegalStateException("TIMEOUT waiting for " + description + ": "
                    + (Files.exists(log) ? Files.readString(log) : "no startup output"));
        }
        if (process.exitValue() == 0) {
            throw new IllegalStateException("expected startup failure for " + description + ": "
                    + (Files.exists(log) ? Files.readString(log) : "no startup output"));
        }
        if (Files.exists(log) && Files.readString(log).contains("THEMIS_CENTRAL_STATUS=OPERATIONAL")) {
            throw new IllegalStateException("withheld Bootstrap attempt advertised OPERATIONAL status");
        }
    }

    /** A readiness observation evaluated under the enclosing bounded wait. */
    @FunctionalInterface
    interface Condition {
        /** Report whether the required state has been observed on this poll. */
        boolean isMet() throws Exception;
    }

    /** Keep the live process and management client together for supervised shutdown. */
    record FreshBootstrapProcess(Process process, JGroupsCentralManagementClient client,
                                 SignedPassport administrator, SignedPassport operator,
                                 String bootstrapEvidence, String administratorEvidence, String userEvidence,
                                 String bootstrapIdentityId, String userIdentityId,
                                 RepositoryRevision initialRevision) {
    }

    /** Carry the isolated initial repository, identities and endpoints into the recovery JVM. */
    record PreparedBootstrap(Path directory, String centralId, String clusterName, int centralPort, int managerPort,
                             Path configuration, Path transportStore, Path transportPassword, Path databasePassword,
                             String bootstrapEvidence, String administratorEvidence, String userEvidence,
                             String bootstrapIdentityId, String userIdentityId) {
    }
}