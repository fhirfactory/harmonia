/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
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
import net.fhirfactory.harmonia.themis.central.operation.PostgresMemberProbe;
import net.fhirfactory.harmonia.themis.central.operation.RepositoryAuthorityProbe;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralRepositoryHealth;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertion;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertionSigner;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.SignedDeploymentIdentityAssertion;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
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
            List<String> memberJdbcUrls = List.of(primaryUrl, primaryDataSourceUrl(standby, DB_NAME));
            Path configA = writeConfiguration(directory, "themis-process-cluster", "central-a", centralPortA,
                    centralMemberPorts, managementMemberPorts, primaryUrl, memberJdbcUrls, databaseSecret, sharedSecret,
                    transportStore, signingStore, signingSecret, journalSecret, deploymentIdentityTrustFile,
                    bootstrapPolicy);
            Path configB = writeConfiguration(directory, "themis-process-cluster", "central-b", centralPortB,
                    centralMemberPorts, managementMemberPorts, primaryUrl, memberJdbcUrls, databaseSecret, sharedSecret,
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
                    crashCentralPort, centralMemberPorts, managementMemberPorts, primaryUrl, memberJdbcUrls,
                    databaseSecret,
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
                    .latestCommitted().orElseThrow().operationId());
            assertEquals(2, clientA.currentSnapshot(fixtures.administratorPassport()).revision().number(),
                    "Central A must keep the previous eligible revision effective");
            assertEquals(2, clientB.currentSnapshot(fixtures.administratorPassport()).revision().number(),
                    "Central B must derive the same effective revision from PostgreSQL");
            PolicyRepositoryContent blockedCandidate = withPolicyName(candidate, "blocked-behind-unconfirmed-revision");
            JGroupsCentralManagementClient activeClientB = clientB;
            CentralManagementFailureException blockedCommit = assertThrows(CentralManagementFailureException.class,
                    () -> activeClientB.load(blockedCandidate, UUID.randomUUID(), 2,
                            fixtures.administratorPassport()));
            assertEquals("REVISION_ELIGIBILITY_PENDING", blockedCommit.safeReasonCode());
            assertEquals(2, new JdbcPolicyRepositoryStore(primaryDataSource).current().orElseThrow()
                    .revision().number());
            centralCrash.destroyForcibly();
            assertTrue(centralCrash.waitFor(5, TimeUnit.SECONDS));
            centralCrash = null;
            ExecutionException crashResponse = assertThrows(ExecutionException.class,
                    () -> crashRequest.get(25, TimeUnit.SECONDS));
            assertTrue(crashResponse.getCause().getMessage().contains("outcome is unresolved"));
            assertEquals(3, clientB.load(crashCandidate, crashOperationId, 2,
                    fixtures.administratorPassport()).number());
            assertEquals(1, countOperation(primaryDataSource, crashOperationId));
            assertEquals(3, countEligibility(primaryDataSource));
            assertTrue(Files.readString(auditAcknowledgementLog(directory.resolve("central-b.log")))
                    .contains("CONFIRMED operationId=" + crashOperationId + " revision=3"));
            assertEquals(3, clientA.currentSnapshot(fixtures.administratorPassport()).revision().number());
            assertEquals(3, clientB.currentSnapshot(fixtures.administratorPassport()).revision().number());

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

            PolicyRepositoryContent pendingCandidate = withPolicyName(candidate,
                    "pending-restart-failover-candidate");
            UUID pendingOperationId = UUID.randomUUID();
            Path pendingAuditWithhold = auditWithholdFile(directory.resolve("central-a.log"));
            Files.writeString(pendingAuditWithhold, pendingOperationId + System.lineSeparator());
            JGroupsCentralManagementClient activeClientA = clientA;
            CentralManagementFailureException pendingAudit = assertThrows(CentralManagementFailureException.class,
                    () -> activeClientA.load(pendingCandidate, pendingOperationId, 4,
                            fixtures.administratorPassport()));
            assertEquals("AUTHORITY_UNAVAILABLE", pendingAudit.safeReasonCode());
            assertEquals(5, new JdbcPolicyRepositoryStore(primaryDataSource).latestCommitted().orElseThrow()
                    .revision().number());
            assertEquals(pendingOperationId, new JdbcPolicyRepositoryStore(primaryDataSource)
                    .latestCommitted().orElseThrow().operationId());
            assertEquals(4, new JdbcPolicyRepositoryStore(primaryDataSource).current().orElseThrow()
                    .revision().number());
            assertEquals(4, countEligibility(primaryDataSource));
            assertEquals(1, countOperation(primaryDataSource, pendingOperationId));
            assertTrue(Files.readString(auditAcknowledgementLog(directory.resolve("central-a.log")))
                    .contains("WITHHELD operationId=" + pendingOperationId + " revision=5"));
            assertSynchronousStandby(primaryDataSource);

            Path pendingRestartLog = directory.resolve("central-b-pending-restart.log");
            centralB = startCentral(configB, pendingRestartLog, true, null, pendingAuditWithhold, null, null);
            awaitStatus(centralB, pendingRestartLog, "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            clientB = managementClient("process-manager-b-pending", "central-b", managerPortB,
                    managementMemberPorts, centralMemberPorts, transportStore, sharedSecret, managementCodec);
            clientB.start();
            assertEquals(4, clientA.currentSnapshot(fixtures.administratorPassport()).revision().number());
            assertEquals(4, clientB.currentSnapshot(fixtures.administratorPassport()).revision().number());
            assertEquals(4, new JdbcCentralAuthoritySnapshotReader(primaryDataSource).current().orElseThrow()
                    .repository().revision().number());
            JGroupsCentralManagementClient pendingClientB = clientB;
            CentralManagementFailureException commitBehindPending = assertThrows(
                    CentralManagementFailureException.class,
                    () -> pendingClientB.load(withPolicyName(candidate, "blocked-behind-pending-revision"),
                            UUID.randomUUID(), 4, fixtures.administratorPassport()));
            assertEquals("REVISION_ELIGIBILITY_PENDING", commitBehindPending.safeReasonCode());
            assertEquals(5, new JdbcPolicyRepositoryStore(primaryDataSource).latestCommitted().orElseThrow()
                    .revision().number());
            assertEquals(4, new JdbcPolicyRepositoryStore(primaryDataSource).current().orElseThrow()
                    .revision().number());

            int withheldCentralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int withheldManagerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            Path withheldConfig = writeConfiguration(directory, "themis-withheld-cluster", "central-withheld",
                    withheldCentralPort, List.of(withheldCentralPort), List.of(withheldManagerPort), primaryUrl,
                    memberJdbcUrls, databaseSecret, sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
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

            long haltSignalsBeforeSingleMemberLoss = CentralBootstrapProcessSupport.countLogLines(controlSignalFile,
                    "SYSTEM_HALT THEMIS_POSTGRES_HA_PAIR_LOST");
            primary.stop();
            RepositoryAuthorityProbe singleMemberProbe = new RepositoryAuthorityProbe(
                    new JdbcPolicyRepositoryStore(primaryDataSource), fixtures.repositoryCodec(),
                    new PolicyValidator(), List.of(new PostgresMemberProbe(dataSource(memberJdbcUrls.get(0))),
                    new PostgresMemberProbe(dataSource(memberJdbcUrls.get(1)))));
            assertEquals(CentralRepositoryHealth.UNAVAILABLE, singleMemberProbe.health());
            assertEquals(List.of(PostgresMemberProbe.Result.UNREACHABLE, PostgresMemberProbe.Result.REACHABLE),
                    singleMemberProbe.lastMemberResults());
            SignedDeploymentIdentityAssertion primaryLossAssertion = deploymentAssertion(fixtures, "central-a",
                    "oidc:" + "a".repeat(64));
            var primaryLost = clientA.readiness(primaryLossAssertion);
            assertEquals("INDETERMINATE", primaryLost.status().name());
            assertTrue(primaryLost.localHold());
            assertFalse(Boolean.TRUE.equals(primaryLost.readinessFacts().get("haPairLossEstablished")));
            assertEquals(haltSignalsBeforeSingleMemberLoss, CentralBootstrapProcessSupport.countLogLines(
                    controlSignalFile, "SYSTEM_HALT THEMIS_POSTGRES_HA_PAIR_LOST"),
                    "one failed PostgreSQL endpoint must not request global halt while the peer is reachable");
            JGroupsCentralManagementClient activeClientBeforePromotion = clientA;
            CentralManagementFailureException primaryLostDenied = assertThrows(CentralManagementFailureException.class,
                    () -> activeClientBeforePromotion.currentSnapshot(fixtures.administratorPassport()));
            assertEquals("OPERATION_NOT_PERMITTED", primaryLostDenied.safeReasonCode());
            withheldClient.close();
            withheldClient = null;
            stop(centralWithheld);
            centralWithheld = null;
            clientB.close();
            clientB = null;
            stop(centralB);
            centralB = null;
            clientA.close();
            clientA = null;
            stop(centralA);
            centralA = null;

            promoteStandby(standby);
            DataSource promotedDataSource = dataSource(standby);
            awaitWritable(promotedDataSource);
            assertEquals(4, new JdbcPolicyRepositoryStore(promotedDataSource).current().orElseThrow()
                    .revision().number());
            assertEquals(5, new JdbcPolicyRepositoryStore(promotedDataSource).latestCommitted().orElseThrow()
                    .revision().number());
            assertEquals(pendingOperationId, new JdbcPolicyRepositoryStore(promotedDataSource)
                    .latestCommitted().orElseThrow().operationId());
            assertEquals(4, countEligibility(promotedDataSource));
            assertEquals(1, countOperation(promotedDataSource, pendingOperationId));
            assertEquals(0, countEligibility(promotedDataSource, pendingOperationId));
            executeSql(promotedDataSource, "CREATE DATABASE themis_bootstrap");
            String promotedUrl = primaryDataSourceUrl(standby, DB_NAME);
            Path promotedConfigA = writeConfiguration(directory, "themis-process-cluster", "central-a",
                    centralPortA, centralMemberPorts, managementMemberPorts, promotedUrl, memberJdbcUrls, databaseSecret,
                    sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            Path promotedConfigB = writeConfiguration(directory, "themis-process-cluster", "central-b",
                    centralPortB, centralMemberPorts, managementMemberPorts, promotedUrl, memberJdbcUrls, databaseSecret,
                    sharedSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentIdentityTrustFile, bootstrapPolicy);
            centralA = startCentral(promotedConfigA, directory.resolve("central-a-promoted.log"), true, null,
                    pendingAuditWithhold, null, null);
            centralB = startCentral(promotedConfigB, directory.resolve("central-b-promoted.log"), true, null,
                    pendingAuditWithhold, null, null);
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
            assertEquals(4, new JdbcCentralAuthoritySnapshotReader(promotedDataSource).current().orElseThrow()
                    .repository().revision().number());
            assertEquals(5, new JdbcPolicyRepositoryStore(promotedDataSource).latestCommitted().orElseThrow()
                    .revision().number());
            assertEquals(4, countEligibility(promotedDataSource));
            assertEquals(0, countEligibility(promotedDataSource, pendingOperationId));
            JGroupsCentralManagementClient promotedClientB = clientB;
            CentralManagementFailureException commitAfterPromotion = assertThrows(
                    CentralManagementFailureException.class,
                    () -> promotedClientB.load(withPolicyName(candidate, "blocked-after-promotion"), UUID.randomUUID(), 4,
                            fixtures.administratorPassport()));
            assertEquals("REVISION_ELIGIBILITY_PENDING", commitAfterPromotion.safeReasonCode());

            Files.writeString(pendingAuditWithhold, "");
            assertEquals(5, clientA.load(pendingCandidate, pendingOperationId, 4,
                    fixtures.administratorPassport()).number());
            assertEquals(5, new JdbcPolicyRepositoryStore(promotedDataSource).current().orElseThrow()
                    .revision().number());
            assertEquals(5, countEligibility(promotedDataSource));
            assertEquals(1, countEligibility(promotedDataSource, pendingOperationId));
            assertEquals(1, countOperation(promotedDataSource, pendingOperationId));
            assertEquals(5, clientA.currentSnapshot(fixtures.administratorPassport()).revision().number());
            assertEquals(5, clientB.currentSnapshot(fixtures.administratorPassport()).revision().number());
            assertEquals(5, new JdbcCentralAuthoritySnapshotReader(promotedDataSource).current().orElseThrow()
                    .repository().revision().number());
            assertEquals(1, Files.readAllLines(auditAcknowledgementLog(
                            directory.resolve("central-a-promoted.log"))).stream()
                    .filter(line -> line.startsWith("CONFIRMED operationId=" + pendingOperationId + " revision=5"))
                    .count());
            assertTrue(Boolean.TRUE.equals(clientA.readiness(fixtures.operatorPassport()).readinessFacts()
                    .get("revisionEligibilityVerified")));
            Path restoredPermissionFile = processingPermissionFile(directory.resolve("central-a-promoted.log"));
            Files.writeString(restoredPermissionFile, "false\n");
            var permissionWithheld = clientA.readiness(deploymentAssertion(fixtures, "central-a",
                    "oidc:" + "a".repeat(64)));
            assertEquals("INDETERMINATE", permissionWithheld.status().name());
            assertFalse(Boolean.TRUE.equals(permissionWithheld.readinessFacts().get("processingPermissionConfirmed")));
            Files.writeString(restoredPermissionFile, "true\n");
            assertEquals("OPERATIONAL", clientA.readiness(fixtures.operatorPassport()).status().name());
            assertEquals(5, clientA.currentSnapshot(fixtures.administratorPassport()).revision().number());

            int bootstrapCentralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int bootstrapManagerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            CentralBootstrapProcessSupport.PreparedBootstrap preparedBootstrap =
                    CentralBootstrapProcessSupport.prepareFreshBootstrap(directory, "central-fresh",
                            "themis-fresh-bootstrap-cluster", bootstrapCentralPort, bootstrapManagerPort,
                            primaryDataSourceUrl(standby, "themis_bootstrap"), databaseSecret, transportStore,
                            sharedSecret, signingStore, signingSecret, deploymentIdentityTrustFile, journalSecret,
                            bootstrapPolicy, keycloak, fixtures);
            Path bootstrapAuditWithhold = directory.resolve("bootstrap-audit-withhold.txt");
            Path bootstrapAcknowledgements = directory.resolve("bootstrap-audit-acknowledgements.log");
            Files.writeString(bootstrapAuditWithhold, "BOOTSTRAP\n");
            Path initialBootstrapLog = directory.resolve("central-fresh-initial-attempt.log");
            centralBootstrap = startCentral(preparedBootstrap.configuration(), initialBootstrapLog, true, null,
                    bootstrapAuditWithhold, bootstrapAcknowledgements, null);
            CentralBootstrapProcessSupport.awaitStartupFailure(centralBootstrap, initialBootstrapLog,
                    Duration.ofSeconds(30), "initial Bootstrap with mandatory audit withheld");
            centralBootstrap = null;
            DataSource bootstrapDataSource = dataSource(standby, "themis_bootstrap");
            JdbcPolicyRepositoryStore bootstrapStore = new JdbcPolicyRepositoryStore(bootstrapDataSource);
            var committedBootstrap = bootstrapStore.latestCommitted().orElseThrow();
            UUID bootstrapOperationId = committedBootstrap.operationId();
            assertEquals(1, committedBootstrap.revision().number());
            assertTrue(bootstrapStore.current().isEmpty());
            assertEquals(0, countEligibility(bootstrapDataSource));
            assertTrue(Files.readString(bootstrapAcknowledgements).contains("WITHHELD operationId="
                    + bootstrapOperationId + " revision=1"));

            Path restartLog = directory.resolve("central-fresh-restart-attempt.log");
            centralBootstrap = startCentral(preparedBootstrap.configuration(), restartLog, true, null,
                    bootstrapAuditWithhold, bootstrapAcknowledgements, null);
            CentralBootstrapProcessSupport.awaitStartupFailure(centralBootstrap, restartLog,
                    Duration.ofSeconds(30), "Central restart while Bootstrap evidence remains withheld");
            centralBootstrap = null;
            assertEquals(bootstrapOperationId, bootstrapStore.latestCommitted().orElseThrow().operationId());
            assertTrue(bootstrapStore.current().isEmpty());

            int peerCentralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int peerManagerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            Path peerConfig = CentralBootstrapProcessSupport.alternateBootstrapConfiguration(preparedBootstrap,
                    directory, "central-bootstrap-peer", peerCentralPort, peerManagerPort,
                    preparedBootstrap.bootstrapIdentityId());
            Path peerLog = directory.resolve("central-bootstrap-peer.log");
            centralBootstrap = startCentral(peerConfig, peerLog, true, null,
                    bootstrapAuditWithhold, bootstrapAcknowledgements, null);
            CentralBootstrapProcessSupport.awaitStartupFailure(centralBootstrap, peerLog,
                    Duration.ofSeconds(30), "peer Central startup while Bootstrap evidence remains withheld");
            centralBootstrap = null;
            assertEquals(bootstrapOperationId, bootstrapStore.latestCommitted().orElseThrow().operationId());
            assertTrue(bootstrapStore.current().isEmpty());

            int deniedCentralPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            int deniedManagerPort = CentralBootstrapProcessSupport.reservePort(reservedPorts);
            Path deniedConfig = CentralBootstrapProcessSupport.alternateBootstrapConfiguration(preparedBootstrap,
                    directory, "central-bootstrap-ineligible", deniedCentralPort, deniedManagerPort,
                    "oidc:" + "b".repeat(64));
            Path deniedLog = directory.resolve("central-bootstrap-ineligible.log");
            centralBootstrap = startCentral(deniedConfig, deniedLog, true, null,
                    bootstrapAuditWithhold, bootstrapAcknowledgements, null);
            CentralBootstrapProcessSupport.awaitStartupFailure(centralBootstrap, deniedLog,
                    Duration.ofSeconds(30), "Bootstrap attempt with an ineligible deployment identity");
            centralBootstrap = null;
            assertEquals(bootstrapOperationId, bootstrapStore.latestCommitted().orElseThrow().operationId());
            assertTrue(bootstrapStore.current().isEmpty());
            assertEquals(0, countEligibility(bootstrapDataSource));

            Files.writeString(bootstrapAuditWithhold, "");
            CentralBootstrapProcessSupport.FreshBootstrapProcess bootstrap =
                    CentralBootstrapProcessSupport.startPreparedBootstrap(preparedBootstrap, keycloak, fixtures,
                            bootstrapAuditWithhold, bootstrapAcknowledgements);
            centralBootstrap = bootstrap.process();
            bootstrapClient = bootstrap.client();
            assertEquals(1, bootstrap.initialRevision().number());
            assertEquals(bootstrapOperationId, bootstrapStore.current().orElseThrow().operationId());
            assertEquals(1, countEligibility(bootstrapDataSource));
            assertTrue(Files.readString(bootstrapAcknowledgements).contains("CONFIRMED operationId="
                    + bootstrapOperationId + " revision=1"));
            assertEquals(2, bootstrapClient.load(ThemisCentralSatelliteSupport.withChangeGrant(
                    fixtures.initialContent()), UUID.randomUUID(), 1, bootstrap.administrator()).number());

            long haltSignalsBefore = CentralBootstrapProcessSupport.countLogLines(controlSignalFile,
                    "SYSTEM_HALT THEMIS_POSTGRES_HA_PAIR_LOST");
            long recoveryStarted = System.nanoTime();
            primary.stop();
            standby.stop();
            RepositoryAuthorityProbe pairLossProbe = new RepositoryAuthorityProbe(
                    new JdbcPolicyRepositoryStore(dataSource(memberJdbcUrls.get(0))), fixtures.repositoryCodec(),
                    new PolicyValidator(), List.of(new PostgresMemberProbe(dataSource(memberJdbcUrls.get(0))),
                    new PostgresMemberProbe(dataSource(memberJdbcUrls.get(1)))));
            assertEquals(CentralRepositoryHealth.HA_PAIR_LOST, pairLossProbe.health());
            assertEquals(List.of(PostgresMemberProbe.Result.UNREACHABLE, PostgresMemberProbe.Result.UNREACHABLE),
                    pairLossProbe.lastMemberResults());
            var unavailablePrimaryReport = clientA.readiness(deploymentAssertion(fixtures, "central-a",
                    "oidc:" + "a".repeat(64)));
            assertEquals("INDETERMINATE", unavailablePrimaryReport.status().name());
            assertTrue(unavailablePrimaryReport.localHold());
            assertTrue(Boolean.TRUE.equals(
                    unavailablePrimaryReport.readinessFacts().get("haPairLossEstablished")));
            assertFalse(Boolean.TRUE.equals(
                    unavailablePrimaryReport.readinessFacts().get("authoritativeRepositoryAvailable")));
            JGroupsCentralManagementClient activeClientDuringOutage = clientA;
            CentralManagementFailureException bothStoresDown = assertThrows(CentralManagementFailureException.class,
                    () -> activeClientDuringOutage.currentSnapshot(fixtures.administratorPassport()));
            assertEquals("OPERATION_NOT_PERMITTED", bothStoresDown.safeReasonCode());
            CentralBootstrapProcessSupport.await(() -> CentralBootstrapProcessSupport.countLogLines(
                            controlSignalFile, "SYSTEM_HALT THEMIS_POSTGRES_HA_PAIR_LOST") > haltSignalsBefore,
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
            commitEligibleFixture(recoveredStore, fixtures.repositoryCodec(), candidate, UUID.randomUUID(),
                    recoveryActor, 1);
            commitEligibleFixture(recoveredStore, fixtures.repositoryCodec(), crashCandidate, crashOperationId,
                    recoveryActor, 2);
            commitEligibleFixture(recoveredStore, fixtures.repositoryCodec(), gracefulCandidate, gracefulOperationId,
                    recoveryActor, 3);
            commitEligibleFixture(recoveredStore, fixtures.repositoryCodec(), pendingCandidate, pendingOperationId,
                    recoveryActor, 4);
            assertEquals(5, recoveredStore.current().orElseThrow().revision().number());
            assertEquals(1, countOperation(recoveredDataSource, crashOperationId));
            assertEquals(1, countOperation(recoveredDataSource, gracefulOperationId));
            assertEquals(1, countOperation(recoveredDataSource, pendingOperationId));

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
            assertEquals(5, recoveredHead.number());
            assertEquals(fixtures.repositoryCodec().sha256(pendingCandidate), recoveredHead.contentSha256());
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

            long holdSignalsBeforeCorruption = CentralBootstrapProcessSupport.countLogLines(controlSignalFile,
                    "HOLD_GLOBAL");
            try (var connection = recoveredDataSource.getConnection();
                 var statement = connection.prepareStatement(
                         "UPDATE themis_policy_revision SET canonical_content = ? WHERE revision_number = ?")) {
                statement.setBytes(1, new byte[]{(byte) 0xff});
                statement.setLong(2, recoveredHead.number());
                assertEquals(1, statement.executeUpdate());
            }
            var corruptionReport = clientA.readiness(deploymentAssertion(fixtures, "central-a",
                    "oidc:" + "a".repeat(64)));
            assertEquals("INDETERMINATE", corruptionReport.status().name());
            assertTrue(corruptionReport.localHold());
            assertFalse(Boolean.TRUE.equals(corruptionReport.readinessFacts().get("repositoryIntegrityVerified")));
            assertFalse(Boolean.TRUE.equals(corruptionReport.readinessFacts().get("haPairLossEstablished")));
            CentralBootstrapProcessSupport.await(() -> CentralBootstrapProcessSupport.countLogLines(
                            controlSignalFile, "HOLD_GLOBAL") > holdSignalsBeforeCorruption,
                    Duration.ofSeconds(30), "HOLD_GLOBAL handoff after confirmed persisted-content corruption");
            JGroupsCentralManagementClient recoveredClientA = clientA;
            CentralManagementFailureException corruptAuthority = assertThrows(CentralManagementFailureException.class,
                    () -> recoveredClientA.currentSnapshot(recoveredFixtures.administratorPassport()));
            assertEquals("OPERATION_NOT_PERMITTED", corruptAuthority.safeReasonCode());
            System.out.println("THEMIS_RECOVERY_FIXTURE revision=5 operationIds=" + crashOperationId + ","
                    + gracefulOperationId + "," + pendingOperationId + " durationMs="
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