/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import static net.fhirfactory.harmonia.themis.central.distribution.CentralProcessHaSupport.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertion;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertionSigner;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.SignedDeploymentIdentityAssertion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;

/** Proves independently launched Central behavior against real PostgreSQL HA and Keycloak fixtures. */
class CentralProcessPlanLiveIT {
    @Test
    @DisplayName("THEMIS-CENT-0001/.0002/.0003/.0004.01/.0004.02/.0005, THEMIS-REPO-0001, "
            + "THEMIS-BOOT-0002/.0004, THEMIS-JOURNAL-0002.02, THEMIS-RECOV-0002/.0003 and THEMIS-DIAG-0001")
    void twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority(@TempDir Path directory) throws Exception {
        KeycloakProviderFixture keycloak = KeycloakProviderFixture.start();
        Path controlSignalFile = directory.resolve("central-control-signals.log");
        Files.deleteIfExists(controlSignalFile);
        Network network = Network.newNetwork();
        GenericContainer<?> primary = null;
        GenericContainer<?> standby = null;
        GenericContainer<?> recoveredDatabase = null;
        Process centralA = null;
        Process centralB = null;
        Process centralCrash = null;
        Process centralWithheld = null;
        Process centralBootstrap = null;
        JGroupsCentralManagementClient clientA = null;
        JGroupsCentralManagementClient clientB = null;
        JGroupsCentralManagementClient crashClient = null;
        JGroupsCentralManagementClient withheldClient = null;
        JGroupsCentralManagementClient bootstrapClient = null;
        try {
            primary = primaryContainer(network);
            primary.start();
            configureReplication(primary);
            DataSource primaryDataSource = dataSource(primary);
            standby = standbyContainer(network);
            standby.start();
            awaitSynchronousStandby(primaryDataSource);

            Path signingStore = createSigningKeyStore(directory.resolve("central-process-signing.p12"));
            KeyPair deploymentIdentityKeys = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            Path deploymentIdentityTrustFile = writeProtected(directory.resolve("deployment-identity.pub"),
                    Base64.getEncoder().encodeToString(deploymentIdentityKeys.getPublic().getEncoded()));
            ProcessFixtures fixtures = seedAuthority(primaryDataSource, directory, deploymentIdentityKeys.getPrivate());
            Set<Integer> reservedPorts = new java.util.HashSet<>(keycloak.mappedHostPorts());
            reservedPorts.add(primary.getMappedPort(5432));
            reservedPorts.add(standby.getMappedPort(5432));
            int centralPortA = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int centralPortB = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int managerPortA = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int managerPortB = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int crashCentralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int crashManagerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            List<Integer> centralMemberPorts = List.of(centralPortA, centralPortB, crashCentralPort);
            List<Integer> managementMemberPorts = List.of(managerPortA, managerPortB, crashManagerPort);
            Path transportStore = ThemisCentralSatelliteSupport.createJGroupsKeyStore(
                    directory.resolve("central-process-transport.jceks"));
            Path bootstrapPolicy = writeBootstrapPolicy(directory.resolve("bootstrap-policy.json"),
                    fixtures.repositoryCodec());
            Path sharedSecret = writeProtected(directory.resolve("jgroups.password"), JGROUPS_PASSWORD);
            Path databaseSecret = writeProtected(directory.resolve("database.password"), DB_PASSWORD);
            Path signingSecret = writeProtected(directory.resolve("signing.password"), SIGNING_PASSWORD);
            Path journalSecret = writeProtected(directory.resolve("journal.key"),
                    Base64.getEncoder().encodeToString(randomBytes(32)));
            String primaryUrl = primaryDataSourceUrl(primary, DB_NAME);
            Path configA = writeConfiguration(directory, "themis-process-cluster", "central-a", centralPortA,
                    centralMemberPorts, managementMemberPorts, primaryUrl, databaseSecret, sharedSecret,
                    transportStore, signingStore, signingSecret, journalSecret, deploymentIdentityTrustFile,
                    bootstrapPolicy);
            Path configB = writeConfiguration(directory, "themis-process-cluster", "central-b", centralPortB,
                    centralMemberPorts, managementMemberPorts, primaryUrl, databaseSecret, sharedSecret,
                    transportStore, signingStore, signingSecret, journalSecret, deploymentIdentityTrustFile,
                    bootstrapPolicy);
            centralA = startCentral(configA, directory.resolve("central-a.log"));
            centralB = startCentral(configB, directory.resolve("central-b.log"));
            awaitStatus(centralA, directory.resolve("central-a.log"), "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            awaitStatus(centralB, directory.resolve("central-b.log"), "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            CentralBootstrapProcessSupport.assertNoSecretMarkers(directory.resolve("central-a.log"), DB_PASSWORD,
                    REPLICATION_PASSWORD, JGROUPS_PASSWORD, SIGNING_PASSWORD, ADMIN_IDENTITY, OPERATOR_IDENTITY);
            CentralBootstrapProcessSupport.assertNoSecretMarkers(directory.resolve("central-b.log"), DB_PASSWORD,
                    REPLICATION_PASSWORD, JGROUPS_PASSWORD, SIGNING_PASSWORD, ADMIN_IDENTITY, OPERATOR_IDENTITY);

            CentralManagementMessageCodec managementCodec = new CentralManagementMessageCodec(
                    fixtures.json(), fixtures.repositoryCodec(), fixtures.passportCodec());
            clientA = managementClient("process-manager-a", "central-a", managerPortA, managementMemberPorts,
                    centralMemberPorts, transportStore, sharedSecret, managementCodec);
            clientB = managementClient("process-manager-b", "central-b", managerPortB, managementMemberPorts,
                    centralMemberPorts, transportStore, sharedSecret, managementCodec);
            clientA.start();
            clientB.start();
            assertEquals("OPERATIONAL", clientA.readiness(fixtures.operatorPassport()).status().name());

            PolicyRepositoryContent candidate = ThemisCentralSatelliteSupport.withChangeGrant(fixtures.initialContent());
            assertEquals(1, competingLoads(clientA, clientB, candidate, fixtures.administratorPassport()));
            assertEquals(2, clientB.currentSnapshot(fixtures.administratorPassport()).revision().number());
            assertSynchronousStandby(primaryDataSource);

            PolicyRepositoryContent crashCandidate = withPolicyName(candidate, "post-commit-crash-candidate");
            UUID crashOperationId = UUID.randomUUID();
            Path crashConfig = writeConfiguration(directory, "themis-process-cluster", "central-crash",
                    crashCentralPort, centralMemberPorts, managementMemberPorts, primaryUrl, databaseSecret,
                    sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            Path crashLog = directory.resolve("central-crash.log");
            centralCrash = startCentral(crashConfig, crashLog, true, crashOperationId.toString());
            awaitStatus(centralCrash, crashLog, "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            crashClient = managementClient("process-manager-crash", "central-crash", crashManagerPort,
                    managementMemberPorts, centralMemberPorts, transportStore, sharedSecret, managementCodec);
            crashClient.start();
            JGroupsCentralManagementClient activeCrashClient = crashClient;
            FutureTask<RepositoryRevision> crashRequest = new FutureTask<>(() ->
                    activeCrashClient.load(crashCandidate, crashOperationId, 2, fixtures.administratorPassport()));
            new Thread(crashRequest, "central-force-crash-request").start();
            awaitStatus(centralCrash, crashLog,
                    "THEMIS_TEST_POST_COMMIT_AUDIT_BARRIER operationId=" + crashOperationId, 30);
            assertEquals(crashOperationId, new JdbcPolicyRepositoryStore(primaryDataSource)
                    .current().orElseThrow().operationId());
            centralCrash.destroyForcibly();
            assertTrue(centralCrash.waitFor(5, TimeUnit.SECONDS));
            centralCrash = null;
            ExecutionException crashResponse = assertThrows(ExecutionException.class,
                    () -> crashRequest.get(25, TimeUnit.SECONDS));
            assertTrue(crashResponse.getCause().getMessage().contains("outcome is unresolved"));
            assertEquals(3, clientB.load(crashCandidate, crashOperationId, 2,
                    fixtures.administratorPassport()).number());
            assertEquals(1, countOperation(primaryDataSource, crashOperationId));

            PolicyRepositoryContent gracefulCandidate = withPolicyName(candidate, "graceful-in-flight-candidate");
            UUID gracefulOperationId = UUID.randomUUID();
            CentralProcessCrashSupport.stopAfterCommittedLoad(centralB, directory.resolve("central-b.log"), clientB,
                    gracefulCandidate, gracefulOperationId, 3, fixtures.administratorPassport());
            centralB = null;
            clientB.close();
            clientB = null;
            assertEquals(4, clientA.load(gracefulCandidate, gracefulOperationId, 3,
                    fixtures.administratorPassport()).number());
            assertEquals(4, clientA.currentSnapshot(fixtures.administratorPassport()).revision().number());
            crashClient.close();
            crashClient = null;

            int withheldCentralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int withheldManagerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            Path withheldConfig = writeConfiguration(directory, "themis-withheld-cluster", "central-withheld",
                    withheldCentralPort, List.of(withheldCentralPort), List.of(withheldManagerPort), primaryUrl,
                    databaseSecret, sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            centralWithheld = startCentral(withheldConfig, directory.resolve("central-withheld.log"), false);
            awaitStatus(centralWithheld, directory.resolve("central-withheld.log"),
                    "THEMIS_CENTRAL_STATUS=INDETERMINATE", 90);
            var withheldTransport = new JGroupsTransportConfiguration("127.0.0.1", withheldManagerPort,
                    List.of("127.0.0.1[" + withheldCentralPort + "]"),
                    List.of("127.0.0.1/" + withheldCentralPort, "127.0.0.1/" + withheldManagerPort),
                    transportStore.toString(), "JCEKS", Files.readString(sharedSecret).strip(), "themis-test");
            withheldClient = new JGroupsCentralManagementClient("withheld-status-reader", "central-withheld",
                    "themis-withheld-cluster", withheldTransport, managementCodec, Duration.ofSeconds(20));
            withheldClient.start();
            var withheldStatus = withheldClient.readiness(deploymentAssertion(fixtures, "central-withheld",
                    "oidc:" + "a".repeat(64)));
            assertEquals("INDETERMINATE", withheldStatus.status().name());
            assertTrue(withheldStatus.localHold());
            assertFalse(Boolean.TRUE.equals(withheldStatus.readinessFacts().get("processingPermissionConfirmed")));
            JGroupsCentralManagementClient activeWithheldClient = withheldClient;
            CentralManagementFailureException withheldDenied = assertThrows(CentralManagementFailureException.class,
                    () -> activeWithheldClient.currentSnapshot(fixtures.administratorPassport()));
            assertEquals("OPERATION_NOT_PERMITTED", withheldDenied.safeReasonCode());

            primary.stop();
            SignedDeploymentIdentityAssertion primaryLossAssertion = deploymentAssertion(fixtures, "central-a",
                    "oidc:" + "a".repeat(64));
            var primaryLost = clientA.readiness(primaryLossAssertion);
            assertEquals("INDETERMINATE", primaryLost.status().name());
            assertTrue(primaryLost.localHold());
            JGroupsCentralManagementClient activeClientBeforePromotion = clientA;
            CentralManagementFailureException primaryLostDenied = assertThrows(CentralManagementFailureException.class,
                    () -> activeClientBeforePromotion.currentSnapshot(fixtures.administratorPassport()));
            assertEquals("OPERATION_NOT_PERMITTED", primaryLostDenied.safeReasonCode());
            withheldClient.close();
            withheldClient = null;
            stop(centralWithheld);
            centralWithheld = null;
            clientA.close();
            clientA = null;
            stop(centralA);
            centralA = null;

            promoteStandby(standby);
            DataSource promotedDataSource = dataSource(standby);
            awaitWritable(promotedDataSource);
            assertEquals(4, new JdbcPolicyRepositoryStore(promotedDataSource).current().orElseThrow()
                    .revision().number());
            executeSql(promotedDataSource, "CREATE DATABASE themis_bootstrap");
            String promotedUrl = primaryDataSourceUrl(standby, DB_NAME);
            Path promotedConfigA = writeConfiguration(directory, "themis-process-cluster", "central-a",
                    centralPortA, centralMemberPorts, managementMemberPorts, promotedUrl, databaseSecret,
                    sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            Path promotedConfigB = writeConfiguration(directory, "themis-process-cluster", "central-b",
                    centralPortB, centralMemberPorts, managementMemberPorts, promotedUrl, databaseSecret,
                    sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            centralA = startCentral(promotedConfigA, directory.resolve("central-a-promoted.log"));
            centralB = startCentral(promotedConfigB, directory.resolve("central-b-promoted.log"));
            awaitStatus(centralA, directory.resolve("central-a-promoted.log"),
                    "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            awaitStatus(centralB, directory.resolve("central-b-promoted.log"),
                    "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            clientA = managementClient("promoted-manager-a", "central-a", managerPortA, managementMemberPorts,
                    centralMemberPorts, transportStore, sharedSecret, managementCodec);
            clientB = managementClient("promoted-manager-b", "central-b", managerPortB, managementMemberPorts,
                    centralMemberPorts, transportStore, sharedSecret, managementCodec);
            clientA.start();
            clientB.start();
            assertEquals(4, clientA.currentSnapshot(fixtures.administratorPassport()).revision().number());
            assertEquals(4, clientB.currentSnapshot(fixtures.administratorPassport()).revision().number());

            int bootstrapCentralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int bootstrapManagerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            CentralBootstrapProcessSupport.FreshBootstrapProcess bootstrap =
                    CentralBootstrapProcessSupport.startFreshBootstrap(directory, "central-fresh",
                            "themis-fresh-bootstrap-cluster", bootstrapCentralPort, bootstrapManagerPort,
                            primaryDataSourceUrl(standby, "themis_bootstrap"), databaseSecret, transportStore,
                            sharedSecret, signingStore, signingSecret, deploymentIdentityTrustFile, journalSecret,
                            bootstrapPolicy, keycloak, fixtures);
            centralBootstrap = bootstrap.process();
            bootstrapClient = bootstrap.client();
            assertEquals(1, bootstrap.initialRevision().number());
            assertEquals(2, bootstrapClient.load(ThemisCentralSatelliteSupport.withChangeGrant(
                    fixtures.initialContent()), UUID.randomUUID(), 1, bootstrap.administrator()).number());

            long haltSignalsBefore = CentralBootstrapProcessSupport.countLogLines(controlSignalFile,
                    "SYSTEM_HALT THEMIS_AUTHORITATIVE_STORE_UNAVAILABLE");
            long recoveryStarted = System.nanoTime();
            primary.stop();
            standby.stop();
            var unavailablePrimaryReport = clientA.readiness(deploymentAssertion(fixtures, "central-a",
                    "oidc:" + "a".repeat(64)));
            assertEquals("INDETERMINATE", unavailablePrimaryReport.status().name());
            assertTrue(unavailablePrimaryReport.localHold());
            assertFalse(Boolean.TRUE.equals(
                    unavailablePrimaryReport.readinessFacts().get("authoritativeRepositoryAvailable")));
            JGroupsCentralManagementClient activeClientDuringOutage = clientA;
            CentralManagementFailureException bothStoresDown = assertThrows(CentralManagementFailureException.class,
                    () -> activeClientDuringOutage.currentSnapshot(fixtures.administratorPassport()));
            assertEquals("OPERATION_NOT_PERMITTED", bothStoresDown.safeReasonCode());
            CentralBootstrapProcessSupport.await(() -> CentralBootstrapProcessSupport.countLogLines(
                            controlSignalFile, "SYSTEM_HALT THEMIS_AUTHORITATIVE_STORE_UNAVAILABLE") > haltSignalsBefore,
                    Duration.ofSeconds(30), "SYSTEM_HALT handoff after both HA members are unavailable");

            clientA.close();
            clientA = null;
            if (clientB != null) {
                clientB.close();
                clientB = null;
            }
            bootstrapClient.close();
            bootstrapClient = null;
            stop(centralBootstrap);
            centralBootstrap = null;
            stop(centralWithheld);
            centralWithheld = null;
            stop(centralB);
            centralB = null;
            stop(centralA);
            centralA = null;

            recoveredDatabase = CentralBootstrapProcessSupport.recoveryDatabase(network);
            recoveredDatabase.start();
            DataSource recoveredDataSource = dataSource(recoveredDatabase);
            awaitWritable(recoveredDataSource);
            ProcessFixtures recoveredFixtures = seedAuthority(recoveredDataSource, directory,
                    fixtures.deploymentIdentityPrivateKey());
            JdbcPolicyRepositoryStore recoveredStore = new JdbcPolicyRepositoryStore(recoveredDataSource);
            String recoveryActor = recoveredFixtures.administratorPassport().passport().identityId();
            recoveredStore.commit(fixtures.repositoryCodec().encode(candidate),
                    fixtures.repositoryCodec().sha256(candidate), UUID.randomUUID(), recoveryActor, 1);
            recoveredStore.commit(fixtures.repositoryCodec().encode(crashCandidate),
                    fixtures.repositoryCodec().sha256(crashCandidate), crashOperationId, recoveryActor, 2);
            recoveredStore.commit(fixtures.repositoryCodec().encode(gracefulCandidate),
                    fixtures.repositoryCodec().sha256(gracefulCandidate), gracefulOperationId, recoveryActor, 3);
            assertEquals(4, recoveredStore.current().orElseThrow().revision().number());
            assertEquals(1, countOperation(recoveredDataSource, crashOperationId));
            assertEquals(1, countOperation(recoveredDataSource, gracefulOperationId));

            String recoveredUrl = primaryDataSourceUrl(recoveredDatabase, DB_NAME);
            List<Integer> recoveredCentralPorts = List.of(centralPortA, centralPortB);
            List<Integer> recoveredManagerPorts = List.of(managerPortA, managerPortB);
            Path recoveredConfigA = writeConfiguration(directory, "themis-process-cluster", "central-a",
                    centralPortA, recoveredCentralPorts, recoveredManagerPorts, recoveredUrl, databaseSecret,
                    sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            Path recoveredConfigB = writeConfiguration(directory, "themis-process-cluster", "central-b",
                    centralPortB, recoveredCentralPorts, recoveredManagerPorts, recoveredUrl, databaseSecret,
                    sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            centralA = startCentral(recoveredConfigA, directory.resolve("central-a-fixture-recovered.log"));
            centralB = startCentral(recoveredConfigB, directory.resolve("central-b-fixture-recovered.log"));
            awaitStatus(centralA, directory.resolve("central-a-fixture-recovered.log"),
                    "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            awaitStatus(centralB, directory.resolve("central-b-fixture-recovered.log"),
                    "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            clientA = managementClient("recovered-manager-a", "central-a", managerPortA, managementMemberPorts,
                    recoveredCentralPorts, transportStore, sharedSecret, managementCodec);
            clientB = managementClient("recovered-manager-b", "central-b", managerPortB, managementMemberPorts,
                    recoveredCentralPorts, transportStore, sharedSecret, managementCodec);
            clientA.start();
            clientB.start();
            RepositoryRevision recoveredHead = clientA.currentSnapshot(recoveredFixtures.administratorPassport())
                    .revision();
            assertEquals(4, recoveredHead.number());
            assertEquals(fixtures.repositoryCodec().sha256(gracefulCandidate), recoveredHead.contentSha256());
            assertEquals(recoveredHead,
                    clientB.currentSnapshot(recoveredFixtures.administratorPassport()).revision());
            assertEquals("OPERATIONAL", clientA.readiness(recoveredFixtures.operatorPassport()).status().name());
            CentralProcessHaSupport.executeSql(recoveredDataSource, "CREATE DATABASE themis_bootstrap");
            CentralBootstrapProcessSupport.FreshBootstrapProcess restoredBootstrap =
                    CentralBootstrapProcessSupport.startFreshBootstrap(directory, "central-fresh-restored",
                            "themis-fresh-restored-cluster", bootstrapCentralPort, bootstrapManagerPort,
                            primaryDataSourceUrl(recoveredDatabase, "themis_bootstrap"), databaseSecret,
                            transportStore, sharedSecret, signingStore, signingSecret, deploymentIdentityTrustFile,
                            journalSecret, bootstrapPolicy, keycloak, fixtures);
            centralBootstrap = restoredBootstrap.process();
            bootstrapClient = restoredBootstrap.client();
            assertEquals(1, restoredBootstrap.initialRevision().number());
            assertEquals(1, bootstrapClient.currentSnapshot(restoredBootstrap.administrator()).revision().number());
            assertEquals("OPERATIONAL", bootstrapClient.readiness(restoredBootstrap.operator()).status().name());
            assertEquals(2, bootstrapClient.load(ThemisCentralSatelliteSupport.withChangeGrant(
                    fixtures.initialContent()), UUID.randomUUID(), 1, restoredBootstrap.administrator()).number());
            System.out.println("THEMIS_RECOVERY_FIXTURE revision=4 operationIds=" + crashOperationId + ","
                    + gracefulOperationId + " durationMs="
                    + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - recoveryStarted));
        } finally {
            for (JGroupsCentralManagementClient client : java.util.Arrays.asList(bootstrapClient, withheldClient,
                    clientA, clientB, crashClient)) {
                if (client != null) {
                    client.close();
                }
            }
            stop(centralCrash);
            stop(centralBootstrap);
            stop(centralWithheld);
            stop(centralB);
            stop(centralA);
            for (GenericContainer<?> container : java.util.Arrays.asList(recoveredDatabase, standby, primary)) {
                if (container != null && container.isRunning()) {
                    container.stop();
                }
            }
            network.close();
            keycloak.close();
        }
    }

    private static SignedDeploymentIdentityAssertion deploymentAssertion(ProcessFixtures fixtures, String centralId,
                                                                         String identityId) throws Exception {
        return new DeploymentIdentityAssertionSigner(fixtures.deploymentIdentityPrivateKey(),
                DEPLOYMENT_IDENTITY_KEY_ID, fixtures.json(), new Ed25519SignatureService())
                .sign(new DeploymentIdentityAssertion(centralId, identityId, Instant.now(), UUID.randomUUID()));
    }
}