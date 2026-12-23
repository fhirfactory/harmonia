/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.launch;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesEchoOperationalObserver;
import net.fhirfactory.harmonia.kybernetes.host.launch.KybernetesHostLaunchSupport;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostSatelliteSettings;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/** Validated deployment configuration for one independently launched Kybernetes Agent. */
public record KybernetesAgentConfiguration(String nodeId, String clusterName, Set<String> centralEngineIds,
                                           Map<String, String> centralIdsByAddress,
                                           List<CentralEndpoint> centralEndpoints,
                                           SoftwareComponentInstanceReference componentReference,
                                           String componentId, String themisClusterName,
                                           HostSatelliteSettings satelliteSettings,
                                           Map<String, Path> trustAnchorFiles,
                                           JGroupsTransportConfiguration themisTransport,
                                           JGroupsTransportConfiguration meshTransport,
                                           Path tlsTrustStore, String tlsTrustStoreType,
                                           Path tlsTrustStorePasswordFile, Path passportFile,
                                           Path readinessFile, Path echoPassportFile, Set<String> capabilities,
                                           Duration requestTimeout, Duration centralHeartbeatTimeout,
                                           Duration heartbeatInterval, Duration observationInterval,
                                           Duration observationLifetime, Duration permissionPollInterval,
                                           Duration maximumGrantLifetime, Duration readinessMaximumAge,
                                           String deploymentScope,
                                           Map<EchoOperationalPath,
                                                   KybernetesEchoOperationalObserver.EvidenceDescriptor>
                                                   echoEvidenceMappings,
                                           int echoEvidenceQueueCapacity) {
    private static final String IDENTIFIER = "[A-Za-z0-9][A-Za-z0-9._-]{0,127}";

    /** Validates endpoint correspondence, host identity, trust material and bounded Agent timing. */
    public KybernetesAgentConfiguration {
        requireIdentifier(nodeId, "nodeId");
        requireIdentifier(clusterName, "clusterName");
        centralEngineIds = Set.copyOf(Objects.requireNonNull(centralEngineIds, "centralEngineIds"));
        if (centralEngineIds.size() != 2 || centralEngineIds.stream().anyMatch(id -> !id.matches(IDENTIFIER))) {
            throw new IllegalArgumentException("exactly two valid CentralEngine identities are required");
        }
        centralIdsByAddress = Map.copyOf(Objects.requireNonNull(centralIdsByAddress, "centralIdsByAddress"));
        if (centralIdsByAddress.size() != 2 || !Set.copyOf(centralIdsByAddress.values()).equals(centralEngineIds)
                || centralIdsByAddress.keySet().stream().anyMatch(address -> !validJgroupsAddress(address))) {
            throw new IllegalArgumentException("each CentralEngine must have one explicit host/port JGroups address");
        }
        centralEndpoints = List.copyOf(Objects.requireNonNull(centralEndpoints, "centralEndpoints"));
        if (centralEndpoints.size() != 2
                || !centralEndpoints.stream().map(CentralEndpoint::centralId).collect(java.util.stream.Collectors.toSet())
                .equals(centralEngineIds)) {
            throw new IllegalArgumentException("each CentralEngine must have one HTTPS endpoint");
        }
        Objects.requireNonNull(componentReference, "componentReference");
        requireIdentifier(componentId, "componentId");
        requireIdentifier(themisClusterName, "themisClusterName");
        Objects.requireNonNull(satelliteSettings, "satelliteSettings");
        trustAnchorFiles = Map.copyOf(Objects.requireNonNull(trustAnchorFiles, "trustAnchorFiles"));
        if (trustAnchorFiles.isEmpty()) {
            throw new IllegalArgumentException("at least one deployment-provisioned Themis trust anchor is required");
        }
        Objects.requireNonNull(themisTransport, "themisTransport");
        Objects.requireNonNull(meshTransport, "meshTransport");
        if (transportAddress(themisTransport).equals(transportAddress(meshTransport))) {
            throw new IllegalArgumentException("Themis Satellite and CP-Mesh require distinct local JGroups sockets");
        }
        Objects.requireNonNull(tlsTrustStore, "tlsTrustStore");
        if (!tlsTrustStore.isAbsolute()) {
            throw new IllegalArgumentException("TLS trust store must be absolute");
        }
        if (!Set.of("JKS", "JCEKS", "PKCS12").contains(Objects.requireNonNull(tlsTrustStoreType,
                "tlsTrustStoreType"))) {
            throw new IllegalArgumentException("TLS trust-store type is unsupported");
        }
        requireAbsolute(tlsTrustStorePasswordFile, "tlsTrustStorePasswordFile");
        requireAbsolute(passportFile, "passportFile");
        requireAbsolute(readinessFile, "readinessFile");
        if (echoPassportFile != null && !echoPassportFile.isAbsolute()) {
            throw new IllegalArgumentException("echoPassportFile must be an absolute path");
        }
        capabilities = Set.copyOf(Objects.requireNonNull(capabilities, "capabilities"));
        if (capabilities.stream().anyMatch(value -> value == null
                || !value.matches("[a-z][A-Za-z0-9._-]{0,127}"))) {
            throw new IllegalArgumentException("component capabilities are malformed");
        }
        positive(requestTimeout, "requestTimeout");
        positive(centralHeartbeatTimeout, "centralHeartbeatTimeout");
        positive(heartbeatInterval, "heartbeatInterval");
        positive(observationInterval, "observationInterval");
        positive(observationLifetime, "observationLifetime");
        positive(permissionPollInterval, "permissionPollInterval");
        positive(maximumGrantLifetime, "maximumGrantLifetime");
        positive(readinessMaximumAge, "readinessMaximumAge");
        requireIdentifier(deploymentScope, "deploymentScope");
        echoEvidenceMappings = Map.copyOf(Objects.requireNonNull(echoEvidenceMappings, "echoEvidenceMappings"));
        if (echoEvidenceQueueCapacity < 1 || echoEvidenceQueueCapacity > 8_192) {
            throw new IllegalArgumentException("Echo evidence queue capacity is outside its supported bound");
        }
        if (!echoEvidenceMappings.isEmpty() && echoPassportFile == null) {
            throw new IllegalArgumentException("Echo evidence requires an independently provisioned Echo Passport");
        }
        if (observationLifetime.compareTo(heartbeatInterval.multipliedBy(2)) > 0) {
            throw new IllegalArgumentException("observation lifetime exceeds twice the heartbeat interval");
        }
    }

    /**
     * Loads and validates one UTF-8 properties file; every secret, endpoint and timing is explicit.
     *
     * @param file absolute properties-file path
     * @return validated deployment configuration
     * @throws IOException if a protected identity credential cannot be read
     * @throws IllegalArgumentException if required values or bounds are invalid
     */
    public static KybernetesAgentConfiguration load(Path file) throws IOException {
        Properties properties = KybernetesHostLaunchSupport.loadProperties(file);
        List<String> centralIds = KybernetesHostLaunchSupport.identifiers(properties, "agent.centralEngineIds");
        if (centralIds.size() != 2) {
            throw new IllegalArgumentException("exactly two active CentralEngine identities are required");
        }
        Set<String> centralIdSet = Set.copyOf(centralIds);
        Map<String, String> centralAddresses = new HashMap<>();
        List<CentralEndpoint> endpoints = new ArrayList<>();
        for (String centralId : centralIds) {
            String address = KybernetesHostLaunchSupport.required(properties,
                    "agent.central." + centralId + ".meshAddress");
            centralAddresses.put(address, centralId);
            endpoints.add(new CentralEndpoint(centralId, httpsBaseUri(properties,
                    "agent.central." + centralId + ".httpsBaseUri")));
        }

        String identityEvidence = KybernetesHostLaunchSupport.readProtectedText(
                KybernetesHostLaunchSupport.absolutePath(properties, "themis.identityEvidenceFile"));
        List<String> trustedThemisIds = KybernetesHostLaunchSupport.identifiers(properties,
                "themis.trustedCentralIds");
        HostSatelliteSettings satelliteSettings = new HostSatelliteSettings(
                KybernetesHostLaunchSupport.required(properties, "themis.satelliteNodeId"), identityEvidence,
                Set.copyOf(trustedThemisIds), millis(properties, "themis.disconnectedOperationBoundMillis"),
                millis(properties, "themis.heartbeatMaximumAgeMillis"),
                millis(properties, "themis.heartbeatMaximumFutureSkewMillis"),
                millis(properties, "themis.pollingIntervalMillis"),
                millis(properties, "themis.maximumRequestAgeMillis"));

        Map<String, Path> trustFiles = trustFiles(properties);
        Path trustStore = KybernetesHostLaunchSupport.absolutePath(properties, "https.trustStore");
        Path trustStorePassword = KybernetesHostLaunchSupport.absolutePath(properties, "https.trustStorePasswordFile");
        Path echoPassportFile = properties.containsKey("agent.echo.passportFile")
                ? KybernetesHostLaunchSupport.absolutePath(properties, "agent.echo.passportFile") : null;
        Set<String> capabilities = Set.copyOf(KybernetesHostLaunchSupport.identifiers(properties,
                "agent.capabilities"));
        String deploymentScope = KybernetesHostLaunchSupport.required(properties, "agent.deploymentScope");
        Map<EchoOperationalPath, KybernetesEchoOperationalObserver.EvidenceDescriptor> echoMappings =
                echoEvidenceMappings(properties);
        int echoQueueCapacity = echoQueueCapacity(properties);
        String referenceText = KybernetesHostLaunchSupport.required(properties, "agent.componentReference");
        SoftwareComponentInstanceReference reference = SoftwareComponentInstanceReference
                .fromCanonicalString(referenceText);

        return new KybernetesAgentConfiguration(
                KybernetesHostLaunchSupport.required(properties, "agent.nodeId"),
                KybernetesHostLaunchSupport.required(properties, "agent.mesh.clusterName"), centralIdSet,
                centralAddresses, endpoints, reference,
                KybernetesHostLaunchSupport.required(properties, "agent.componentId"),
                KybernetesHostLaunchSupport.required(properties, "themis.clusterName"), satelliteSettings,
                trustFiles,
                KybernetesHostLaunchSupport.transport(properties, "themis.transport"),
                KybernetesHostLaunchSupport.transport(properties, "agent.mesh.transport"),
                trustStore, KybernetesHostLaunchSupport.required(properties, "https.trustStoreType"),
                trustStorePassword,
                KybernetesHostLaunchSupport.absolutePath(properties, "agent.passportFile"),
                KybernetesHostLaunchSupport.absolutePath(properties, "agent.readinessFile"), echoPassportFile,
                capabilities,
                millis(properties, "agent.requestTimeoutMillis"),
                millis(properties, "agent.centralHeartbeatTimeoutMillis"),
                millis(properties, "agent.heartbeatIntervalMillis"),
                millis(properties, "agent.observationIntervalMillis"),
                millis(properties, "agent.observationLifetimeMillis"),
                millis(properties, "agent.permissionPollIntervalMillis"),
                millis(properties, "agent.maximumGrantLifetimeMillis"),
                millis(properties, "agent.readinessMaximumAgeMillis"),
                deploymentScope, echoMappings,
                echoQueueCapacity);
    }

    /** Returns a safe, redacted operational identity summary. */
    @Override
    public String toString() {
        return "KybernetesAgentConfiguration[nodeId=" + nodeId + ", componentId=" + componentId
                + ", centralEngineIds=" + centralEngineIds + ", satelliteNode=" + satelliteSettings.satelliteNodeId()
                + ", secrets=<redacted>]";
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

    private static Map<EchoOperationalPath, KybernetesEchoOperationalObserver.EvidenceDescriptor>
    echoEvidenceMappings(Properties properties) {
        Map<EchoOperationalPath, KybernetesEchoOperationalObserver.EvidenceDescriptor> mappings = new HashMap<>();
        for (EchoOperationalPath path : EchoOperationalPath.values()) {
            String pathId = path.name().toLowerCase(Locale.ROOT).replace('_', '-');
            String prefix = "agent.echo." + pathId + ".";
            String memberId = properties.getProperty(prefix + "memberId");
            if (properties.containsKey(prefix + "serviceId")) {
                throw new IllegalArgumentException(prefix + "serviceId is derived from the governed Echo path");
            }
            if (memberId == null) {
                continue;
            }
            if (path == EchoOperationalPath.VIEWER_ADVISORY) {
                throw new IllegalArgumentException(prefix + " is advisory and not an essential-service mapping");
            }
            if (!memberId.strip().matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")) {
                throw new IllegalArgumentException(prefix + "memberId is malformed");
            }
            mappings.put(path, new KybernetesEchoOperationalObserver.EvidenceDescriptor(
                    KybernetesEchoOperationalObserver.serviceIdFor(path), memberId.strip(),
                    KybernetesEchoOperationalObserver.evidenceTypeFor(path)));
        }
        return Map.copyOf(mappings);
    }

    private static int echoQueueCapacity(Properties properties) {
        String configured = properties.getProperty("agent.echo.evidenceQueueCapacity", "256").strip();
        try {
            int capacity = Integer.parseInt(configured);
            if (capacity < 1 || capacity > 8_192) {
                throw new IllegalArgumentException("agent.echo.evidenceQueueCapacity is outside its supported bound");
            }
            return capacity;
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException("agent.echo.evidenceQueueCapacity must be an integer", invalid);
        }
    }

    private static URI httpsBaseUri(Properties properties, String key) {
        URI uri = URI.create(KybernetesHostLaunchSupport.required(properties, key));
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null
                || !(uri.getPath() == null || uri.getPath().isEmpty() || uri.getPath().equals("/"))) {
            throw new IllegalArgumentException(key + " must be a root HTTPS base URI");
        }
        return uri;
    }

    private static Duration millis(Properties properties, String key) {
        return KybernetesHostLaunchSupport.positiveMillis(properties, key, Duration.ofDays(1).toMillis());
    }

    private static void requireIdentifier(String value, String name) {
        if (value == null || !value.matches(IDENTIFIER)) {
            throw new IllegalArgumentException(name + " is malformed");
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

    private static boolean validJgroupsAddress(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        int separator = value.lastIndexOf('/');
        if (separator <= 0 || separator == value.length() - 1
                || value.substring(0, separator).chars().anyMatch(Character::isWhitespace)) {
            return false;
        }
        try {
            int port = Integer.parseInt(value.substring(separator + 1));
            return port > 0 && port <= 65535;
        } catch (NumberFormatException invalid) {
            return false;
        }
    }

    /** One HTTPS listener identified by the Central node expected to answer it. */
    public record CentralEndpoint(String centralId, URI httpsBaseUri) {
        /** Validates the endpoint identity and prohibits cleartext or non-root addresses. */
        public CentralEndpoint {
            requireIdentifier(centralId, "centralId");
            Objects.requireNonNull(httpsBaseUri, "httpsBaseUri");
            if (!"https".equalsIgnoreCase(httpsBaseUri.getScheme()) || httpsBaseUri.getHost() == null
                    || httpsBaseUri.getUserInfo() != null || httpsBaseUri.getQuery() != null
                    || httpsBaseUri.getFragment() != null
                    || !(httpsBaseUri.getPath() == null || httpsBaseUri.getPath().isEmpty()
                    || httpsBaseUri.getPath().equals("/"))) {
                throw new IllegalArgumentException("Central endpoint must be a root HTTPS URI without credentials");
            }
        }
    }
}