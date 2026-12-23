/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;

/** Host-only properties composition for the reproducible multi-process Candidate 002 integration proof. */
final class KybernetesDistributedProcessConfiguration {
    static final String THEMIS_CLUSTER = "themis-process-cluster";
    static final String CP_CLUSTER = "harmonia-kybernetes-live";
    static final String ECHO_SYNC_CLUSTER = "Log-Event-Synchronous";
    static final String ECHO_ASYNC_CLUSTER = "Log-Event-Asynchronous";
    static final UUID ECHO_CENTRAL_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174900");
    static final UUID AGENT_A_NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174901");
    static final UUID AGENT_B_NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174902");


    private KybernetesDistributedProcessConfiguration() {
    }

    static Ports reservePorts(Set<Integer> reserved) throws IOException {
        Map<String, Integer> ports = new HashMap<>();
        for (String name : List.of("themis-a", "themis-b", "themis-manager-a", "themis-manager-b",
                "central-a-themis-a",
                "central-a-themis-b", "central-b-themis-a", "central-b-themis-b", "central-a-satellite",
                "central-b-satellite", "agent-a-satellite", "agent-b-satellite", "central-a-https",
                "central-b-https", "central-a-mesh", "central-b-mesh", "agent-a-mesh", "agent-b-mesh",
                "echo-a-sync-sender", "echo-a-async-sender", "echo-a-sync-receiver", "echo-a-async-receiver",
                "echo-b-sync-sender", "echo-b-async-sender")) {
            ports.put(name, KybernetesDistributedTestSupport.reservePort(reserved));
        }
        return new Ports(Map.copyOf(ports));
    }

    static Path writeThemisCentralConfiguration(Path directory, String nodeId, Ports ports, String jdbcUrl,
                                                List<String> memberJdbcUrls, Path databaseSecret,
                                                Path transportStore, Path jgroupsSecret,
                                                Path signingStore, Path signingSecret, Path journalSecret,
                                                Path deploymentTrustFile, Path bootstrapPolicy,
                                                Path initialRepository, Path bootstrapEvidence,
                                                String bootstrapIdentityId, List<String> initialRoleAssignments,
                                                KeycloakProviderFixture keycloak,
                                                String satelliteBindings) throws Exception {
        Path config;
        if (nodeId.equals("themis-a")) {
            config = CentralBootstrapProcessSupport.writeConfiguration(directory, nodeId, THEMIS_CLUSTER,
                    ports.get(nodeId), ports.get("themis-manager-a"), jdbcUrl, databaseSecret,
                    transportStore, jgroupsSecret, signingStore, signingSecret, deploymentTrustFile, journalSecret,
                    bootstrapPolicy, initialRepository, bootstrapEvidence, bootstrapIdentityId,
                    initialRoleAssignments, keycloak.bootstrap.identityId(), keycloak.issuer,
                    keycloak.jwksUri.toString());
        } else {
            config = CentralProcessHaSupport.writeConfiguration(directory, THEMIS_CLUSTER, nodeId,
                    ports.get(nodeId), ports.themisCentres(), ports.themisMembers(), jdbcUrl, memberJdbcUrls,
                    databaseSecret, jgroupsSecret, transportStore, signingStore, signingSecret, journalSecret,
                    deploymentTrustFile, bootstrapPolicy);
        }
        Properties properties = load(config);
        properties.setProperty("identity.issuer", keycloak.issuer);
        properties.setProperty("identity.audience", "themis-api");
        properties.setProperty("identity.jwksUri", keycloak.jwksUri.toString());
        properties.setProperty("satellite.identityBindings", satelliteBindings);
        properties.setProperty("database.memberJdbcUrls", String.join(",", memberJdbcUrls));
        properties.setProperty("transport.initialHosts", ports.themisCentres().stream()
                .map(port -> "127.0.0.1[" + port + "]").collect(java.util.stream.Collectors.joining(",")));
        properties.setProperty("transport.allowedMemberHosts", ports.themisMembers().stream()
                .map(port -> "127.0.0.1/" + port).collect(java.util.stream.Collectors.joining(",")));
        store(config, properties);
        return config;
    }

    static JGroupsCentralManagementClient managementClient(String memberId, String targetCentralId, int bindPort,
                                                            Ports ports, Path keyStore, Path passwordFile,
                                                            CentralManagementMessageCodec codec) throws IOException {
        List<String> initialHosts = ports.themisCentres().stream()
                .map(port -> "127.0.0.1[" + port + "]").toList();
        List<String> allowedHosts = ports.themisMembers().stream()
                .map(port -> "127.0.0.1/" + port).toList();
        JGroupsTransportConfiguration transport = new JGroupsTransportConfiguration("127.0.0.1", bindPort,
                initialHosts, allowedHosts, keyStore.toString(), "JCEKS",
                Files.readString(passwordFile).strip(), "themis-test");
        return new JGroupsCentralManagementClient(memberId, targetCentralId, THEMIS_CLUSTER, transport, codec,
                java.time.Duration.ofSeconds(20));
    }

    static Path writeCentralConfiguration(Path file, String nodeId, Ports ports,
                                          String writerJdbcUrl, String primaryJdbcUrl, String standbyJdbcUrl,
                                          String primaryAddress, String standbyAddress,
                                          Path writerPassword, Path primaryPassword, Path standbyPassword,
                                          Path httpsKeyStore, Path httpsPassword,
                                          Path jgroupsKeyStore, Path jgroupsPassword, Path themisSigningPublicKey,
                                          Path satelliteIdentity, Path readinessPassport,
                                          String agentAIdentity, String agentBIdentity, String pythonIdentity,
                                          SoftwareComponentInstanceReference agentAReference,
                                          SoftwareComponentInstanceReference agentBReference,
                                          SoftwareComponentInstanceReference pythonReference) throws IOException {
        Properties properties = new Properties();
        String centralAAddress = address("127.0.0.1", ports.get("central-a-mesh"));
        String centralBAddress = address("127.0.0.1", ports.get("central-b-mesh"));
        properties.setProperty("central.nodeId", nodeId);
        properties.setProperty("central.engineIds", "central-a,central-b");
        properties.setProperty("central.engine.central-a.meshAddress", centralAAddress);
        properties.setProperty("central.engine.central-b.meshAddress", centralBAddress);
        properties.setProperty("central.mesh.clusterName", CP_CLUSTER);
        properties.setProperty("central.solutionName", "Harmonia");
        properties.setProperty("central.deploymentScope", "harmonia-live-test");
        properties.setProperty("central.https.bindAddress", "127.0.0.1");
        properties.setProperty("central.https.port", Integer.toString(ports.get(nodeId + "-https")));
        properties.setProperty("central.https.keyStore", httpsKeyStore.toString());
        properties.setProperty("central.https.keyStoreType", "PKCS12");
        properties.setProperty("central.https.keyStorePasswordFile", httpsPassword.toString());
        setTransport(properties, "central.mesh.transport", ports.get(nodeId + "-mesh"),
                List.of(ports.get("central-a-mesh"), ports.get("central-b-mesh")),
                List.of(ports.get("central-a-mesh"), ports.get("central-b-mesh"), ports.get("agent-a-mesh"),
                        ports.get("agent-b-mesh")), jgroupsKeyStore, jgroupsPassword);

        properties.setProperty("central.heartbeatLeaseMillis", "12000");
        properties.setProperty("central.maximumObservationLifetimeMillis", "20000");
        properties.setProperty("central.maximumClockSkewMillis", "1000");
        properties.setProperty("central.authorityLeaseMillis", "5000");
        properties.setProperty("central.grantLifetimeMillis", "2500");
        properties.setProperty("central.startupGracePeriodMillis", "30000");
        properties.setProperty("central.reconciliationIntervalMillis", "500");
        properties.setProperty("central.postgresProbeIntervalMillis", "500");
        properties.setProperty("central.postgresProbeLifetimeMillis", "3000");
        properties.setProperty("postgres.writer.jdbcUrl", writerJdbcUrl);
        properties.setProperty("postgres.writer.username", CentralProcessHaSupport.DB_USER);
        properties.setProperty("postgres.writer.passwordFile", writerPassword.toString());
        properties.setProperty("postgres.memberIds", "postgres-a,postgres-b");
        addPostgresMember(properties, "postgres-a", primaryJdbcUrl, primaryAddress, primaryPassword);
        addPostgresMember(properties, "postgres-b", standbyJdbcUrl, standbyAddress, standbyPassword);

        properties.setProperty("themis.management.clusterName", THEMIS_CLUSTER);
        properties.setProperty("themis.centralIds", "themis-a,themis-b");
        properties.setProperty("themis.management.requestTimeoutMillis", "3000");
        properties.setProperty("themis.central.passportFile", readinessPassport.toString());
        properties.setProperty("themis.satellite.nodeId", nodeId + "-satellite");
        properties.setProperty("themis.satellite.identityEvidenceFile", satelliteIdentity.toString());
        properties.setProperty("themis.satellite.trustedCentralIds", "themis-a,themis-b");
        properties.setProperty("themis.satellite.disconnectedOperationBoundMillis", "3000");
        properties.setProperty("themis.satellite.heartbeatMaximumAgeMillis", "8000");
        properties.setProperty("themis.satellite.heartbeatMaximumFutureSkewMillis", "1000");
        properties.setProperty("themis.satellite.pollingIntervalMillis", "500");
        properties.setProperty("themis.satellite.maximumRequestAgeMillis", "15000");
        setTransport(properties, "themis.satellite.transport", ports.get(nodeId + "-satellite"),
                List.of(ports.get("themis-a"), ports.get("themis-b")), ports.themisMembers(),
                jgroupsKeyStore, jgroupsPassword);
        for (String themisId : List.of("themis-a", "themis-b")) {
            String prefix = "themis.central." + themisId + ".";
            properties.setProperty(prefix + "managementMemberId", nodeId + "-" + themisId + "-readiness");
            setTransport(properties, prefix + "management.transport",
                    ports.get(nodeId + "-" + themisId), List.of(ports.get("themis-a"), ports.get("themis-b")),
                    ports.themisMembers(), jgroupsKeyStore, jgroupsPassword);
        }
        properties.setProperty("themis.trust.central-live-key.publicKeyFile", themisSigningPublicKey.toString());

        addAgent(properties, "agent-a", agentAIdentity,
                "kybernetes-agent", agentAReference,
                "agent-hosted-processing,echo-observation,admission,durability");
        addAgent(properties, "agent-b", agentBIdentity,
                "kybernetes-agent", agentBReference,
                "agent-hosted-processing,echo-observation,admission,durability");
        addAgent(properties, "python", pythonIdentity,
                "python-echo-participant", pythonReference, "echo-service");
        properties.setProperty("central.serviceEvidence.maximumAgeMillis", "10000");
        properties.setProperty("service.kybernetes.members", "central-a,central-b");
        properties.setProperty("service.kybernetes.observers", "central-a,central-b");
        properties.setProperty("service.echo-sync.members", "echo-sync-a");
        properties.setProperty("service.echo-sync.observers", agentAIdentity);
        properties.setProperty("service.echo-async.members", "echo-async-a");
        properties.setProperty("service.echo-async.observers", agentAIdentity);
        properties.setProperty("service.echo-persistence.members", "echo-persistence-a");
        properties.setProperty("service.echo-persistence.observers", agentAIdentity);
        properties.setProperty("service.audit-capture.members", "audit-capture-a,audit-capture-b");
        properties.setProperty("service.audit-capture.observers", agentAIdentity + "," + agentBIdentity);
        store(file, properties);
        return file;
    }

    static Path writeAgentConfiguration(Path file, String agentAlias, String nodeId,
                                        SoftwareComponentInstanceReference reference, String componentId,
                                        String capabilities, Path identityEvidenceFile,
                                        Path agentPassport, Path echoPassport, Path tlsTrustStore,
                                        Path tlsTrustPassword, Path themisSigningPublicKey,
                                        Path jgroupsKeyStore, Path jgroupsPassword,
                                        Ports ports, boolean echoPersistenceMember,
                                        UUID echoSenderId, Path echoSenderPrivateKey,
                                        UUID echoReceiverId, Path echoReceiverPublicKey,
                                        UUID senderAId, Path senderAPublicKey,
                                        UUID senderBId, Path senderBPublicKey,
                                        boolean receiverEnabled, Path echoReceiverPrivateKey,
                                        Path echoReceiverPassport,
                                        Path writerPassword, String echoJdbcUrl,
                                        Path commandFile, Path resultFile, Path readinessFile,
                                        String auditCaptureMemberId, Path auditAcknowledgementFile) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("agent.nodeId", nodeId);
        properties.setProperty("agent.componentId", componentId);
        properties.setProperty("agent.componentReference", reference.toCanonicalString());
        properties.setProperty("agent.capabilities", capabilities);
        properties.setProperty("agent.deploymentScope", "harmonia-live-test");
        properties.setProperty("agent.mesh.clusterName", CP_CLUSTER);
        properties.setProperty("agent.centralEngineIds", "central-a,central-b");
        properties.setProperty("agent.central.central-a.httpsBaseUri",
                "https://localhost:" + ports.get("central-a-https"));
        properties.setProperty("agent.central.central-a.meshAddress", address("127.0.0.1", ports.get("central-a-mesh")));
        properties.setProperty("agent.central.central-b.httpsBaseUri",
                "https://localhost:" + ports.get("central-b-https"));
        properties.setProperty("agent.central.central-b.meshAddress", address("127.0.0.1", ports.get("central-b-mesh")));
        setTransport(properties, "agent.mesh.transport", ports.get(agentAlias + "-mesh"),
                List.of(ports.get("central-a-mesh"), ports.get("central-b-mesh")),
                List.of(ports.get("central-a-mesh"), ports.get("central-b-mesh"), ports.get("agent-a-mesh"),
                        ports.get("agent-b-mesh")), jgroupsKeyStore, jgroupsPassword);
        properties.setProperty("themis.clusterName", THEMIS_CLUSTER);
        properties.setProperty("themis.satelliteNodeId", nodeId + "-satellite");
        properties.setProperty("themis.identityEvidenceFile", identityEvidenceFile.toString());
        properties.setProperty("themis.trustedCentralIds", "themis-a,themis-b");
        properties.setProperty("themis.disconnectedOperationBoundMillis", "3000");
        properties.setProperty("themis.heartbeatMaximumAgeMillis", "8000");
        properties.setProperty("themis.heartbeatMaximumFutureSkewMillis", "1000");
        properties.setProperty("themis.pollingIntervalMillis", "500");
        properties.setProperty("themis.maximumRequestAgeMillis", "15000");
        setTransport(properties, "themis.transport", ports.get(agentAlias + "-satellite"),
                List.of(ports.get("themis-a"), ports.get("themis-b")), ports.themisMembers(),
                jgroupsKeyStore, jgroupsPassword);
        properties.setProperty("themis.trust.central-live-key.publicKeyFile", themisSigningPublicKey.toString());
        properties.setProperty("https.trustStore", tlsTrustStore.toString());
        properties.setProperty("https.trustStoreType", "PKCS12");
        properties.setProperty("https.trustStorePasswordFile", tlsTrustPassword.toString());
        properties.setProperty("agent.passportFile", agentPassport.toString());
        properties.setProperty("agent.readinessFile", readinessFile.toString());
        properties.setProperty("agent.readinessMaximumAgeMillis", "5000");
        properties.setProperty("test.auditCaptureMemberId", auditCaptureMemberId);
        properties.setProperty("test.auditAcknowledgementFile", auditAcknowledgementFile.toString());
        if (echoPassport != null) {
            properties.setProperty("agent.echo.passportFile", echoPassport.toString());
        }
        properties.setProperty("agent.requestTimeoutMillis", "4000");
        properties.setProperty("agent.centralHeartbeatTimeoutMillis", "6000");
        properties.setProperty("agent.heartbeatIntervalMillis", "2000");
        properties.setProperty("agent.observationIntervalMillis", "2000");
        properties.setProperty("agent.observationLifetimeMillis", "4000");
        properties.setProperty("agent.permissionPollIntervalMillis", "500");
        properties.setProperty("agent.maximumGrantLifetimeMillis", "3000");
        if (agentAlias.equals("agent-a")) {
            properties.setProperty("agent.echo.synchronous-delivery.memberId", "echo-sync-a");
            properties.setProperty("agent.echo.asynchronous-admission.memberId", "echo-async-a");
            if (echoPersistenceMember) {
                properties.setProperty("agent.echo.persistence.memberId", "echo-persistence-a");
            }
        }
        properties.setProperty("agent.echo.evidenceQueueCapacity", "32");

        configureEcho(properties, agentAlias, ports, jgroupsKeyStore, jgroupsPassword,
                echoSenderId, echoSenderPrivateKey, echoReceiverId, echoReceiverPublicKey,
                senderAId, senderAPublicKey, senderBId, senderBPublicKey,
                receiverEnabled, echoReceiverPrivateKey, echoReceiverPassport, writerPassword, echoJdbcUrl,
                commandFile, resultFile);
        store(file, properties);
        return file;
    }

    private static void configureEcho(Properties properties, String agentAlias, Ports ports,
                                      Path jgroupsKeyStore, Path jgroupsPassword,
                                      UUID echoSenderId, Path echoSenderPrivateKey,
                                      UUID echoReceiverId, Path echoReceiverPublicKey,
                                      UUID senderAId, Path senderAPublicKey,
                                      UUID senderBId, Path senderBPublicKey,
                                      boolean receiverEnabled, Path echoReceiverPrivateKey,
                                      Path echoReceiverPassport,
                                      Path writerPassword, String echoJdbcUrl,
                                      Path commandFile, Path resultFile) throws IOException {
        properties.setProperty("echo.sender.nodeId", echoSenderId.toString());
        properties.setProperty("echo.sender.privateKeyFile", echoSenderPrivateKey.toString());
        properties.setProperty("echo.centralIds", echoReceiverId.toString());
        properties.setProperty("echo.central." + echoReceiverId + ".publicKeyFile", echoReceiverPublicKey.toString());
        properties.setProperty("echo.satellite." + senderAId + ".publicKeyFile", senderAPublicKey.toString());
        properties.setProperty("echo.satellite." + senderBId + ".publicKeyFile", senderBPublicKey.toString());
        int syncSenderPort = ports.get(agentAlias.equals("agent-a") ? "echo-a-sync-sender" : "echo-b-sync-sender");
        int asyncSenderPort = ports.get(agentAlias.equals("agent-a") ? "echo-a-async-sender" : "echo-b-async-sender");
        setTransport(properties, "echo.sender.synchronous.transport", syncSenderPort,
                ports.echoSyncInitialHosts(), ports.echoSyncAllowedHosts(), jgroupsKeyStore, jgroupsPassword);
        setTransport(properties, "echo.sender.asynchronous.transport", asyncSenderPort,
                ports.echoAsyncInitialHosts(), ports.echoAsyncAllowedHosts(), jgroupsKeyStore, jgroupsPassword);
        properties.setProperty("echo.sender.synchronous.clusterName", ECHO_SYNC_CLUSTER);
        properties.setProperty("echo.sender.asynchronous.clusterName", ECHO_ASYNC_CLUSTER);
        properties.setProperty("test.echo.receiverEnabled", Boolean.toString(receiverEnabled));
        properties.setProperty("test.commandFile", commandFile.toString());
        properties.setProperty("test.resultFile", resultFile.toString());
        properties.setProperty("test.workResultFile", resultFile.resolveSibling(resultFile.getFileName() + ".work").toString());
        if (receiverEnabled) {
            properties.setProperty("echo.receiver.nodeId", echoReceiverId.toString());
            properties.setProperty("echo.receiver.privateKeyFile", echoReceiverPrivateKey.toString());
            properties.setProperty("echo.receiver.passportFile", echoReceiverPassport.toString());
            setTransport(properties, "echo.receiver.synchronous.transport",
                    ports.get("echo-a-sync-receiver"), ports.echoSyncInitialHosts(), ports.echoSyncAllowedHosts(),
                    jgroupsKeyStore, jgroupsPassword);
            setTransport(properties, "echo.receiver.asynchronous.transport",
                    ports.get("echo-a-async-receiver"), ports.echoAsyncInitialHosts(), ports.echoAsyncAllowedHosts(),
                    jgroupsKeyStore, jgroupsPassword);
            properties.setProperty("echo.receiver.synchronous.clusterName", ECHO_SYNC_CLUSTER);
            properties.setProperty("echo.receiver.asynchronous.clusterName", ECHO_ASYNC_CLUSTER);
            properties.setProperty("echo.persistence.jdbcUrl", echoJdbcUrl);
            properties.setProperty("echo.persistence.username", KybernetesDistributedTestSupport.ECHO_WRITER);
            properties.setProperty("echo.persistence.passwordFile", writerPassword.toString());
        }
    }

    private static void addPostgresMember(Properties properties, String memberId, String jdbcUrl,
                                          String serverAddress, Path password) {
        String prefix = "postgres.member." + memberId + ".";
        properties.setProperty(prefix + "jdbcUrl", jdbcUrl);
        properties.setProperty(prefix + "username", CentralProcessHaSupport.DB_USER);
        properties.setProperty(prefix + "passwordFile", password.toString());
        properties.setProperty(prefix + "serverAddress", serverAddress);
    }

    private static void addAgent(Properties properties, String alias, String identityId, String componentId,
                                 SoftwareComponentInstanceReference reference, String capabilities) {
        String prefix = "agent.identity." + alias + ".";
        properties.setProperty(prefix + "identityId", identityId);
        properties.setProperty(prefix + "componentId", componentId);
        properties.setProperty(prefix + "instance.1", reference.toCanonicalString());
        properties.setProperty(prefix + "capabilities", capabilities);
    }

    private static void setTransport(Properties properties, String prefix, int bindPort,
                                     List<Integer> seedPorts, List<Integer> allowedPorts,
                                     Path keyStore, Path passwordFile) {
        properties.setProperty(prefix + ".bindAddress", "127.0.0.1");
        properties.setProperty(prefix + ".bindPort", Integer.toString(bindPort));
        properties.setProperty(prefix + ".initialHosts", seedPorts.stream()
                .map(port -> "127.0.0.1[" + port + "]").collect(java.util.stream.Collectors.joining(",")));
        properties.setProperty(prefix + ".allowedMemberHosts", allowedPorts.stream()
                .map(port -> "127.0.0.1/" + port).collect(java.util.stream.Collectors.joining(",")));
        properties.setProperty(prefix + ".keyStore", keyStore.toString());
        properties.setProperty(prefix + ".keyStoreType", "JCEKS");
        properties.setProperty(prefix + ".passwordFile", passwordFile.toString());
        properties.setProperty(prefix + ".keyAlias", "themis-test");
    }

    private static String address(String host, int port) {
        return host + "/" + port;
    }

    private static Properties load(Path file) throws IOException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        }
        return properties;
    }

    private static void store(Path file, Properties properties) throws IOException {
        try (var writer = Files.newBufferedWriter(file)) {
            properties.store(writer, "Kybernetes distributed process test");
        }
        Files.setPosixFilePermissions(file, java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
    }

    record Ports(Map<String, Integer> values) {
        int get(String name) {
            Integer value = values.get(name);
            if (value == null) {
                throw new IllegalArgumentException("test port is not allocated");
            }
            return value;
        }

        List<Integer> themisCentres() {
            return List.of(get("themis-a"), get("themis-b"));
        }

        List<Integer> themisMembers() {
            List<Integer> members = new ArrayList<>(themisCentres());
            for (String key : values.keySet()) {
                if (key.startsWith("themis-manager") || key.startsWith("central-a-themis-")
                        || key.startsWith("central-b-themis-") || key.endsWith("-satellite")) {
                    members.add(get(key));
                }
            }
            return List.copyOf(members);
        }

        List<Integer> echoSyncInitialHosts() {
            return List.of(get("echo-a-sync-receiver"), get("echo-a-sync-sender"), get("echo-b-sync-sender"));
        }

        List<Integer> echoAsyncInitialHosts() {
            return List.of(get("echo-a-async-receiver"), get("echo-a-async-sender"), get("echo-b-async-sender"));
        }

        List<Integer> echoSyncAllowedHosts() {
            return echoSyncInitialHosts();
        }

        List<Integer> echoAsyncAllowedHosts() {
            return echoAsyncInitialHosts();
        }
    }
}