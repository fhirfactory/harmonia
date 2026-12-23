/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.central.transport.CentralDomainChannelConfiguration;
import net.fhirfactory.harmonia.themis.central.launch.CentralConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/** Validated file-backed deployment configuration for an existing Echo Central process. */
public record LogCentralConfiguration(Path sourceFile, UUID centralNodeId, String jdbcUrl, String jdbcUser,
        Path jdbcPasswordFile, int persistenceCapacity, int persistenceBatchSize, int persistenceWriters,
        Duration persistenceRetryDelay, Map<DeliveryDomain, CentralDomainChannelConfiguration> deliveryChannels,
        Path signingKeyStore, String signingKeyStoreType, Path signingPasswordFile, String signingAlias,
        Map<String, Path> satelliteTrustKeyFiles, Map<String, List<Path>> satelliteHistoricalVerificationKeyFiles,
        Set<String> satelliteCompromisedKeyFingerprints, ViewerConfigurationAttempt viewerConfigurationAttempt) {

    /** Validates trusted service identity, protected key material and bounded lifecycle settings. */
    public LogCentralConfiguration {
        Objects.requireNonNull(sourceFile, "sourceFile");
        Objects.requireNonNull(centralNodeId, "centralNodeId");
        Objects.requireNonNull(jdbcUrl, "jdbcUrl");
        Objects.requireNonNull(jdbcUser, "jdbcUser");
        Objects.requireNonNull(jdbcPasswordFile, "jdbcPasswordFile");
        Objects.requireNonNull(persistenceRetryDelay, "persistenceRetryDelay");
        Objects.requireNonNull(deliveryChannels, "deliveryChannels");
        Objects.requireNonNull(signingKeyStore, "signingKeyStore");
        Objects.requireNonNull(signingKeyStoreType, "signingKeyStoreType");
        Objects.requireNonNull(signingPasswordFile, "signingPasswordFile");
        Objects.requireNonNull(signingAlias, "signingAlias");
        Objects.requireNonNull(satelliteHistoricalVerificationKeyFiles, "satelliteHistoricalVerificationKeyFiles");
        Objects.requireNonNull(satelliteCompromisedKeyFingerprints, "satelliteCompromisedKeyFingerprints");
        Objects.requireNonNull(viewerConfigurationAttempt, "viewerConfigurationAttempt");
        deliveryChannels = Map.copyOf(deliveryChannels);
        satelliteTrustKeyFiles = Map.copyOf(satelliteTrustKeyFiles);
        java.util.TreeMap<String, List<Path>> historicalCopy = new java.util.TreeMap<>();
        satelliteHistoricalVerificationKeyFiles.forEach((origin, keyFiles) -> {
            if (origin == null || !isUuidV4(origin) || keyFiles == null || keyFiles.isEmpty()
                    || keyFiles.stream().anyMatch(keyFile -> keyFile == null || !keyFile.isAbsolute())) {
                throw new IllegalArgumentException("historical Satellite verification entries are invalid");
            }
            historicalCopy.put(origin, List.copyOf(keyFiles));
        });
        satelliteHistoricalVerificationKeyFiles = Map.copyOf(historicalCopy);
        satelliteCompromisedKeyFingerprints = Set.copyOf(satelliteCompromisedKeyFingerprints);
        if (!OpaqueIdentifierPolicy.isSafe(centralNodeId) || !signingAlias.equals(centralNodeId.toString())
                || !jdbcUrl.matches("jdbc:postgresql:.{1,2048}")
                || persistenceCapacity < 1 || persistenceCapacity > 65_536
                || persistenceBatchSize < 1 || persistenceBatchSize > persistenceCapacity
                || persistenceWriters < 1 || persistenceWriters > 32
                || persistenceRetryDelay.compareTo(Duration.ofMillis(1)) < 0
                || persistenceRetryDelay.compareTo(Duration.ofMinutes(5)) > 0
                || deliveryChannels.size() != DeliveryDomain.values().length
                || !deliveryChannels.keySet().containsAll(List.of(DeliveryDomain.values()))
                || satelliteTrustKeyFiles.isEmpty()
                || satelliteCompromisedKeyFingerprints.stream()
                        .anyMatch(fingerprint -> !fingerprint.matches("[0-9a-f]{64}"))) {
            throw new IllegalArgumentException("Echo Central deployment bounds or identity configuration are invalid");
        }
        satelliteTrustKeyFiles.forEach((nodeId, keyFile) -> {
            if (nodeId == null || !isUuidV4(nodeId) || keyFile == null || !keyFile.isAbsolute()) {
                throw new IllegalArgumentException("Satellite trust anchor entries must be absolute UUIDv4 key paths");
            }
        });
    }

    /** Loads one bounded Java-properties file and owner-only secret references without shell expansion. */
    public static LogCentralConfiguration load(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        Properties properties = readProperties(path);
        String centralNodeText = required(properties, "central.nodeId");
        UUID centralNodeId = UUID.fromString(centralNodeText);
        if (!OpaqueIdentifierPolicy.isSafe(centralNodeId) || !centralNodeId.toString().equals(centralNodeText)) {
            throw new IllegalArgumentException("central.nodeId must be a safe canonical UUIDv4");
        }
        String jdbcUrl = required(properties, "database.jdbcUrl");
        String jdbcUser = required(properties, "database.username");
        Path jdbcPasswordFile = ownerOnlyFile(properties, "database.passwordFile");
        int capacity = integer(properties, "persistence.capacity", 1, 65_536);
        int batchSize = integer(properties, "persistence.batchSize", 1, capacity);
        int writerCount = integer(properties, "persistence.writers", 1, 32);
        Duration retryDelay = Duration.ofMillis(integer(properties, "persistence.retryDelayMillis", 1, 300_000));

        EnumMap<DeliveryDomain, CentralDomainChannelConfiguration> channels = new EnumMap<>(DeliveryDomain.class);
        channels.put(DeliveryDomain.SYNCHRONOUS, domainChannel(properties, "jgroups.synchronous"));
        channels.put(DeliveryDomain.ASYNCHRONOUS, domainChannel(properties, "jgroups.asynchronous"));
        Path signingKeyStore = ownerOnlyFile(properties, "signing.keyStore");
        String signingKeyStoreType = oneOf(required(properties, "signing.keyStoreType"),
                Set.of("JKS", "JCEKS", "PKCS12"), "signing.keyStoreType");
        Path signingPasswordFile = ownerOnlyFile(properties, "signing.passwordFile");
        String signingAlias = required(properties, "signing.keyAlias");
        Map<String, Path> satelliteTrustFiles = trustFiles(properties);
        Map<String, List<Path>> satelliteHistoricalKeyFiles = parseHistoricalTrustFiles(properties)
                .configuration().orElse(Map.of());
        Set<String> compromisedKeyFingerprints = compromisedKeyFingerprints(properties);
        ViewerConfigurationAttempt viewerAttempt = parseViewer(properties);
        return new LogCentralConfiguration(path, centralNodeId, jdbcUrl, jdbcUser, jdbcPasswordFile, capacity,
                batchSize, writerCount, retryDelay, channels, signingKeyStore, signingKeyStoreType,
                signingPasswordFile, signingAlias, satelliteTrustFiles, satelliteHistoricalKeyFiles,
                compromisedKeyFingerprints, viewerAttempt);
    }

    /** Re-reads only the optional viewer settings so missing credentials can recover without restarting Logging. */
    public ViewerConfigurationAttempt refreshViewerConfiguration() {
        try {
            return parseViewer(readProperties(sourceFile));
        } catch (Exception unavailable) {
            return ViewerConfigurationAttempt.unavailable();
        }
    }

    /** Re-reads optional retained keys without allowing unavailable history to block essential Central startup. */
    public HistoricalVerificationKeysAttempt refreshHistoricalVerificationKeyFiles() {
        try {
            return HistoricalVerificationKeysAttempt.available(historicalTrustFiles(readProperties(sourceFile)));
        } catch (Exception unavailable) {
            return HistoricalVerificationKeysAttempt.unavailable();
        }
    }

    /** Redacts JDBC URLs and protected secret paths while retaining the configured Central identity. */
    @Override
    public String toString() {
        return "LogCentralConfiguration{centralNodeId=" + centralNodeId + ", databaseEndpoints=redacted, "
                + "viewer=" + viewerConfigurationAttempt.reasonCode() + ", deliveryDomains="
                + deliveryChannels.keySet() + ", signingAlias=" + signingAlias + "}";
    }

    private static Properties readProperties(Path path) throws IOException {
        if (!path.isAbsolute() || !Files.isRegularFile(path) || Files.size(path) > 1_048_576) {
            throw new IOException("Echo Central configuration must be an absolute bounded regular file");
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        }
        return properties;
    }

    private static ViewerConfigurationAttempt parseViewer(Properties properties) {
        try {
            return ViewerConfigurationAttempt.available(LogCentralViewerConfiguration.load(properties));
        } catch (Exception unavailable) {
            return ViewerConfigurationAttempt.unavailable();
        }
    }

    private static HistoricalVerificationKeysAttempt parseHistoricalTrustFiles(Properties properties) {
        try {
            return HistoricalVerificationKeysAttempt.available(historicalTrustFiles(properties));
        } catch (Exception unavailable) {
            return HistoricalVerificationKeysAttempt.unavailable();
        }
    }

    private static CentralDomainChannelConfiguration domainChannel(Properties properties, String prefix)
            throws IOException {
        return new CentralDomainChannelConfiguration(transport(properties, prefix), required(properties,
                prefix + ".clusterName"));
    }

    private static JGroupsTransportConfiguration transport(Properties properties, String prefix) throws IOException {
        Path keyStore = ownerOnlyFile(properties, prefix + ".keyStore");
        Path passwordFile = ownerOnlyFile(properties, prefix + ".passwordFile");
        String keyStoreType = oneOf(required(properties, prefix + ".keyStoreType"),
                Set.of("JKS", "JCEKS", "PKCS12"), prefix + ".keyStoreType");
        return new JGroupsTransportConfiguration(required(properties, prefix + ".bindAddress"),
                integer(properties, prefix + ".bindPort", 1, 65_535), list(properties, prefix + ".initialHosts"),
                list(properties, prefix + ".allowedMemberHosts"), keyStore.toString(), keyStoreType,
                CentralConfiguration.readSecret(passwordFile), required(properties, prefix + ".keyAlias"));
    }

    private static Map<String, Path> trustFiles(Properties properties) throws IOException {
        Map<String, Path> result = new java.util.LinkedHashMap<>();
        for (String item : list(properties, "signing.satelliteTrustAnchors")) {
            String[] entry = item.split("=", 2);
            if (entry.length != 2 || !isUuidV4(entry[0])) {
                throw new IllegalArgumentException("satellite trust entries must be UUIDv4=absolute-public-key-path");
            }
            Path keyPath = absolutePath(entry[1], "signing.satelliteTrustAnchors");
            if (!Files.isRegularFile(keyPath) || Files.size(keyPath) > 16_384
                    || result.putIfAbsent(entry[0], keyPath) != null) {
                throw new IOException("satellite trust anchor path is invalid or duplicated");
            }
        }
        return Map.copyOf(result);
    }

    private static Map<String, List<Path>> historicalTrustFiles(Properties properties) throws IOException {
        Map<String, List<Path>> result = new java.util.LinkedHashMap<>();
        for (String item : optionalList(properties, "signing.satelliteHistoricalVerificationKeys")) {
            String[] entry = item.split("=", 2);
            if (entry.length != 2 || !isUuidV4(entry[0])) {
                throw new IllegalArgumentException("historical verification entries must be UUIDv4=absolute-public-key-path");
            }
            Path keyPath = absolutePath(entry[1], "signing.satelliteHistoricalVerificationKeys");
            if (!Files.isRegularFile(keyPath) || Files.size(keyPath) > 16_384) {
                throw new IOException("historical Satellite verification key path is invalid");
            }
            List<Path> paths = result.computeIfAbsent(entry[0], ignored -> new java.util.ArrayList<>());
            if (paths.contains(keyPath)) {
                throw new IllegalArgumentException("historical Satellite verification key path is duplicated");
            }
            paths.add(keyPath);
        }
        result.replaceAll((origin, paths) -> List.copyOf(paths));
        return Map.copyOf(result);
    }

    private static Set<String> compromisedKeyFingerprints(Properties properties) {
        Set<String> fingerprints = Set.copyOf(optionalList(properties, "signing.satelliteCompromisedKeyFingerprints"));
        if (fingerprints.stream().anyMatch(fingerprint -> !fingerprint.matches("[0-9a-f]{64}"))) {
            throw new IllegalArgumentException("compromised key fingerprints must be lowercase SHA-256 hex");
        }
        return fingerprints;
    }

    private static Path ownerOnlyFile(Properties properties, String key) throws IOException {
        Path path = absolutePath(required(properties, key), key);
        if (!Files.isRegularFile(path) || Files.isSymbolicLink(path)) {
            throw new IOException(key + " must reference an existing non-symlink regular file");
        }
        Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(path);
        if (!permissions.contains(PosixFilePermission.OWNER_READ)
                || permissions.stream().anyMatch(permission -> switch (permission) {
                    case GROUP_READ, GROUP_WRITE, GROUP_EXECUTE, OTHERS_READ, OTHERS_WRITE, OTHERS_EXECUTE -> true;
                    default -> false;
                })) {
            throw new IOException(key + " must be owner-readable and inaccessible to group/other users");
        }
        return path;
    }

    private static Path absolutePath(String value, String key) {
        Path path = Path.of(value).normalize();
        if (!path.isAbsolute()) {
            throw new IllegalArgumentException(key + " must use an absolute path");
        }
        return path;
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("required Echo Central property is missing: " + key);
        }
        return value.strip();
    }

    private static int integer(Properties properties, String key, int minimum, int maximum) {
        try {
            int value = Integer.parseInt(required(properties, key));
            if (value < minimum || value > maximum) {
                throw new IllegalArgumentException(key + " is outside its supported bound");
            }
            return value;
        } catch (NumberFormatException malformed) {
            throw new IllegalArgumentException(key + " must be a bounded integer");
        }
    }

    private static List<String> list(Properties properties, String key) {
        return List.of(required(properties, key).split(",", -1)).stream().map(String::strip).toList();
    }

    private static List<String> optionalList(Properties properties, String key) {
        String configured = properties.getProperty(key);
        if (configured == null || configured.isBlank()) {
            return List.of();
        }
        List<String> values = List.of(configured.split(",", -1)).stream().map(String::strip).toList();
        if (values.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException(key + " contains an empty entry");
        }
        return values;
    }

    private static String oneOf(String value, Set<String> allowed, String key) {
        if (!allowed.contains(value)) {
            throw new IllegalArgumentException(key + " is outside the supported value set");
        }
        return value;
    }

    private static boolean isUuidV4(String value) {
        try {
            UUID uuid = UUID.fromString(value);
            return uuid.version() == 4 && uuid.toString().equals(value);
        } catch (RuntimeException malformed) {
            return false;
        }
    }

    /** Optional viewer settings plus a fixed, PHI-safe diagnostic reason code. */
    public record ViewerConfigurationAttempt(Optional<LogCentralViewerConfiguration> configuration,
                                             String reasonCode) {
        public static final String AVAILABLE = "AVAILABLE";
        public static final String UNAVAILABLE = "VIEWER_CONFIGURATION_UNAVAILABLE";

        /** Validates the closed outcome and prevents raw configuration failures from becoming diagnostics. */
        public ViewerConfigurationAttempt {
            Objects.requireNonNull(configuration, "configuration");
            Objects.requireNonNull(reasonCode, "reasonCode");
            if (configuration.isPresent() != reasonCode.equals(AVAILABLE)
                    || !(reasonCode.equals(AVAILABLE) || reasonCode.equals(UNAVAILABLE))) {
                throw new IllegalArgumentException("viewer configuration outcome is invalid");
            }
        }

        private static ViewerConfigurationAttempt available(LogCentralViewerConfiguration configuration) {
            return new ViewerConfigurationAttempt(Optional.of(configuration), AVAILABLE);
        }

        private static ViewerConfigurationAttempt unavailable() {
            return new ViewerConfigurationAttempt(Optional.empty(), UNAVAILABLE);
        }
    }

    /** Optional retained-key paths with failures isolated from essential event receipt and persistence. */
    public record HistoricalVerificationKeysAttempt(Optional<Map<String, List<Path>>> configuration) {
        public HistoricalVerificationKeysAttempt {
            Objects.requireNonNull(configuration, "configuration");
            configuration = configuration.map(files -> {
                java.util.TreeMap<String, List<Path>> copied = new java.util.TreeMap<>();
                files.forEach((origin, keyFiles) -> copied.put(origin, List.copyOf(keyFiles)));
                return Map.copyOf(copied);
            });
        }

        private static HistoricalVerificationKeysAttempt available(Map<String, List<Path>> files) {
            return new HistoricalVerificationKeysAttempt(Optional.of(files));
        }

        private static HistoricalVerificationKeysAttempt unavailable() {
            return new HistoricalVerificationKeysAttempt(Optional.empty());
        }
    }
}
