/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static net.fhirfactory.harmonia.themis.central.distribution.KybernetesLiveProcessProbe.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyStore;
import java.time.Duration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;
import net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralApplication;
import net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Live multi-process proof of the active/active Kybernetes Mesh and the existing Themis/Echo boundaries. */
class KybernetesDistributedControlPlaneLiveIT {
    private static final String AGENT_ROLE = "role.kybernetes-agent";
    private static final String ECHO_ROLE = "role.echo-operator";

    @org.junit.jupiter.api.io.TempDir
    Path temporaryDirectory;

    @Test
    @Timeout(value = 300, unit = TimeUnit.SECONDS)
    void activeActiveCentralsIndependentAgentsPythonAndLiveEchoInteroperate() throws Exception {
        Network network = Network.newNetwork();
        PostgreSQLContainer primary = CentralProcessHaSupport.primaryContainer(network);
        GenericContainer<?> standby = CentralProcessHaSupport.standbyContainer(network);
        KeycloakProviderFixture keycloak = null;
        Process themisA = null;
        Process themisB = null;
        Process centralA = null;
        Process centralB = null;
        Process echoAgent = null;
        Process independentAgent = null;
        KybernetesLiveProcessProbe.PythonParticipantProcess python = null;
        JGroupsCentralManagementClient managerA = null;
        JGroupsCentralManagementClient managerB = null;
        try {
            keycloak = KeycloakProviderFixture.start();
            primary.start();
            CentralProcessHaSupport.configureReplication(primary);
            standby.start();
            Set<Integer> reservedPorts = new HashSet<>(keycloak.mappedHostPorts());
            reservedPorts.add(primary.getMappedPort(5432));
            reservedPorts.add(standby.getMappedPort(5432));
            KybernetesDistributedProcessConfiguration.Ports ports =
                    KybernetesDistributedProcessConfiguration.reservePorts(reservedPorts);
            Path directory = Files.createTempDirectory(temporaryDirectory, "kybernetes-distributed-");
            DataSource primaryDataSource = CentralProcessHaSupport.dataSource(primary);
            DataSource standbyDataSource = CentralProcessHaSupport.dataSource(standby);
            CentralProcessHaSupport.awaitSynchronousStandby(primaryDataSource);
            KybernetesDistributedTestSupport.applyEchoSchemaAndMigration(primary);
            KybernetesDistributedTestSupport.createEchoWriterRole(primaryDataSource);
            CentralProcessHaSupport.assertSynchronousStandby(primaryDataSource);

            String writerJdbcUrl = CentralProcessHaSupport.primaryDataSourceUrl(primary,
                    CentralProcessHaSupport.DB_NAME);
            String standbyJdbcUrl = CentralProcessHaSupport.primaryDataSourceUrl(standby,
                    CentralProcessHaSupport.DB_NAME);
            String primaryAddress = KybernetesDistributedTestSupport.serverAddress(primaryDataSource);
            String standbyAddress = KybernetesDistributedTestSupport.serverAddress(standbyDataSource);

            Path databasePassword = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("postgres.password"), CentralProcessHaSupport.DB_PASSWORD);
            Path jgroupsPassword = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("jgroups.password"), CentralProcessHaSupport.JGROUPS_PASSWORD);
            Path signingPassword = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("central-signing.password"), CentralProcessHaSupport.SIGNING_PASSWORD);
            Path journalPassword = KybernetesDistributedTestSupport.randomBase64Secret(
                    directory.resolve("journal.hmac-key"), 32);
            Path echoWriterPassword = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("echo-writer.password"),
                    KybernetesDistributedTestSupport.ECHO_WRITER_PASSWORD);
            Path jgroupsKeyStore = ThemisCentralSatelliteSupport.createJGroupsKeyStore(
                    directory.resolve("themis-jgroups.jceks"));
            Path signingKeyStore = KybernetesDistributedTestSupport.createSigningKeyStore(
                    directory.resolve("central-process-signing.p12"), signingPassword);
            Path bootstrapPolicy = CentralProcessHaSupport.writeBootstrapPolicy(
                    directory.resolve("themis-bootstrap-policy.json"),
                    new PolicyRepositoryCodec(new net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec()));
            KeyPair deploymentIdentityKeys = KybernetesDistributedTestSupport.ed25519KeyPair();
            Path deploymentIdentityTrust = KybernetesDistributedTestSupport.publicKeyFile(
                    directory.resolve("deployment-identity.pub"), deploymentIdentityKeys.getPublic());
            Path themisSigningPublicKey = KybernetesDistributedTestSupport.publicKeyFile(
                    directory.resolve("themis-central-signing.pub"),
                    signingPublicKey(signingKeyStore, CentralProcessHaSupport.SIGNING_PASSWORD));

            Path bootstrapIdentity = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("bootstrap.identity.jwt"), keycloak.bootstrapEvidence);
            Path operatorIdentity = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("operator.identity.jwt"), keycloak.userEvidence);
            Path administratorIdentity = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("administrator.identity.jwt"), keycloak.administratorEvidence);
            Path agentIdentityA = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("agent-a.identity.jwt"), keycloak.agentEvidence);
            Path agentIdentityB = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("agent-b.identity.jwt"), keycloak.agentBEvidence);
            Path pythonIdentity = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("python.identity.jwt"), keycloak.pythonEvidence);
            PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(
                    new net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec());
            var foundation = ThemisCentralSatelliteSupport.loadFoundationPolicyRepository();
            var candidate = KybernetesLiveAgentProcessingPolicy.candidate(foundation);
            Path initialRepository = directory.resolve("themis-initial-repository.json");
            KybernetesDistributedTestSupport.protectedBytes(initialRepository, repositoryCodec.encode(candidate));
            List<String> initialRoleAssignments = List.of(
                    "role.themis-administrator=" + administratorIdentity,
                    "role.themis-operator=" + operatorIdentity,
                    "role.themis-satellite-agent=" + administratorIdentity,
                    "role.themis-satellite-agent=" + operatorIdentity,
                    "role.themis-satellite-agent=" + agentIdentityA,
                    "role.themis-satellite-agent=" + agentIdentityB,
                    "role.kybernetes-agent=" + agentIdentityA,
                    "role.kybernetes-operator=" + administratorIdentity,
                    "role.echo-operator=" + agentIdentityA,
                    "role.kybernetes-agent=" + agentIdentityB,
                    "role.kybernetes-agent=" + pythonIdentity);
            String satelliteBindings = String.join(",",
                    "central-a-satellite=" + keycloak.administrator.identityId(),
                    "central-b-satellite=" + keycloak.user.identityId(),
                    "agent-a-satellite=" + keycloak.agent.identityId(),
                    "agent-b-satellite=" + keycloak.agentB.identityId());
            Path themisConfigA = KybernetesDistributedProcessConfiguration.writeThemisCentralConfiguration(
                    directory.resolve("themis-a"), "themis-a", ports, writerJdbcUrl,
                    List.of(writerJdbcUrl, standbyJdbcUrl), databasePassword, jgroupsKeyStore, jgroupsPassword,
                    signingKeyStore, signingPassword, journalPassword, deploymentIdentityTrust, bootstrapPolicy,
                    initialRepository, bootstrapIdentity, keycloak.bootstrap.identityId(), initialRoleAssignments,
                    keycloak, satelliteBindings);
            Path themisConfigB = KybernetesDistributedProcessConfiguration.writeThemisCentralConfiguration(
                    directory.resolve("themis-b"), "themis-b", ports, writerJdbcUrl,
                    List.of(writerJdbcUrl, standbyJdbcUrl), databasePassword, jgroupsKeyStore, jgroupsPassword,
                    signingKeyStore, signingPassword, journalPassword, deploymentIdentityTrust, bootstrapPolicy,
                    initialRepository, bootstrapIdentity, keycloak.bootstrap.identityId(), List.of(),
                    keycloak, satelliteBindings);
            Path themisLogA = directory.resolve("themis-a.log");
            Path themisLogB = directory.resolve("themis-b.log");
            themisA = CentralProcessHaSupport.startCentral(themisConfigA, themisLogA);
            CentralProcessHaSupport.awaitStatus(themisA, themisLogA, "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);
            themisB = CentralProcessHaSupport.startCentral(themisConfigB, themisLogB);
            CentralProcessHaSupport.awaitStatus(themisB, themisLogB, "THEMIS_CENTRAL_STATUS=OPERATIONAL", 90);

            var jsonCodec = new net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec();
            CentralManagementMessageCodec managementCodec = new CentralManagementMessageCodec(jsonCodec,
                    repositoryCodec, new net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec(jsonCodec));
            managerA = KybernetesDistributedProcessConfiguration.managementClient("kybernetes-live-manager-a",
                    "themis-a", ports.get("themis-manager-a"), ports, jgroupsKeyStore, jgroupsPassword,
                    managementCodec);
            managerB = KybernetesDistributedProcessConfiguration.managementClient("kybernetes-live-manager-b",
                    "themis-b", ports.get("themis-manager-b"), ports, jgroupsKeyStore, jgroupsPassword,
                    managementCodec);
            managerA.start();
            managerB.start();
            SignedPassport currentAdministrator = managerA.issue(keycloak.administratorEvidence,
                    "role.themis-administrator", Duration.ofMinutes(30));
            SignedPassport kybernetesOperator = managerA.issue(keycloak.administratorEvidence,
                    "role.kybernetes-operator", Duration.ofMinutes(30));
            SignedPassport readinessPassport = managerA.issue(keycloak.userEvidence,
                    "role.themis-operator", Duration.ofMinutes(30));
            assertNotNull(managerA.currentSnapshot(currentAdministrator));
            assertNotNull(managerB.currentSnapshot(currentAdministrator));

            Duration passportLifetime = Duration.ofMinutes(5);
            SignedPassport agentAPassport = managerA.issue(keycloak.agentEvidence, AGENT_ROLE, passportLifetime);
            SignedPassport echoPassport = managerA.issue(keycloak.agentEvidence, ECHO_ROLE, passportLifetime);
            SignedPassport agentBPassport = managerA.issue(keycloak.agentBEvidence, AGENT_ROLE, passportLifetime);
            SignedPassport pythonPassport = managerA.issue(keycloak.pythonEvidence, AGENT_ROLE, passportLifetime);

            KybernetesDistributedTestSupport.TlsMaterial tls =
                    KybernetesDistributedTestSupport.createTlsMaterial(directory.resolve("tls"));
            KeyPair echoCentralKey = KybernetesDistributedTestSupport.ed25519KeyPair();
            KeyPair echoAgentAKey = KybernetesDistributedTestSupport.ed25519KeyPair();
            KeyPair echoAgentBKey = KybernetesDistributedTestSupport.ed25519KeyPair();
            Path echoCentralPrivateKey = KybernetesDistributedTestSupport.privateKeyFile(
                    directory.resolve("echo-central.pk8"), echoCentralKey);
            Path echoCentralPublicKey = KybernetesDistributedTestSupport.publicKeyFile(
                    directory.resolve("echo-central.pub"), echoCentralKey.getPublic());
            Path echoAgentAPrivateKey = KybernetesDistributedTestSupport.privateKeyFile(
                    directory.resolve("echo-agent-a.pk8"), echoAgentAKey);
            Path echoAgentAPublicKey = KybernetesDistributedTestSupport.publicKeyFile(
                    directory.resolve("echo-agent-a.pub"), echoAgentAKey.getPublic());
            Path echoAgentBPrivateKey = KybernetesDistributedTestSupport.privateKeyFile(
                    directory.resolve("echo-agent-b.pk8"), echoAgentBKey);
            Path echoAgentBPublicKey = KybernetesDistributedTestSupport.publicKeyFile(
                    directory.resolve("echo-agent-b.pub"), echoAgentBKey.getPublic());

            Path centralIdentityA = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("central-a.identity.jwt"), keycloak.administratorEvidence);
            Path centralIdentityB = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("central-b.identity.jwt"), keycloak.userEvidence);
            Path centralReadinessPassport = writePassport(directory.resolve("central-readiness.passport"),
                    readinessPassport);
            Path agentAPassportFile = writePassport(directory.resolve("agent-a.passport"), agentAPassport);
            Path echoPassportFile = writePassport(directory.resolve("agent-a-echo.passport"), echoPassport);
            Path agentBPassportFile = writePassport(directory.resolve("agent-b.passport"), agentBPassport);
            Path pythonPassportFile = writePassport(directory.resolve("python.passport"), pythonPassport);
            Path readinessA = KybernetesDistributedTestSupport.protectedFile(directory.resolve("agent-a.readiness"),
                    "AVAILABLE");
            Path readinessB = KybernetesDistributedTestSupport.protectedFile(directory.resolve("agent-b.readiness"),
                    "AVAILABLE");
            Path writerPassword = KybernetesDistributedTestSupport.protectedFile(
                    directory.resolve("kybernetes-writer.password"), CentralProcessHaSupport.DB_PASSWORD);
            String echoJdbcUrl = CentralProcessHaSupport.primaryDataSourceUrl(primary,
                    CentralProcessHaSupport.DB_NAME);

            Topic componentConcept = Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=ergon");
            SoftwareComponentInstanceReference agentAReference = new SoftwareComponentInstanceReference(
                    "Harmonia", componentConcept, OpaqueIdentifierPolicy.generate());
            SoftwareComponentInstanceReference agentBReference = new SoftwareComponentInstanceReference(
                    "Harmonia", componentConcept, OpaqueIdentifierPolicy.generate());
            UUID pythonInstanceId = OpaqueIdentifierPolicy.generate();
            SoftwareComponentInstanceReference pythonReference = new SoftwareComponentInstanceReference(
                    "Harmonia", componentConcept, pythonInstanceId);
            String agentCapabilities = "agent-hosted-processing,echo-observation,admission,durability";
            Path centralConfigA = KybernetesDistributedProcessConfiguration.writeCentralConfiguration(
                    directory.resolve("central-a.properties"), "central-a", ports, writerJdbcUrl, writerJdbcUrl,
                    standbyJdbcUrl, primaryAddress, standbyAddress, writerPassword, databasePassword, databasePassword,
                    tls.serverKeyStore(), tls.serverPasswordFile(), jgroupsKeyStore, jgroupsPassword,
                    themisSigningPublicKey, centralIdentityA, centralReadinessPassport,
                    keycloak.agent.identityId(), keycloak.agentB.identityId(), keycloak.python.identityId(),
                    agentAReference, agentBReference, pythonReference);
            Path centralConfigB = KybernetesDistributedProcessConfiguration.writeCentralConfiguration(
                    directory.resolve("central-b.properties"), "central-b", ports, writerJdbcUrl, writerJdbcUrl,
                    standbyJdbcUrl, primaryAddress, standbyAddress, writerPassword, databasePassword, databasePassword,
                    tls.serverKeyStore(), tls.serverPasswordFile(), jgroupsKeyStore, jgroupsPassword,
                    themisSigningPublicKey, centralIdentityB, centralReadinessPassport,
                    keycloak.agent.identityId(), keycloak.agentB.identityId(), keycloak.python.identityId(),
                    agentAReference, agentBReference, pythonReference);

            centralA = KybernetesDistributedTestSupport.startJavaChild(
                    KybernetesCentralApplication.class.getName(), centralConfigA, directory.resolve("central-a.log"));
            KybernetesDistributedTestSupport.awaitMarker(centralA, directory.resolve("central-a.log"),
                    "KYBERNETES_CENTRAL_STATUS=HTTP_LISTENING", Duration.ofSeconds(60));
            centralB = KybernetesDistributedTestSupport.startJavaChild(
                    KybernetesCentralApplication.class.getName(), centralConfigB, directory.resolve("central-b.log"));
            KybernetesDistributedTestSupport.awaitMarker(centralB, directory.resolve("central-b.log"),
                    "KYBERNETES_CENTRAL_STATUS=HTTP_LISTENING", Duration.ofSeconds(60));

            Path agentACommand = directory.resolve("agent-a.command");
            Path agentAResult = directory.resolve("agent-a.result");
            Path echoAgentConfig = KybernetesDistributedProcessConfiguration.writeAgentConfiguration(
                    directory.resolve("echo-agent-a.properties"), "agent-a", "agent-a", agentAReference,
                    "kybernetes-agent", agentCapabilities, agentIdentityA, agentAPassportFile,
                    echoPassportFile, tls.trustStore(), tls.trustPasswordFile(), themisSigningPublicKey,
                    jgroupsKeyStore, jgroupsPassword, ports, true, KybernetesDistributedProcessConfiguration.AGENT_A_NODE_ID,
                    echoAgentAPrivateKey, KybernetesDistributedProcessConfiguration.ECHO_CENTRAL_ID,
                    echoCentralPublicKey, KybernetesDistributedProcessConfiguration.AGENT_A_NODE_ID,
                    echoAgentAPublicKey, KybernetesDistributedProcessConfiguration.AGENT_B_NODE_ID,
                    echoAgentBPublicKey, true, echoCentralPrivateKey, echoPassportFile, echoWriterPassword, echoJdbcUrl,
                    agentACommand, agentAResult, readinessA, "audit-capture-a",
                    directory.resolve("themis-a.log.audit-acknowledgements"));
            Path agentBConfig = KybernetesDistributedProcessConfiguration.writeAgentConfiguration(
                    directory.resolve("agent-b.properties"), "agent-b", "agent-b", agentBReference,
                    "kybernetes-agent", agentCapabilities, agentIdentityB, agentBPassportFile,
                    null, tls.trustStore(), tls.trustPasswordFile(), themisSigningPublicKey,
                    jgroupsKeyStore, jgroupsPassword, ports, false, KybernetesDistributedProcessConfiguration.AGENT_B_NODE_ID,
                    echoAgentBPrivateKey, KybernetesDistributedProcessConfiguration.ECHO_CENTRAL_ID,
                    echoCentralPublicKey, KybernetesDistributedProcessConfiguration.AGENT_A_NODE_ID,
                    echoAgentAPublicKey, KybernetesDistributedProcessConfiguration.AGENT_B_NODE_ID,
                    echoAgentBPublicKey, false, echoCentralPrivateKey, echoPassportFile, echoWriterPassword, echoJdbcUrl,
                    directory.resolve("agent-b.command"), directory.resolve("agent-b.result"), readinessB,
                    "audit-capture-b", directory.resolve("themis-b.log.audit-acknowledgements"));
            echoAgent = KybernetesDistributedTestSupport.startJavaChild(
                    KybernetesEchoAgentProcess.class.getName(), echoAgentConfig, directory.resolve("echo-agent-a.log"));
            KybernetesDistributedTestSupport.awaitMarker(echoAgent, agentAResult,
                    directory.resolve("echo-agent-a.log"), "HOST_STATUS=RUNNING", Duration.ofSeconds(60));
            independentAgent = KybernetesDistributedTestSupport.startJavaChild(
                    KybernetesAdmittedWorkProcess.class.getName(), agentBConfig, directory.resolve("agent-b.log"));
            KybernetesDistributedTestSupport.awaitMarker(independentAgent, directory.resolve("agent-b.log"),
                    "KYBERNETES_AGENT_STATUS=RUNNING", Duration.ofSeconds(60));

            HttpResponse<String> targetActivation = activateTarget(ports, tls, kybernetesOperator, 0,
                    "startup-ingress", 3);
            assertEquals(200, targetActivation.statusCode(), targetActivation.body());
            assertTrue(targetActivation.body().contains("\"status\":\"ACTIVATED\""), targetActivation.body());
            HttpResponse<String> oamState = awaitOamState(ports, tls, kybernetesOperator, "central-a",
                    "STARTING", "STARTING", Duration.ofSeconds(30));
            HttpResponse<String> peerStartingState = awaitOamState(ports, tls, kybernetesOperator, "central-b",
                    "STARTING", "STARTING", Duration.ofSeconds(30));
            assertEquals(200, oamState.statusCode(), oamState.body());
            assertEquals(200, peerStartingState.statusCode(), peerStartingState.body());
            assertSameAuthoritativeState(oamState.body(), peerStartingState.body());
            String agentAStatus = command(agentACommand, agentAResult, "AGENT_STATUS", "AGENT_STATUS=",
                    Duration.ofSeconds(5));
            String agentBStatus = command(directory.resolve("agent-b.command"),
                    directory.resolve("agent-b.result"), "AGENT_STATUS", "AGENT_STATUS=", Duration.ofSeconds(5));
            String readiness = "agentA=" + Files.readString(readinessA) + " agentB=" + Files.readString(readinessB);
            String qualificationDiagnostics = qualificationDiagnostics(directory.resolve("central-a.log"),
                    directory.resolve("central-b.log"));
            assertTrue(oamState.body().contains("\"readiness\":\"STARTING\""),
                    oamState.body() + "\n" + agentAStatus + "\n" + agentBStatus + "\n" + readiness
                            + "\nqualification=" + qualificationDiagnostics);
            assertNotNull(managerA.currentSnapshot(currentAdministrator));
            assertNotNull(managerB.currentSnapshot(currentAdministrator));
            String auditMemberA = reportAuditCapture(agentACommand, agentAResult);
            String auditMemberB = reportAuditCapture(directory.resolve("agent-b.command"),
                    directory.resolve("agent-b.result"));
            assertTrue(auditMemberA.startsWith("AUDIT_CAPTURE=ACCEPTED"), auditMemberA);
            assertTrue(auditMemberB.startsWith("AUDIT_CAPTURE=ACCEPTED"), auditMemberB);

            Path agentBCommand = directory.resolve("agent-b.command");
            Path agentBResult = directory.resolve("agent-b.result");
            String deniedNormal = command(agentBCommand, agentBResult, "NORMAL_WORK", "WORK=",
                    Duration.ofSeconds(10));
            assertTrue(deniedNormal.startsWith("WORK=DENIED"), deniedNormal);
            String startupIngress = command(agentBCommand, agentBResult, "INGRESS_WORK", "WORK=",
                    Duration.ofSeconds(15));
            String agentBPostGrantStatus = command(agentBCommand, agentBResult, "AGENT_STATUS", "AGENT_STATUS=",
                    Duration.ofSeconds(5));
            assertTrue(startupIngress.startsWith("WORK=COMPLETED workClass=INGRESS"),
                    startupIngress + "\n" + oamState.body() + "\n" + agentAStatus + "\n" + agentBStatus
                            + "\n" + agentBPostGrantStatus);
            String agentBWorkId = field(startupIngress, "workId");
            assertTrue(Files.readString(agentBResult.resolveSibling(agentBResult.getFileName() + ".work"))
                    .contains(agentBWorkId), startupIngress);
            String syncResult = command(agentACommand, agentAResult, "SERVICE_PROBE_SYNC", "SERVICE_PROBE_SYNC=",
                    Duration.ofSeconds(30));
            String asyncResult = command(agentACommand, agentAResult, "SERVICE_PROBE_ASYNC", "SERVICE_PROBE_ASYNC=",
                    Duration.ofSeconds(30));
            assertTrue(syncResult.startsWith("SERVICE_PROBE_SYNC=ACCEPTED"), syncResult);
            assertTrue(asyncResult.startsWith("SERVICE_PROBE_ASYNC=PENDING"), asyncResult);
            assertTrue(syncResult.contains("processing=SERVICE_PROBE"), syncResult);
            assertTrue(asyncResult.contains("processing=SERVICE_PROBE"), asyncResult);
            UUID syncEventId = eventId(syncResult);
            UUID asyncEventId = eventId(asyncResult);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, syncEventId);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, asyncEventId);
            String asyncDelivery = command(agentACommand, agentAResult,
                    "ASYNC_DELIVERY_CONFIRMED=" + asyncEventId,
                    "ASYNC_DELIVERY_CONFIRMED=CONFIRMED", Duration.ofSeconds(10));
            assertTrue(asyncDelivery.contains("eventId=" + asyncEventId), asyncDelivery);
            String echoReports = awaitEchoReports(agentACommand, agentAResult,
                    directory.resolve("echo-agent-a.log"));
            assertTrue(reportCount(echoReports, "accepted") >= 3, echoReports);

            String normalDenied = command(agentACommand, agentAResult, "NORMAL_ADMISSION",
                    "NORMAL_ADMISSION=", Duration.ofSeconds(10));
            assertTrue(normalDenied.startsWith("NORMAL_ADMISSION=DENIED"), normalDenied);
            HttpResponse<String> normalActivation = activateTarget(ports, tls, kybernetesOperator, 1,
                    "normal-two-agent-work", 2);
            assertEquals(200, normalActivation.statusCode(), normalActivation.body());
            assertTrue(normalActivation.body().contains("\"status\":\"ACTIVATED\""), normalActivation.body());
            HttpResponse<String> operationalState = awaitOamState(ports, tls, kybernetesOperator, "central-a",
                    "OPERATIONAL", "OPERATIONAL", Duration.ofSeconds(30));
            HttpResponse<String> peerOperationalState = awaitOamState(ports, tls, kybernetesOperator, "central-b",
                    "OPERATIONAL", "OPERATIONAL", Duration.ofSeconds(30));
            assertEquals(200, operationalState.statusCode(), operationalState.body());
            assertEquals(200, peerOperationalState.statusCode(), peerOperationalState.body());
            assertTrue(operationalState.body().contains("\"operationalStatus\":\"OPERATIONAL\""),
                    operationalState.body());
            assertSameAuthoritativeState(operationalState.body(), peerOperationalState.body());
            List<String> normalAdmissionAttempts = awaitNormalAdmission(agentACommand, agentAResult,
                    Duration.ofSeconds(12));
            String normalDecision = normalAdmissionAttempts.get(normalAdmissionAttempts.size() - 1);
            assertTrue(normalDecision.startsWith("NORMAL_ADMISSION=PERMITTED"), String.join("\n",
                    normalAdmissionAttempts)
                    + "\ncentralA=" + operationalState.body() + "\ncentralB=" + peerOperationalState.body()
                    + "\nagent=" + command(agentACommand, agentAResult, "AGENT_STATUS", "AGENT_STATUS=",
                            Duration.ofSeconds(5)));
            List<String> normalWorkAttempts = awaitNormalWork(agentBCommand, agentBResult, Duration.ofSeconds(12));
            String normalWork = normalWorkAttempts.get(normalWorkAttempts.size() - 1);
            assertTrue(normalWork.startsWith("WORK=COMPLETED workClass=NORMAL"), normalWork);
            String normalSync = command(agentACommand, agentAResult, "SYNC", "SYNC=ACCEPTED",
                    Duration.ofSeconds(30));
            assertTrue(normalSync.contains("processing=ADMITTED workClass=NORMAL"), normalSync);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, eventId(normalSync));
            assertTrue(command(agentACommand, agentAResult, "MESH_STATUS", "MESH_NOTICE_COUNT=",
                    Duration.ofSeconds(30)).matches("(?s).*MESH_NOTICE_COUNT=[1-9][0-9]*.*"));
            python = startPython(directory, ports, tls, pythonPassportFile, pythonReference);
            String pythonConverged = awaitPythonStatus(python, 0, line ->
                    line.contains("PARTICIPANT_STATUS=ADMISSION_DENIED")
                            && line.contains("kybernetes:AVAILABLE")
                            && line.contains("echo-sync:AVAILABLE")
                            && line.contains("echo-async:AVAILABLE")
                            && line.contains("echo-persistence:AVAILABLE"), Duration.ofSeconds(30));
            assertTrue(pythonConverged.contains("central="), pythonConverged);

            managerA.revoke(echoPassport, keycloak.agentEvidence, "TEST_ECHO_PASSPORT_REVOKED");
            Thread.sleep(1500);
            assertTrue(command(agentACommand, agentAResult, "ECHO_DENIAL_PROBE", "ECHO_OPERATION=DENIED",
                    Duration.ofSeconds(10)).contains("ECHO_OPERATION=DENIED"));
            String revokedSync = command(agentACommand, agentAResult, "SYNC", "SYNC=",
                    Duration.ofSeconds(10));
            assertTrue(revokedSync.startsWith("SYNC=DENIED"), revokedSync);

            echoPassport = managerA.issue(keycloak.agentEvidence, ECHO_ROLE, passportLifetime);
            writePassport(echoPassportFile, echoPassport);
            Thread.sleep(1500);
            String restoredEchoPep = command(agentACommand, agentAResult, "ECHO_PEP_DIAGNOSTIC", "ECHO_PEP=",
                    Duration.ofSeconds(10));
            assertTrue(restoredEchoPep.startsWith("ECHO_PEP=PERMIT"), restoredEchoPep);
            command(agentACommand, agentAResult, "RESTART_LOG_CENTRAL", "LOG_CENTRAL=RESTARTED",
                    Duration.ofSeconds(15));
            String recoveredSyncProbe = command(agentACommand, agentAResult, "SERVICE_PROBE_SYNC",
                    "SERVICE_PROBE_SYNC=", Duration.ofSeconds(30));
            assertTrue(recoveredSyncProbe.startsWith("SERVICE_PROBE_SYNC=ACCEPTED"), recoveredSyncProbe);
            String recoveredAsyncProbe = command(agentACommand, agentAResult, "SERVICE_PROBE_ASYNC",
                    "SERVICE_PROBE_ASYNC=", Duration.ofSeconds(30));
            assertTrue(recoveredAsyncProbe.startsWith("SERVICE_PROBE_ASYNC=PENDING"), recoveredAsyncProbe);
            UUID recoveredSyncEventId = eventId(recoveredSyncProbe);
            UUID recoveredAsyncEventId = eventId(recoveredAsyncProbe);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, recoveredSyncEventId);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, recoveredAsyncEventId);
            command(agentACommand, agentAResult, "ASYNC_DELIVERY_CONFIRMED=" + recoveredAsyncEventId,
                    "ASYNC_DELIVERY_CONFIRMED=CONFIRMED", Duration.ofSeconds(10));
            String recoveredEchoReports = awaitEchoReports(agentACommand, agentAResult,
                    directory.resolve("echo-agent-a.log"));
            assertTrue(reportCount(recoveredEchoReports, "accepted") >= 3, recoveredEchoReports);
            assertNotNull(managerA.currentSnapshot(currentAdministrator));
            assertNotNull(managerB.currentSnapshot(currentAdministrator));
            String recoveredAuditA = reportAuditCapture(agentACommand, agentAResult);
            String recoveredAuditB = reportAuditCapture(directory.resolve("agent-b.command"),
                    directory.resolve("agent-b.result"));
            assertTrue(recoveredAuditA.startsWith("AUDIT_CAPTURE=ACCEPTED"), recoveredAuditA);
            assertTrue(recoveredAuditB.startsWith("AUDIT_CAPTURE=ACCEPTED"), recoveredAuditB);
            HttpResponse<String> recoveredOperationalState = awaitOamState(ports, tls, kybernetesOperator,
                    "central-a", "OPERATIONAL", "OPERATIONAL", Duration.ofSeconds(30));
            assertEquals(200, recoveredOperationalState.statusCode(), recoveredOperationalState.body());
            List<String> resumedAdmissionAttempts = awaitNormalAdmission(agentACommand, agentAResult,
                    Duration.ofSeconds(12));
            String resumedAdmission = resumedAdmissionAttempts.get(resumedAdmissionAttempts.size() - 1);
            assertTrue(resumedAdmission.startsWith("NORMAL_ADMISSION=PERMITTED"),
                    String.join("\n", resumedAdmissionAttempts) + "\n" + recoveredOperationalState.body());
            List<String> resumedWorkAttempts = awaitNormalWork(directory.resolve("agent-b.command"),
                    directory.resolve("agent-b.result"), Duration.ofSeconds(12));
            String resumedWork = resumedWorkAttempts.get(resumedWorkAttempts.size() - 1);
            assertTrue(resumedWork.startsWith("WORK=COMPLETED workClass=NORMAL"), resumedWork);
            String recoveredSync = command(agentACommand, agentAResult, "SYNC", "SYNC=ACCEPTED",
                    Duration.ofSeconds(30));
            assertTrue(recoveredSync.contains("processing=ADMITTED workClass=NORMAL"), recoveredSync);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, eventId(recoveredSync));

            CentralProcessHaSupport.stop(centralA);
            centralA = null;
            int beforeFailover = pythonStatusLines(python.log()).size();
            String failover = awaitPythonStatus(python, beforeFailover, line -> line.contains("central=central-b"),
                    Duration.ofSeconds(30));
            assertTrue(failover.contains("central=central-b"), failover);
            centralA = KybernetesDistributedTestSupport.startJavaChild(
                    KybernetesCentralApplication.class.getName(), centralConfigA, directory.resolve("central-a-restart.log"));
            KybernetesDistributedTestSupport.awaitMarker(centralA, directory.resolve("central-a-restart.log"),
                    "KYBERNETES_CENTRAL_STATUS=HTTP_LISTENING", Duration.ofSeconds(60));
            HttpResponse<String> restartedInitialState = readOamState(ports, tls, kybernetesOperator, "central-a");
            assertEquals(200, restartedInitialState.statusCode(), restartedInitialState.body());
            assertFalse(restartedInitialState.body().contains("\"operationalStatus\":\"OPERATIONAL\""),
                    "a restarted Central must not reuse expired process-local service evidence: "
                            + restartedInitialState.body());
            HttpResponse<String> restartedCentralState = restoreOperationalAfterRestart(ports, tls,
                    kybernetesOperator, currentAdministrator, managerA, managerB, primaryDataSource,
                    agentACommand, agentAResult, agentBCommand, agentBResult);
            assertEquals(200, restartedCentralState.statusCode(), restartedCentralState.body());
            assertTrue(restartedCentralState.body().contains("\"operationalStatus\":\"OPERATIONAL\""),
                    restartedCentralState.body());
            assertRestartedState(operationalState.body(), restartedCentralState.body());
            List<String> postRestartWork = awaitNormalWork(agentBCommand, agentBResult, Duration.ofSeconds(12));
            assertTrue(postRestartWork.get(postRestartWork.size() - 1).startsWith("WORK=COMPLETED workClass=NORMAL"),
                    String.join("\n", postRestartWork) + "\n" + restartedCentralState.body());
            KybernetesLiveProcessProbe.PythonStop pythonShutdown = stopPython(python);
            python = null;
            assertEquals(0, pythonShutdown.exitCode());
            assertTrue(pythonShutdown.statuses().contains("DEREGISTERED"), pythonShutdown.statuses());
        } finally {
            if (python != null) {
                stopPython(python);
            }
            stop(echoAgent);
            stop(independentAgent);
            stop(centralA);
            stop(centralB);
            stop(themisA);
            stop(themisB);
            if (managerA != null) {
                managerA.close();
            }
            if (managerB != null) {
                managerB.close();
            }
            if (keycloak != null) {
                keycloak.close();
            }
            stop(standby);
            stop(primary);
            network.close();
        }
    }

    private static SSLContext trustedClientContext(KybernetesDistributedTestSupport.TlsMaterial tls) throws Exception {
        char[] password = Files.readString(tls.trustPasswordFile()).strip().toCharArray();
        try {
            KeyStore trustStore = KeyStore.getInstance("PKCS12");
            try (var input = Files.newInputStream(tls.trustStore())) {
                trustStore.load(input, password);
            }
            TrustManagerFactory trustManagers = TrustManagerFactory.getInstance(
                    TrustManagerFactory.getDefaultAlgorithm());
            trustManagers.init(trustStore);
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustManagers.getTrustManagers(), null);
            return sslContext;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static HttpResponse<String> activateTarget(
            KybernetesDistributedProcessConfiguration.Ports ports,
            KybernetesDistributedTestSupport.TlsMaterial tls, SignedPassport operatorPassport,
            long expectedRevision, String targetId, int minimumNormalInstances) throws Exception {
        String target = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<operational-target-state xmlns=\"urn:harmonia:kybernetes:operational-target-state:v1\" "
                + "targetId=\"" + targetId + "\">"
                + "<requirement id=\"ingress-admission\" componentId=\"kybernetes-agent\" minimumInstances=\"2\">"
                + "<capability>admission</capability></requirement>"
                + "<requirement id=\"ingress-durability\" componentId=\"kybernetes-agent\" minimumInstances=\"2\">"
                + "<capability>durability</capability></requirement>"
                + "<requirement id=\"agent-work\" componentId=\"kybernetes-agent\" minimumInstances=\""
                + minimumNormalInstances + "\"><capability>agent-hosted-processing</capability></requirement>"
                + "</operational-target-state>";
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://127.0.0.1:"
                        + ports.get("central-a-https") + "/oam/v1/target"))
                .timeout(Duration.ofSeconds(20))
                .header("X-Harmonia-Passport", SignedPassportHeaderCodec.encode(operatorPassport))
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .header("X-Expected-Revision", Long.toString(expectedRevision))
                .header("Content-Type", "application/xml; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(target, StandardCharsets.UTF_8)).build();
        return HttpClient.newBuilder().sslContext(trustedClientContext(tls)).connectTimeout(Duration.ofSeconds(5)).build()
                .send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static HttpResponse<String> readOamState(KybernetesDistributedProcessConfiguration.Ports ports,
                                                      KybernetesDistributedTestSupport.TlsMaterial tls,
                                                      SignedPassport operatorPassport, String centralId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://127.0.0.1:"
                        + ports.get(centralId + "-https") + "/oam/v1/state"))
                .timeout(Duration.ofSeconds(20))
                .header("X-Harmonia-Passport", SignedPassportHeaderCodec.encode(operatorPassport))
                .GET().build();
        return HttpClient.newBuilder().sslContext(trustedClientContext(tls)).connectTimeout(Duration.ofSeconds(5)).build()
                .send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static HttpResponse<String> awaitOamState(
            KybernetesDistributedProcessConfiguration.Ports ports,
            KybernetesDistributedTestSupport.TlsMaterial tls, SignedPassport operatorPassport,
            String centralId, String expectedReadiness, String expectedOperationalStatus, Duration maximumWait)
            throws Exception {
        long deadline = System.nanoTime() + maximumWait.toNanos();
        HttpResponse<String> latest = null;
        while (System.nanoTime() < deadline) {
            latest = readOamState(ports, tls, operatorPassport, centralId);
            if (latest.statusCode() == 200
                    && latest.body().contains("\"readiness\":\"" + expectedReadiness + "\"")
                    && latest.body().contains("\"operationalStatus\":\"" + expectedOperationalStatus + "\"")) {
                return latest;
            }
            Thread.sleep(250);
        }
        return latest;
    }

    private static String field(String result, String name) {
        String prefix = name + "=";
        for (String token : result.split(" ")) {
            if (token.startsWith(prefix)) {
                return token.substring(prefix.length());
            }
        }
        throw new IllegalArgumentException("work result omitted its operation identity");
    }

    private static void assertSameAuthoritativeState(String first, String second) {
        for (String field : List.of("targetRevision", "readiness", "operationalStatus")) {
            assertEquals(jsonField(first, field), jsonField(second, field), "peer state field " + field);
        }
        assertTrue(Long.parseLong(jsonField(second, "controlEpoch"))
                >= Long.parseLong(jsonField(first, "controlEpoch")), "peer control epoch regressed");
        assertTrue(Long.parseLong(jsonField(second, "stateEpoch"))
                >= Long.parseLong(jsonField(first, "stateEpoch")), "peer state epoch regressed");
    }

    private static void assertRestartedState(String before, String after) {
        assertEquals(jsonField(before, "targetRevision"), jsonField(after, "targetRevision"));
        assertEquals(jsonField(before, "readiness"), jsonField(after, "readiness"));
        assertEquals(jsonField(before, "operationalStatus"), jsonField(after, "operationalStatus"));
        assertTrue(Long.parseLong(jsonField(after, "controlEpoch"))
                >= Long.parseLong(jsonField(before, "controlEpoch")), "control epoch regressed after restart");
        assertTrue(Long.parseLong(jsonField(after, "stateEpoch"))
                >= Long.parseLong(jsonField(before, "stateEpoch")), "state epoch regressed after restart");
    }

    private static String jsonField(String document, String name) {
        String key = "\"" + name + "\"";
        int keyOffset = document.indexOf(key);
        int separator = keyOffset < 0 ? -1 : document.indexOf(':', keyOffset + key.length());
        if (separator < 0) {
            throw new IllegalArgumentException("state document omitted " + name);
        }
        int start = separator + 1;
        while (start < document.length() && Character.isWhitespace(document.charAt(start))) {
            start++;
        }
        int end = start;
        if (document.charAt(start) == '"') {
            end = document.indexOf('"', start + 1) + 1;
        } else {
            while (end < document.length() && document.charAt(end) != ',' && document.charAt(end) != '}') {
                end++;
            }
        }
        if (end <= start) {
            throw new IllegalArgumentException("state document has malformed " + name);
        }
        return document.substring(start, end).trim();
    }

    private static String reportAuditCapture(Path commandFile, Path resultFile) throws Exception {
        String latest = "AUDIT_CAPTURE=UNRESOLVED reason=NO_COMMAND_RESULT";
        for (int attempt = 0; attempt < 8; attempt++) {
            latest = command(commandFile, resultFile, "AUDIT_CAPTURE_OBSERVE", "AUDIT_CAPTURE=",
                    Duration.ofSeconds(5));
            if (latest.startsWith("AUDIT_CAPTURE=ACCEPTED")) {
                return latest;
            }
            Thread.sleep(250);
        }
        return latest;
    }

    private static List<String> awaitNormalAdmission(Path commandFile, Path resultFile, Duration maximumWait)
            throws Exception {
        List<String> attempts = new ArrayList<>();
        long deadline = System.nanoTime() + maximumWait.toNanos();
        while (System.nanoTime() < deadline) {
            String result = command(commandFile, resultFile, "NORMAL_ADMISSION", "NORMAL_ADMISSION=",
                    Duration.ofSeconds(3));
            attempts.add(result);
            if (result.startsWith("NORMAL_ADMISSION=PERMITTED")) {
                return List.copyOf(attempts);
            }
            Thread.sleep(100);
        }
        return List.copyOf(attempts);
    }

    private static List<String> awaitNormalWork(Path commandFile, Path resultFile, Duration maximumWait)
            throws Exception {
        List<String> attempts = new ArrayList<>();
        long deadline = System.nanoTime() + maximumWait.toNanos();
        while (System.nanoTime() < deadline) {
            String result = command(commandFile, resultFile, "NORMAL_WORK", "WORK=", Duration.ofSeconds(3));
            attempts.add(result);
            if (result.startsWith("WORK=COMPLETED workClass=NORMAL")) {
                return List.copyOf(attempts);
            }
            Thread.sleep(100);
        }
        return List.copyOf(attempts);
    }

    private static HttpResponse<String> restoreOperationalAfterRestart(
            KybernetesDistributedProcessConfiguration.Ports ports,
            KybernetesDistributedTestSupport.TlsMaterial tls, SignedPassport operatorPassport,
            SignedPassport currentAdministrator, JGroupsCentralManagementClient managerA,
            JGroupsCentralManagementClient managerB, DataSource primaryDataSource,
            Path agentACommand, Path agentAResult, Path agentBCommand, Path agentBResult) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
        HttpResponse<String> latest = null;
        while (System.nanoTime() < deadline) {
            assertNotNull(managerA.currentSnapshot(currentAdministrator));
            assertNotNull(managerB.currentSnapshot(currentAdministrator));
            String sync = command(agentACommand, agentAResult, "SERVICE_PROBE_SYNC", "SERVICE_PROBE_SYNC=",
                    Duration.ofSeconds(15));
            assertTrue(sync.startsWith("SERVICE_PROBE_SYNC=ACCEPTED"), sync);
            String asynchronous = command(agentACommand, agentAResult, "SERVICE_PROBE_ASYNC",
                    "SERVICE_PROBE_ASYNC=", Duration.ofSeconds(15));
            assertTrue(asynchronous.startsWith("SERVICE_PROBE_ASYNC=PENDING"), asynchronous);
            UUID syncEventId = eventId(sync);
            UUID asyncEventId = eventId(asynchronous);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, syncEventId);
            KybernetesDistributedTestSupport.awaitStoredSignedEvent(primaryDataSource, asyncEventId);
            command(agentACommand, agentAResult, "ASYNC_DELIVERY_CONFIRMED=" + asyncEventId,
                    "ASYNC_DELIVERY_CONFIRMED=CONFIRMED", Duration.ofSeconds(10));
            assertTrue(reportAuditCapture(agentACommand, agentAResult).startsWith("AUDIT_CAPTURE=ACCEPTED"));
            assertTrue(reportAuditCapture(agentBCommand, agentBResult).startsWith("AUDIT_CAPTURE=ACCEPTED"));
            latest = readOamState(ports, tls, operatorPassport, "central-a");
            if (latest.statusCode() == 200
                    && latest.body().contains("\"readiness\":\"OPERATIONAL\"")
                    && latest.body().contains("\"operationalStatus\":\"OPERATIONAL\"")) {
                return latest;
            }
            Thread.sleep(150);
        }
        return latest;
    }

    private static String qualificationDiagnostics(Path... centralLogs) throws Exception {
        List<String> diagnostics = new ArrayList<>();
        for (Path log : centralLogs) {
            if (Files.isRegularFile(log)) {
                Files.readAllLines(log).stream()
                        .filter(line -> line.contains("KYBERNETES_COMPONENT_EVIDENCE_"))
                        .forEach(diagnostics::add);
            }
        }
        return String.join(";", diagnostics);
    }
}