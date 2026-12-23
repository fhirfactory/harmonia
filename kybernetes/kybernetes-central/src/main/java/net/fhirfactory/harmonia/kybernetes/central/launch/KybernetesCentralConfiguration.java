/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.launch;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.central.CentralEngineSettings;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.host.launch.KybernetesHostLaunchSupport;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostSatelliteSettings;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/** Complete, validated process configuration for an active/active Kybernetes CentralEngine member. */
public record KybernetesCentralConfiguration(CentralEngineSettings engineSettings,
                                             Path httpsKeyStore, String httpsKeyStoreType,
                                             Path httpsKeyStorePasswordFile,
                                             DatabaseEndpoint writerDatabase,
                                             Map<String, PostgresMember> postgresMembers,
                                             JGroupsTransportConfiguration meshTransport,
                                             String themisManagementClusterName,
                                             Set<String> themisCentralIds,
                                             Map<String, ThemisManagementMember> themisManagementMembers,
                                             Path centralPassportFile,
                                             HostSatelliteSettings satelliteSettings,
                                             Map<String, Path> trustAnchorFiles,
                                             JGroupsTransportConfiguration satelliteTransport,
                                             String deploymentScope,
                                             Map<String, AgentProvisioning> agentProvisioning,
                                             Map<String, Set<String>> expectedServiceMembers,
                                             Map<String, Set<String>> trustedServiceObservers,
                                             Duration maximumServiceEvidenceAge) {
    private static final String IDENTIFIER = "[A-Za-z0-9][A-Za-z0-9._-]{0,127}";
    private static final String IDENTITY = "[A-Za-z0-9][A-Za-z0-9._:@|/-]{0,255}";

    /** Validates the exact active/active deployment topology and immutable configuration collections. */
    public KybernetesCentralConfiguration {
        Objects.requireNonNull(engineSettings, "engineSettings");
        requireAbsolute(httpsKeyStore, "httpsKeyStore");
        requireStoreType(httpsKeyStoreType, "httpsKeyStoreType");
        requireAbsolute(httpsKeyStorePasswordFile, "httpsKeyStorePasswordFile");
        Objects.requireNonNull(writerDatabase, "writerDatabase");
        postgresMembers = Map.copyOf(Objects.requireNonNull(postgresMembers, "postgresMembers"));
        if (postgresMembers.size() != 2 || !postgresMembers.keySet().equals(engineSettings.postgresMemberIds())) {
            throw new IllegalArgumentException("exactly the configured PostgreSQL HA pair is required");
        }
        if (postgresMembers.values().stream().map(PostgresMember::serverAddress).distinct().count() != 2) {
            throw new IllegalArgumentException("PostgreSQL HA members must have distinct server addresses");
        }
        Objects.requireNonNull(meshTransport, "meshTransport");
        requireIdentifier(themisManagementClusterName, "themisManagementClusterName");
        themisCentralIds = Set.copyOf(Objects.requireNonNull(themisCentralIds, "themisCentralIds"));
        themisManagementMembers = Map.copyOf(Objects.requireNonNull(themisManagementMembers,
                "themisManagementMembers"));
        if (themisCentralIds.isEmpty() || !themisManagementMembers.keySet().equals(themisCentralIds)) {
            throw new IllegalArgumentException("each configured Themis Central requires a management member");
        }
        if (themisManagementMembers.values().stream().map(ThemisManagementMember::managementMemberId)
                .distinct().count() != themisManagementMembers.size()
                || themisManagementMembers.values().stream().map(member -> transportAddress(member.transport()))
                .distinct().count() != themisManagementMembers.size()) {
            throw new IllegalArgumentException("Themis readiness channels require distinct member IDs and sockets");
        }
        requireAbsolute(centralPassportFile, "centralPassportFile");
        Objects.requireNonNull(satelliteSettings, "satelliteSettings");
        if (!satelliteSettings.trustedCentralNodeIds().equals(themisCentralIds)) {
            throw new IllegalArgumentException("Themis readiness targets and Satellite trust set must match");
        }
        trustAnchorFiles = Map.copyOf(Objects.requireNonNull(trustAnchorFiles, "trustAnchorFiles"));
        if (trustAnchorFiles.isEmpty()) {
            throw new IllegalArgumentException("at least one deployment-provisioned Themis trust anchor is required");
        }
        Objects.requireNonNull(satelliteTransport, "satelliteTransport");
        Set<String> localJgroupsSockets = new HashSet<>(Set.of(transportAddress(meshTransport),
                transportAddress(satelliteTransport)));
        themisManagementMembers.values().forEach(member -> localJgroupsSockets.add(
                transportAddress(member.transport())));
        if (localJgroupsSockets.size() != themisManagementMembers.size() + 2) {
            throw new IllegalArgumentException("CP-Mesh, Satellite and Themis readiness channels require distinct sockets");
        }
        requireIdentifier(deploymentScope, "deploymentScope");
        agentProvisioning = Map.copyOf(Objects.requireNonNull(agentProvisioning, "agentProvisioning"));
        if (agentProvisioning.isEmpty()) {
            throw new IllegalArgumentException("at least one deployment-provisioned Agent identity is required");
        }
        expectedServiceMembers = copyServiceSets(expectedServiceMembers, "expectedServiceMembers");
        trustedServiceObservers = copyServiceSets(trustedServiceObservers, "trustedServiceObservers");
        Set<String> configuredObservers = new HashSet<>(agentProvisioning.keySet());
        configuredObservers.addAll(engineSettings.centralEngineIds());
        if (!expectedServiceMembers.keySet().equals(EssentialServiceAssessor.REQUIRED_SERVICE_IDS)
                || !trustedServiceObservers.keySet().equals(EssentialServiceAssessor.REQUIRED_SERVICE_IDS)
                || trustedServiceObservers.values().stream().flatMap(Set::stream)
                .anyMatch(identity -> !configuredObservers.contains(identity))) {
            throw new IllegalArgumentException("essential service members and trusted Agent observers are incomplete");
        }
        positive(maximumServiceEvidenceAge, "maximumServiceEvidenceAge");
    }

    /**
     * Loads process settings from a UTF-8 properties file and rejects absent HA, trust, Agent or service mappings.
     *
     * @param file absolute deployment configuration path
     * @return validated process configuration
     * @throws IOException if a protected host Satellite identity cannot be read
     * @throws IllegalArgumentException if the deployment topology or any required value is malformed
     */
    public static KybernetesCentralConfiguration load(Path file) throws IOException {
        Properties properties = KybernetesHostLaunchSupport.loadProperties(file);
        Set<String> centralIds = Set.copyOf(KybernetesHostLaunchSupport.identifiers(properties,
                "central.engineIds"));
        if (centralIds.size() != 2) {
            throw new IllegalArgumentException("exactly two active CentralEngine identities are required");
        }
        Map<String, String> centralAddresses = new HashMap<>();
        for (String id : centralIds) {
            centralAddresses.put(KybernetesHostLaunchSupport.required(properties,
                    "central.engine." + id + ".meshAddress"), id);
        }
        Set<String> postgresIds = Set.copyOf(KybernetesHostLaunchSupport.identifiers(properties,
                "postgres.memberIds"));
        if (postgresIds.size() != 2) {
            throw new IllegalArgumentException("exactly two PostgreSQL HA member identities are required");
        }
        Map<String, PostgresMember> postgresMembers = new HashMap<>();
        for (String id : postgresIds) {
            String prefix = "postgres.member." + id + ".";
            String address = KybernetesHostLaunchSupport.required(properties, prefix + "serverAddress");
            postgresMembers.put(id, new PostgresMember(id, jdbcUrl(properties, prefix + "jdbcUrl"),
                    KybernetesHostLaunchSupport.required(properties, prefix + "username"),
                    KybernetesHostLaunchSupport.absolutePath(properties, prefix + "passwordFile"), address));
        }

        CentralEngineSettings engineSettings = new CentralEngineSettings(
                KybernetesHostLaunchSupport.required(properties, "central.nodeId"),
                KybernetesHostLaunchSupport.required(properties, "central.mesh.clusterName"),
                new InetSocketAddress(KybernetesHostLaunchSupport.required(properties,
                        "central.https.bindAddress"), integer(properties, "central.https.port")),
                centralIds,
                millis(properties, "central.heartbeatLeaseMillis"),
                millis(properties, "central.maximumObservationLifetimeMillis"),
                millis(properties, "central.maximumClockSkewMillis"),
                millis(properties, "central.authorityLeaseMillis"),
                millis(properties, "central.grantLifetimeMillis"),
                millis(properties, "central.startupGracePeriodMillis"),
                millis(properties, "central.reconciliationIntervalMillis"),
                KybernetesHostLaunchSupport.required(properties, "central.solutionName"),
                postgresIds,
                millis(properties, "central.postgresProbeIntervalMillis"),
                millis(properties, "central.postgresProbeLifetimeMillis"), centralAddresses);

        String identityEvidence = KybernetesHostLaunchSupport.readProtectedText(
                KybernetesHostLaunchSupport.absolutePath(properties, "themis.satellite.identityEvidenceFile"));
        Set<String> themisIds = Set.copyOf(KybernetesHostLaunchSupport.identifiers(properties,
                "themis.centralIds"));
        HostSatelliteSettings satelliteSettings = new HostSatelliteSettings(
                KybernetesHostLaunchSupport.required(properties, "themis.satellite.nodeId"), identityEvidence,
                Set.copyOf(KybernetesHostLaunchSupport.identifiers(properties,
                        "themis.satellite.trustedCentralIds")),
                millis(properties, "themis.satellite.disconnectedOperationBoundMillis"),
                millis(properties, "themis.satellite.heartbeatMaximumAgeMillis"),
                millis(properties, "themis.satellite.heartbeatMaximumFutureSkewMillis"),
                millis(properties, "themis.satellite.pollingIntervalMillis"),
                millis(properties, "themis.satellite.maximumRequestAgeMillis"));

        Map<String, ThemisManagementMember> managementMembers = new HashMap<>();
        Duration managementTimeout = millis(properties, "themis.management.requestTimeoutMillis");
        for (String id : themisIds) {
            String prefix = "themis.central." + id + ".";
            managementMembers.put(id, new ThemisManagementMember(
                    KybernetesHostLaunchSupport.required(properties, prefix + "managementMemberId"),
                    KybernetesHostLaunchSupport.transport(properties, prefix + "management.transport"),
                    managementTimeout));
        }

        Map<String, AgentProvisioning> agents = agentProvisioning(properties);
        Map<String, Set<String>> expectedMembers = serviceSets(properties, "members");
        Map<String, Set<String>> trustedObservers = serviceSets(properties, "observers");
        return new KybernetesCentralConfiguration(engineSettings,
                KybernetesHostLaunchSupport.absolutePath(properties, "central.https.keyStore"),
                KybernetesHostLaunchSupport.required(properties, "central.https.keyStoreType"),
                KybernetesHostLaunchSupport.absolutePath(properties, "central.https.keyStorePasswordFile"),
                new DatabaseEndpoint(jdbcUrl(properties, "postgres.writer.jdbcUrl"),
                        KybernetesHostLaunchSupport.required(properties, "postgres.writer.username"),
                        KybernetesHostLaunchSupport.absolutePath(properties, "postgres.writer.passwordFile")),
                postgresMembers,
                KybernetesHostLaunchSupport.transport(properties, "central.mesh.transport"),
                KybernetesHostLaunchSupport.required(properties, "themis.management.clusterName"), themisIds,
                managementMembers,
                KybernetesHostLaunchSupport.absolutePath(properties, "themis.central.passportFile"),
                satelliteSettings,
                trustFiles(properties),
                KybernetesHostLaunchSupport.transport(properties, "themis.satellite.transport"),
                KybernetesHostLaunchSupport.required(properties, "central.deploymentScope"), agents,
                expectedMembers, trustedObservers,
                millis(properties, "central.serviceEvidence.maximumAgeMillis"));
    }

    /** Returns the exact PostgreSQL member-to-server-address map required by direct HA probes. */
    public Map<String, String> postgresMemberAddresses() {
        Map<String, String> addresses = new HashMap<>();
        postgresMembers.values().forEach(member -> addresses.put(member.serverAddress(), member.memberId()));
        return Map.copyOf(addresses);
    }

    /** Returns deployment identity bindings used after successful Themis authorisation. */
    public Map<String, Set<SoftwareComponentInstanceReference>> agentIdentityBindings() {
        Map<String, Set<SoftwareComponentInstanceReference>> bindings = new HashMap<>();
        agentProvisioning.forEach((identity, agent) -> bindings.put(identity, agent.instances()));
        return Map.copyOf(bindings);
    }

    /** Redacts key-store passwords, database credentials and Themis identity evidence from diagnostics. */
    @Override
    public String toString() {
        return "KybernetesCentralConfiguration[node=" + engineSettings.nodeId() + ", centralIds="
                + engineSettings.centralEngineIds() + ", postgresMembers=" + engineSettings.postgresMemberIds()
                + ", themisCentralIds=" + themisCentralIds + ", secrets=<redacted>]";
    }

    private static Map<String, AgentProvisioning> agentProvisioning(Properties properties) {
        String prefix = "agent.identity.";
        String componentSuffix = ".componentId";
        Map<String, AgentProvisioning> agents = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            if (!key.startsWith(prefix) || !key.endsWith(componentSuffix)) {
                continue;
            }
            String alias = key.substring(prefix.length(), key.length() - componentSuffix.length());
            if (!alias.matches(IDENTIFIER)) {
                throw new IllegalArgumentException("Agent provisioning alias is malformed");
            }
            String agentPrefix = prefix + alias + ".";
            String identity = KybernetesHostLaunchSupport.required(properties, agentPrefix + "identityId");
            if (!identity.matches(IDENTITY)) {
                throw new IllegalArgumentException("Agent Themis identity ID is malformed");
            }
            String instancePrefix = agentPrefix + "instance.";
            List<String> instanceKeys = properties.stringPropertyNames().stream()
                    .filter(candidate -> candidate.startsWith(instancePrefix))
                    .sorted().toList();
            if (instanceKeys.isEmpty()) {
                throw new IllegalArgumentException("each Agent identity requires at least one instance reference");
            }
            Set<SoftwareComponentInstanceReference> instances = new HashSet<>();
            for (String instanceKey : instanceKeys) {
                String index = instanceKey.substring(instancePrefix.length());
                if (!index.matches("[1-9][0-9]{0,2}")) {
                    throw new IllegalArgumentException("Agent instance property index is malformed");
                }
                instances.add(SoftwareComponentInstanceReference.fromCanonicalString(
                        KybernetesHostLaunchSupport.required(properties, instanceKey)));
            }
            Set<String> capabilities = Set.copyOf(KybernetesHostLaunchSupport.identifiers(properties,
                    agentPrefix + "capabilities"));
            if (agents.put(identity, new AgentProvisioning(
                    KybernetesHostLaunchSupport.required(properties, key), instances, capabilities)) != null) {
                throw new IllegalArgumentException("Agent Themis identity ID is bound more than once");
            }
        }
        if (agents.isEmpty()) {
            throw new IllegalArgumentException("at least one agent.identity.<alias>.componentId binding is required");
        }
        return Map.copyOf(agents);
    }

    private static Map<String, Set<String>> serviceSets(Properties properties, String memberOrObserver) {
        Map<String, Set<String>> values = new HashMap<>();
        for (String service : EssentialServiceAssessor.REQUIRED_SERVICE_IDS) {
            String key = "service." + service + "." + memberOrObserver;
            values.put(service, Set.copyOf(memberOrObserver.equals("observers")
                    ? identityIds(properties, key) : KybernetesHostLaunchSupport.identifiers(properties, key)));
        }
        return Map.copyOf(values);
    }

    private static List<String> identityIds(Properties properties, String key) {
        List<String> identities = java.util.Arrays.stream(KybernetesHostLaunchSupport.required(properties, key)
                .split(",", -1)).map(String::strip).toList();
        if (identities.isEmpty() || identities.stream().anyMatch(identity -> !identity.matches(IDENTITY))
                || identities.stream().distinct().count() != identities.size()) {
            throw new IllegalArgumentException(key + " must contain unique provisioned Themis identity IDs");
        }
        return identities;
    }

    private static Map<String, Path> trustFiles(Properties properties) {
        String prefix = "themis.trust.";
        String suffix = ".publicKeyFile";
        Map<String, Path> files = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            if (key.startsWith(prefix) && key.endsWith(suffix)) {
                String keyId = key.substring(prefix.length(), key.length() - suffix.length());
                if (!keyId.matches(IDENTIFIER)) {
                    throw new IllegalArgumentException("Themis trust-anchor key ID is malformed");
                }
                files.put(keyId, KybernetesHostLaunchSupport.absolutePath(properties, key));
            }
        }
        if (files.isEmpty()) {
            throw new IllegalArgumentException("at least one themis.trust.<keyId>.publicKeyFile is required");
        }
        return Map.copyOf(files);
    }

    private static String jdbcUrl(Properties properties, String key) {
        return validateJdbcUrl(KybernetesHostLaunchSupport.required(properties, key), key);
    }

    private static String validateJdbcUrl(String value, String key) {
        if (!value.startsWith("jdbc:postgresql://")) {
            throw new IllegalArgumentException(key + " must be a PostgreSQL JDBC URL");
        }
        URI uri = URI.create(value.substring("jdbc:".length()));
        if (uri.getHost() == null || uri.getUserInfo() != null || uri.getPath() == null || uri.getPath().length() < 2
                || uri.getQuery() != null && uri.getQuery().matches("(?i).*(^|&)(user|password)=.*")) {
            throw new IllegalArgumentException(key + " must not embed database credentials");
        }
        return value;
    }

    private static Duration millis(Properties properties, String key) {
        return KybernetesHostLaunchSupport.positiveMillis(properties, key, Duration.ofDays(1).toMillis());
    }

    private static int integer(Properties properties, String key) {
        try {
            return Integer.parseInt(KybernetesHostLaunchSupport.required(properties, key));
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException(key + " must be an integer", invalid);
        }
    }

    private static void requireIdentifier(String value, String name) {
        if (value == null || !value.matches(IDENTIFIER)) {
            throw new IllegalArgumentException(name + " is malformed");
        }
    }

    private static void requireStoreType(String value, String name) {
        if (!Set.of("JKS", "JCEKS", "PKCS12").contains(Objects.requireNonNull(value, name))) {
            throw new IllegalArgumentException(name + " is unsupported");
        }
    }

    private static void requireAbsolute(Path path, String name) {
        if (path == null || !path.isAbsolute()) {
            throw new IllegalArgumentException(name + " must be an absolute path");
        }
    }

    private static void positive(Duration duration, String name) {
        Objects.requireNonNull(duration, name);
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
    }

    private static String transportAddress(JGroupsTransportConfiguration configuration) {
        return configuration.bindAddress() + ":" + configuration.bindPort();
    }

    private static Map<String, Set<String>> copyServiceSets(Map<String, Set<String>> source, String name) {
        Objects.requireNonNull(source, name);
        Map<String, Set<String>> result = new HashMap<>();
        source.forEach((service, members) -> result.put(Objects.requireNonNull(service, "service"),
                Set.copyOf(Objects.requireNonNull(members, "members"))));
        return Map.copyOf(result);
    }

    /** One independently probed PostgreSQL member and its exact observed server address. */
    public record PostgresMember(String memberId, String jdbcUrl, String username, Path passwordFile,
                                 String serverAddress) {
        /** Validates the member's identity and secret-free direct connection endpoint. */
        public PostgresMember {
            requireIdentifier(memberId, "memberId");
            jdbcUrl = validateJdbcUrl(Objects.requireNonNull(jdbcUrl, "jdbcUrl"), "postgres member jdbcUrl");
            requireUsername(username, "member username");
            requireAbsolute(passwordFile, "passwordFile");
            if (serverAddress == null || serverAddress.isBlank()
                    || serverAddress.chars().anyMatch(Character::isWhitespace)) {
                throw new IllegalArgumentException("serverAddress is malformed");
            }
        }
    }

    /** Writer endpoint routed through the deployment's PostgreSQL HA authority. */
    public record DatabaseEndpoint(String jdbcUrl, String username, Path passwordFile) {
        /** Validates a secret-free PostgreSQL writer URL and protected password-file location. */
        public DatabaseEndpoint {
            jdbcUrl = validateJdbcUrl(Objects.requireNonNull(jdbcUrl, "jdbcUrl"), "writer jdbcUrl");
            requireUsername(username, "writer username");
            requireAbsolute(passwordFile, "passwordFile");
        }
    }

    /** Themis management channel and target-specific readiness request identity. */
    public record ThemisManagementMember(String managementMemberId,
                                         JGroupsTransportConfiguration transport,
                                         Duration requestTimeout) {
        /** Validates the independent channel, member name and bounded request interval. */
        public ThemisManagementMember {
            requireIdentifier(managementMemberId, "managementMemberId");
            Objects.requireNonNull(transport, "transport");
            positive(requestTimeout, "requestTimeout");
        }
    }

    /** Exact deployment declaration bound to one Themis identity. */
    public record AgentProvisioning(String componentId, Set<SoftwareComponentInstanceReference> instances,
                                    Set<String> capabilities) {
        /** Copies and validates declared component identity, instances and source-qualified capabilities. */
        public AgentProvisioning {
            requireIdentifier(componentId, "componentId");
            instances = Set.copyOf(Objects.requireNonNull(instances, "instances"));
            capabilities = Set.copyOf(Objects.requireNonNull(capabilities, "capabilities"));
            if (instances.isEmpty() || capabilities.isEmpty()
                    || capabilities.stream().anyMatch(capability -> !capability.matches(
                    "[a-z][A-Za-z0-9._-]{0,127}"))) {
                throw new IllegalArgumentException("Agent provisioning is incomplete");
            }
        }
    }

    private static void requireUsername(String username, String name) {
        if (username == null || username.isBlank() || username.length() > 128
                || username.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException(name + " is malformed");
        }
    }
}