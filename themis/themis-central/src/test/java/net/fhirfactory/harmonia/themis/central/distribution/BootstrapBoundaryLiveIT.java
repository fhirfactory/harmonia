/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Base64;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.containers.Network;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Live empty-store checks for invalid and valid-but-unpermitted Bootstrap identity evidence. */
class BootstrapBoundaryLiveIT {
    @Test
    @DisplayName("THEMIS-BOOT-0001.02/.03 and THEMIS-CENT-0001.34 Bootstrap identity and Role evidence gates")
    void bootstrapRejectsInvalidAndUnlistedOidcIdentities(@TempDir Path directory) throws Exception {
        KeycloakProviderFixture keycloak = KeycloakProviderFixture.start();
        Network network = Network.newNetwork();
        PostgreSQLContainer database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withDatabaseName("themis").withUsername(CentralProcessHaSupport.DB_USER)
                .withPassword(CentralProcessHaSupport.DB_PASSWORD).withExposedPorts(5432)
                .waitingFor(org.testcontainers.containers.wait.strategy.Wait.forLogMessage(
                        ".*database system is ready to accept connections.*\\n", 1)
                        .withStartupTimeout(java.time.Duration.ofMinutes(2)));
        Process unverifiableProcess = null;
        Process unlistedProcess = null;
        try {
            database.start();
            DataSource dataSource = new DriverManagerDataSource(
                    "jdbc:postgresql://" + database.getHost() + ":" + database.getMappedPort(5432)
                            + "/themis?connectTimeout=5&socketTimeout=10&sslmode=disable",
                    CentralProcessHaSupport.DB_USER, CentralProcessHaSupport.DB_PASSWORD);
            CanonicalJsonCodec json = new CanonicalJsonCodec();
            PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
            PolicyValidator validator = new PolicyValidator();
            Path initialRepository = directory.resolve("initial-repository.json");
            Files.write(initialRepository, repositoryCodec.encode(new AuthorisationDictionaryGenerator(
                    json, repositoryCodec, validator).loadDefaultPolicyRepository()));
            protect(initialRepository);
            Path bootstrapPolicy = CentralProcessHaSupport.writeBootstrapPolicy(
                    directory.resolve("bootstrap-policy.json"), repositoryCodec);
            Path transportStore = ThemisCentralSatelliteSupport.createJGroupsKeyStore(
                    directory.resolve("transport.jceks"));
            Path signingStore = CentralProcessHaSupport.createSigningKeyStore(directory.resolve("central.p12"));
            Path databasePassword = CentralProcessHaSupport.writeProtected(directory.resolve("database.password"),
                    CentralProcessHaSupport.DB_PASSWORD);
            Path transportPassword = CentralProcessHaSupport.writeProtected(directory.resolve("transport.password"),
                    CentralProcessHaSupport.JGROUPS_PASSWORD);
            Path signingPassword = CentralProcessHaSupport.writeProtected(directory.resolve("signing.password"),
                    CentralProcessHaSupport.SIGNING_PASSWORD);
            Path journalKey = CentralProcessHaSupport.writeProtected(directory.resolve("journal.key"),
                    Base64.getEncoder().encodeToString(CentralProcessHaSupport.randomBytes(32)));
            var deploymentKeys = java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            Path deploymentPublicKey = CentralProcessHaSupport.writeProtected(directory.resolve("deployment.pub"),
                    Base64.getEncoder().encodeToString(deploymentKeys.getPublic().getEncoded()));
            String permittedBootstrapEvidence = keycloak.authenticate("themis-live-bootstrap",
                    "themis-live-bootstrap-password");
            String permittedAdministratorEvidence = keycloak.authenticate("themis-live-admin",
                    "themis-live-admin-password");
            String permittedUserEvidence = keycloak.authenticate("themis-live-user", "themis-live-password");
            var bootstrapIdentity = keycloak.verifier.verify(permittedBootstrapEvidence);
            var administratorIdentity = keycloak.verifier.verify(permittedAdministratorEvidence);
            var userIdentity = keycloak.verifier.verify(permittedUserEvidence);
            Path administratorEvidenceFile = CentralProcessHaSupport.writeProtected(
                    directory.resolve("administrator.jwt"), permittedAdministratorEvidence);
            Path userEvidenceFile = CentralProcessHaSupport.writeProtected(directory.resolve("user.jwt"),
                    permittedUserEvidence);
            List<String> assignments = List.of("role.themis-administrator=" + administratorEvidenceFile,
                    "role.themis-operator=" + userEvidenceFile,
                    "role.themis-satellite-agent=" + userEvidenceFile,
                    "role.patient-reader=" + userEvidenceFile);
            Set<Integer> reservedPorts = new java.util.HashSet<>(keycloak.mappedHostPorts());
            reservedPorts.add(database.getMappedPort(5432));
            int centralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int managerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            String jdbcUrl = "jdbc:postgresql://" + database.getHost() + ":" + database.getMappedPort(5432)
                    + "/themis?connectTimeout=5&socketTimeout=10&sslmode=disable";

            Path invalidEvidenceFile = CentralProcessHaSupport.writeProtected(
                    directory.resolve("unverifiable-bootstrap.jwt"), "not.a.compact-jwt");
            Path invalidConfig = CentralBootstrapProcessSupport.writeConfiguration(directory, "central-invalid-bootstrap",
                    "bootstrap-invalid-cluster", centralPort, managerPort, jdbcUrl, databasePassword,
                    transportStore, transportPassword, signingStore, signingPassword, deploymentPublicKey,
                    journalKey, bootstrapPolicy, initialRepository, invalidEvidenceFile,
                    bootstrapIdentity.identityId(), assignments, userIdentity.identityId(), keycloak.issuer,
                    keycloak.jwksUri.toString());
            Path invalidLog = directory.resolve("central-invalid-bootstrap.log");
            unverifiableProcess = CentralProcessHaSupport.startCentral(invalidConfig, invalidLog);
            awaitFailed(unverifiableProcess, invalidLog);
            assertTrue(Files.readString(invalidLog).contains("THEMIS_CENTRAL_STATUS=FAILED"));
            assertFalse(new JdbcPolicyRepositoryStore(dataSource).current().isPresent());

            Path wrongEvidenceFile = CentralProcessHaSupport.writeProtected(
                    directory.resolve("unlisted-bootstrap.jwt"), permittedUserEvidence);
            Path wrongConfig = CentralBootstrapProcessSupport.writeConfiguration(directory, "central-unlisted-bootstrap",
                    "bootstrap-unlisted-cluster", centralPort, managerPort, jdbcUrl, databasePassword,
                    transportStore, transportPassword, signingStore, signingPassword, deploymentPublicKey,
                    journalKey, bootstrapPolicy, initialRepository, wrongEvidenceFile,
                    bootstrapIdentity.identityId(), assignments, userIdentity.identityId(), keycloak.issuer,
                    keycloak.jwksUri.toString());
            Path wrongLog = directory.resolve("central-unlisted-bootstrap.log");
            unlistedProcess = CentralProcessHaSupport.startCentral(wrongConfig, wrongLog);
            awaitFailed(unlistedProcess, wrongLog);
            assertTrue(Files.readString(wrongLog).contains("THEMIS_CENTRAL_STATUS=FAILED"));
            assertFalse(new JdbcPolicyRepositoryStore(dataSource).current().isPresent());

            Path noRolesEvidenceFile = CentralProcessHaSupport.writeProtected(
                    directory.resolve("no-initial-role-bootstrap.jwt"), permittedBootstrapEvidence);
            Path noRolesConfig = CentralBootstrapProcessSupport.writeConfiguration(directory,
                    "central-no-initial-role", "bootstrap-no-initial-role-cluster", centralPort, managerPort,
                    "jdbc:postgresql://" + database.getHost() + ":" + database.getMappedPort(5432)
                            + "/themis?connectTimeout=5&socketTimeout=10&sslmode=disable",
                    databasePassword, transportStore, transportPassword, signingStore, signingPassword,
                    deploymentPublicKey, journalKey, bootstrapPolicy, initialRepository,
                    noRolesEvidenceFile, bootstrapIdentity.identityId(), List.of(), userIdentity.identityId(),
                    keycloak.issuer, keycloak.jwksUri.toString());
            Path noRolesLog = directory.resolve("central-no-initial-role.log");
            Process noRoles = CentralProcessHaSupport.startCentral(noRolesConfig, noRolesLog);
            try {
                awaitFailed(noRoles, noRolesLog);
            } finally {
                stop(noRoles);
            }
            assertTrue(Files.readString(noRolesLog).contains("THEMIS_CENTRAL_STATUS=FAILED"));
            assertFalse(new JdbcPolicyRepositoryStore(dataSource).current().isPresent());
            assertTrue(administratorIdentity.identityId().startsWith("oidc:"));
        } finally {
            stop(unlistedProcess);
            stop(unverifiableProcess);
            database.stop();
            network.close();
            keycloak.close();
        }
    }

    private static void awaitFailed(Process process, Path log) throws Exception {
        if (!process.waitFor(45, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IllegalStateException("bounded Bootstrap identity rejection did not return control");
        }
        assertEquals(1, process.exitValue(), Files.readString(log));
    }

    private static void stop(Process process) throws InterruptedException {
        if (process != null && process.isAlive()) {
            process.destroyForcibly();
            process.waitFor(5, TimeUnit.SECONDS);
        }
    }

    private static void protect(Path file) throws java.io.IOException {
        Files.setPosixFilePermissions(file, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
    }
}