/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/**
 * Validated file-backed deployment configuration for one Themis Central process. Secret values remain in protected
 * files and are read only by their owning component; diagnostics expose identities and paths but never secret bytes.
 * An empty repository requires the protected initial content, Bootstrap actor evidence and initial Role assignments;
 * those optional inputs are rejected when an established repository already exists.
 *
 * @param centralNodeId stable name used for control messages and readiness
 * @param clusterName configured JGroups cluster for this Central deployment
 * @param jdbcUrl PostgreSQL JDBC endpoint for the authoritative store
 * @param memberJdbcUrls optional independent PostgreSQL HA member endpoints used to prove complete pair loss
 * @param jdbcUser database principal used by Central
 * @param jdbcPasswordFile owner-only database credential file
 * @param transport authenticated native control transport configuration
 * @param signingKeyStoreType JCA key-store type for Central signing material
 * @param signingKeyStore protected signing key-store path
 * @param signingPasswordFile owner-only key-store password file
 * @param signingAlias key entry used for snapshot, Passport and heartbeat signing
 * @param identityIssuer configured external OIDC issuer
 * @param identityAudience required identity token audience
 * @param identityJwksUri configured provider key-set endpoint
 * @param deploymentIdentityKeyId identifier used to resolve verified deployment assertions
 * @param deploymentIdentityTrustFile protected file containing allowed assertion verification keys
 * @param journalFile local protected occurrence-journal path
 * @param journalKeyFile owner-only key used to authenticate journal records
 * @param bootstrapPolicyFile protected immutable restricted Bootstrap policy
 * @param bootstrapRoleId restricted Bootstrap Role identifier
 * @param bootstrapIdentityIds provider-qualified deployment identities permitted to act as Bootstrap
 * @param initialRepositoryFile optional protected complete repository for an empty store
 * @param bootstrapIdentityEvidenceFile optional protected Bootstrap actor evidence for an empty store
 * @param initialRoleAssignments optional target evidence/Role pairs used only for the first repository installation
 * @param satelliteIdentityBindings explicit Satellite node-to-provider identity bindings
 * @param heartbeatIntervalMillis configured Central heartbeat period
 * @param maximumPassportLifetimeSeconds maximum issuance/renewal lifetime accepted by this deployment
 */
public record CentralConfiguration(
        String centralNodeId,
        String clusterName,
        String jdbcUrl,
        List<String> memberJdbcUrls,
        String jdbcUser,
        Path jdbcPasswordFile,
        JGroupsTransportConfiguration transport,
        String signingKeyStoreType,
        Path signingKeyStore,
        Path signingPasswordFile,
        String signingAlias,
        String identityIssuer,
        String identityAudience,
        URI identityJwksUri,
        String deploymentIdentityKeyId,
        Path deploymentIdentityTrustFile,
        Path journalFile,
        Path journalKeyFile,
        Path bootstrapPolicyFile,
        String bootstrapRoleId,
        Set<String> bootstrapIdentityIds,
        Path initialRepositoryFile,
        Path bootstrapIdentityEvidenceFile,
        List<BootstrapRoleAssignment> initialRoleAssignments,
        Map<String, String> satelliteIdentityBindings,
        long heartbeatIntervalMillis,
        long maximumPassportLifetimeSeconds) {

    /** Preserves the single-endpoint construction contract for callers without configured HA member probes. */
    public CentralConfiguration(String centralNodeId, String clusterName, String jdbcUrl, String jdbcUser,
                                Path jdbcPasswordFile, JGroupsTransportConfiguration transport,
                                String signingKeyStoreType, Path signingKeyStore, Path signingPasswordFile,
                                String signingAlias, String identityIssuer, String identityAudience,
                                URI identityJwksUri, String deploymentIdentityKeyId,
                                Path deploymentIdentityTrustFile, Path journalFile, Path journalKeyFile,
                                Path bootstrapPolicyFile, String bootstrapRoleId, Set<String> bootstrapIdentityIds,
                                Path initialRepositoryFile, Path bootstrapIdentityEvidenceFile,
                                List<BootstrapRoleAssignment> initialRoleAssignments,
                                Map<String, String> satelliteIdentityBindings, long heartbeatIntervalMillis,
                                long maximumPassportLifetimeSeconds) {
        this(centralNodeId, clusterName, jdbcUrl, List.of(), jdbcUser, jdbcPasswordFile, transport,
                signingKeyStoreType, signingKeyStore, signingPasswordFile, signingAlias, identityIssuer,
                identityAudience, identityJwksUri, deploymentIdentityKeyId, deploymentIdentityTrustFile,
                journalFile, journalKeyFile, bootstrapPolicyFile, bootstrapRoleId, bootstrapIdentityIds,
                initialRepositoryFile, bootstrapIdentityEvidenceFile, initialRoleAssignments,
                satelliteIdentityBindings, heartbeatIntervalMillis, maximumPassportLifetimeSeconds);
    }

    /**
     * Validates independently constructed instances as strictly as properties-file instances.
     *
     * @throws NullPointerException if a required path, identifier, collection or transport is absent
     * @throws IllegalArgumentException if a value is outside its bound or fresh-store inputs are incomplete
     */
    public CentralConfiguration {
        Objects.requireNonNull(centralNodeId, "centralNodeId");
        Objects.requireNonNull(clusterName, "clusterName");
        Objects.requireNonNull(jdbcUrl, "jdbcUrl");
        memberJdbcUrls = List.copyOf(Objects.requireNonNull(memberJdbcUrls, "memberJdbcUrls"));
        Objects.requireNonNull(jdbcUser, "jdbcUser");
        Objects.requireNonNull(jdbcPasswordFile, "jdbcPasswordFile");
        Objects.requireNonNull(transport, "transport");
        Objects.requireNonNull(signingKeyStoreType, "signingKeyStoreType");
        Objects.requireNonNull(signingKeyStore, "signingKeyStore");
        Objects.requireNonNull(signingPasswordFile, "signingPasswordFile");
        Objects.requireNonNull(signingAlias, "signingAlias");
        Objects.requireNonNull(identityIssuer, "identityIssuer");
        Objects.requireNonNull(identityAudience, "identityAudience");
        Objects.requireNonNull(identityJwksUri, "identityJwksUri");
        Objects.requireNonNull(deploymentIdentityKeyId, "deploymentIdentityKeyId");
        Objects.requireNonNull(deploymentIdentityTrustFile, "deploymentIdentityTrustFile");
        Objects.requireNonNull(journalFile, "journalFile");
        Objects.requireNonNull(journalKeyFile, "journalKeyFile");
        Objects.requireNonNull(bootstrapPolicyFile, "bootstrapPolicyFile");
        Objects.requireNonNull(bootstrapRoleId, "bootstrapRoleId");
        bootstrapIdentityIds = Set.copyOf(Objects.requireNonNull(bootstrapIdentityIds, "bootstrapIdentityIds"));
        initialRoleAssignments = List.copyOf(Objects.requireNonNull(initialRoleAssignments, "initialRoleAssignments"));
        satelliteIdentityBindings = Map.copyOf(
                Objects.requireNonNull(satelliteIdentityBindings, "satelliteIdentityBindings"));
        if (!centralNodeId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !clusterName.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !jdbcUrl.matches("jdbc:postgresql:.{1,2048}")
                || (!memberJdbcUrls.isEmpty() && (memberJdbcUrls.size() != 2
                || memberJdbcUrls.stream().anyMatch(url -> url == null || !url.matches("jdbc:postgresql:.{1,2048}"))
                || memberJdbcUrls.stream().distinct().count() != 2))
                || jdbcUser.isBlank()
                || !Set.of("JKS", "JCEKS", "PKCS12").contains(signingKeyStoreType)
                || signingAlias.isBlank()
                || identityJwksUri.getHost() == null
                || !secureOrLoopback(identityJwksUri)
                || !secureOrLoopback(URI.create(identityIssuer))
                || !deploymentIdentityKeyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || bootstrapRoleId.isBlank()
                || bootstrapIdentityIds.isEmpty()
                || bootstrapIdentityIds.stream().anyMatch(identity -> !identity.matches("oidc:[0-9a-f]{64}"))
                || satelliteIdentityBindings.isEmpty()
                || satelliteIdentityBindings.entrySet().stream().anyMatch(entry ->
                        !entry.getKey().matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                                || !entry.getValue().matches("oidc:[0-9a-f]{64}"))
                || heartbeatIntervalMillis < 100 || heartbeatIntervalMillis > 300_000
                || maximumPassportLifetimeSeconds < 1 || maximumPassportLifetimeSeconds > 31_536_000) {
            throw new IllegalArgumentException("Central configuration contains an invalid bounded value");
        }
        for (Path protectedPath : List.of(jdbcPasswordFile, signingKeyStore, signingPasswordFile,
                deploymentIdentityTrustFile, journalKeyFile, bootstrapPolicyFile)) {
            if (!protectedPath.isAbsolute()) {
                throw new IllegalArgumentException("protected Central paths must be absolute");
            }
        }
        if (!journalFile.isAbsolute()) {
            throw new IllegalArgumentException("journalFile must be an absolute path");
        }
        if ((initialRepositoryFile == null) != (bootstrapIdentityEvidenceFile == null)) {
            throw new IllegalArgumentException("fresh-store Bootstrap requires both repository and actor evidence files");
        }
        for (BootstrapRoleAssignment assignment : initialRoleAssignments) {
            Objects.requireNonNull(assignment, "initialRoleAssignment");
        }
    }

    /**
     * Loads one explicit Java-properties deployment file and rejects missing, malformed or unsafe configuration.
     *
     * @param path deployment properties path; no shell expansion or implicit current-directory secret lookup occurs
     * @return immutable validated configuration
     * @throws IOException if the file or a referenced protected secret cannot be read
     * @throws IllegalArgumentException if a required property, endpoint, path, identity or bound is invalid
     * @throws NullPointerException if path is {@code null}
     */
    public static CentralConfiguration load(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        }
        String nodeId = text(properties, "central.nodeId", "[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
        String clusterName = text(properties, "central.clusterName", "[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
        String jdbcUrl = text(properties, "database.jdbcUrl", "jdbc:postgresql:.{1,2048}");
        List<String> memberJdbcUrls = optionalDatabaseMemberUrls(properties);
        String jdbcUser = text(properties, "database.username", "[^\\s]{1,256}");
        Path jdbcPasswordFile = protectedFile(properties, "database.passwordFile");

        Path transportKeyStore = protectedFile(properties, "transport.keyStore");
        Path transportPasswordFile = protectedFile(properties, "transport.passwordFile");
        String transportType = oneOf(text(properties, "transport.keyStoreType", "[A-Z0-9]{2,16}"),
                Set.of("JKS", "JCEKS", "PKCS12"), "transport.keyStoreType");
        String transportAlias = text(properties, "transport.keyAlias", "[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
        JGroupsTransportConfiguration transport = new JGroupsTransportConfiguration(
                required(properties, "transport.bindAddress"), integer(properties, "transport.bindPort"),
                list(properties, "transport.initialHosts"), list(properties, "transport.allowedMemberHosts"),
                transportKeyStore.toString(), transportType, readSecret(transportPasswordFile), transportAlias);

        String signingType = oneOf(text(properties, "signing.keyStoreType", "[A-Z0-9]{2,16}"),
                Set.of("JKS", "JCEKS", "PKCS12"), "signing.keyStoreType");
        Path signingKeyStore = protectedFile(properties, "signing.keyStore");
        Path signingPasswordFile = protectedFile(properties, "signing.passwordFile");
        String signingAlias = text(properties, "signing.keyAlias", "[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
        String identityIssuer = identityUri(properties, "identity.issuer");
        String identityAudience = text(properties, "identity.audience", "[^\\s]{1,256}");
        URI jwksUri = URI.create(identityUri(properties, "identity.jwksUri"));
        String deploymentIdentityKeyId = text(properties, "deploymentIdentity.keyId",
                "[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
        Path deploymentIdentityTrustFile = protectedFile(properties, "deploymentIdentity.publicKeyFile");

        Path journalFile = absolutePath(properties, "journal.file");
        Path journalKeyFile = protectedFile(properties, "journal.hmacKeyFile");
        Path bootstrapPolicyFile = protectedFile(properties, "bootstrap.policyFile");
        String bootstrapRoleId = text(properties, "bootstrap.roleId", "[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
        Set<String> bootstrapIdentityIds = Set.copyOf(list(properties, "bootstrap.identityIds"));
        if (bootstrapIdentityIds.isEmpty() || bootstrapIdentityIds.stream()
                .anyMatch(identity -> !identity.matches("oidc:[0-9a-f]{64}"))) {
            throw new IllegalArgumentException("bootstrap.identityIds must contain explicit verified identity IDs");
        }
        Path initialRepositoryFile = optionalProtectedFile(properties, "bootstrap.initialRepositoryFile");
        Path bootstrapIdentityEvidenceFile = optionalProtectedFile(properties, "bootstrap.identityEvidenceFile");
        List<BootstrapRoleAssignment> initialRoleAssignments = roleAssignments(properties);
        Map<String, String> satelliteBindings = bindings(properties, "satellite.identityBindings");
        long heartbeatIntervalMillis = positiveLong(properties, "central.heartbeatIntervalMillis", 100, 300_000);
        long maximumPassportLifetimeSeconds = positiveLong(properties, "passport.maximumLifetimeSeconds", 1, 31_536_000);
        return new CentralConfiguration(nodeId, clusterName, jdbcUrl, memberJdbcUrls, jdbcUser, jdbcPasswordFile, transport,
                signingType, signingKeyStore, signingPasswordFile, signingAlias, identityIssuer, identityAudience,
                jwksUri, deploymentIdentityKeyId, deploymentIdentityTrustFile, journalFile, journalKeyFile,
                bootstrapPolicyFile, bootstrapRoleId, bootstrapIdentityIds, initialRepositoryFile,
                bootstrapIdentityEvidenceFile, initialRoleAssignments,
                satelliteBindings, heartbeatIntervalMillis, maximumPassportLifetimeSeconds);
    }

    /**
     * Reads a small UTF-8 secret file after requiring a regular file with owner-only POSIX access.
     *
     * @param file protected secret file path
     * @return trimmed secret characters as a String for the current Java/JGroups API boundary
     * @throws IOException if the file is absent, unprotected or unreadable
     */
    public static String readSecret(Path file) throws IOException {
        requireOwnerOnly(file);
        byte[] bytes = Files.readAllBytes(file);
        if (bytes.length == 0 || bytes.length > 4096) {
            Arrays.fill(bytes, (byte) 0);
            throw new IOException("protected secret file has an invalid size");
        }
        String secret = new String(bytes, java.nio.charset.StandardCharsets.UTF_8).strip();
        Arrays.fill(bytes, (byte) 0);
        if (secret.isEmpty()) {
            throw new IOException("protected secret file is empty");
        }
        return secret;
    }

    /**
     * Reads bounded external identity evidence from a protected file for an initial Bootstrap actor or target.
     *
     * @param file owner-only identity evidence path
     * @return trimmed evidence bytes as UTF-8 text for provider verification
     * @throws IOException if the file is unprotected, empty, unreadable or larger than the credential bound
     */
    public static String readIdentityEvidence(Path file) throws IOException {
        requireOwnerOnly(file);
        byte[] bytes = Files.readAllBytes(file);
        if (bytes.length == 0 || bytes.length > 65_536) {
            Arrays.fill(bytes, (byte) 0);
            throw new IOException("protected identity evidence file has an invalid size");
        }
        String evidence = new String(bytes, java.nio.charset.StandardCharsets.UTF_8).strip();
        Arrays.fill(bytes, (byte) 0);
        if (evidence.isEmpty()) {
            throw new IOException("protected identity evidence file is empty");
        }
        return evidence;
    }

    /** Redacts all password and key material while retaining process and endpoint identity. */
    @Override
    public String toString() {
        return "CentralConfiguration{centralNodeId=" + centralNodeId + ", clusterName=" + clusterName
                + ", jdbcUrl=redacted, jdbcUser=" + jdbcUser + ", transport=" + transport
                + ", signingKeyStore=" + signingKeyStore + ", signingAlias=" + signingAlias
                + ", identityIssuer=" + identityIssuer + ", deploymentIdentityKeyId=" + deploymentIdentityKeyId
                + ", bootstrapRoleId=" + bootstrapRoleId
                + ", initialRoleAssignments=" + initialRoleAssignments.size()
                + ", satelliteBindings=" + satelliteIdentityBindings.keySet() + ", secrets=redacted}";
    }

    private static Path protectedFile(Properties properties, String key) throws IOException {
        Path path = absolutePath(properties, key);
        requireOwnerOnly(path);
        return path;
    }

    private static Path optionalProtectedFile(Properties properties, String key) throws IOException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            return null;
        }
        Path path = Path.of(value.strip());
        if (!path.isAbsolute()) {
            throw new IllegalArgumentException(key + " must be an explicit absolute path");
        }
        path = path.normalize();
        requireOwnerOnly(path);
        return path;
    }

    private static List<BootstrapRoleAssignment> roleAssignments(Properties properties) throws IOException {
        String value = properties.getProperty("bootstrap.initialRoleAssignments");
        if (value == null || value.isBlank()) {
            return List.of();
        }
        java.util.ArrayList<BootstrapRoleAssignment> assignments = new java.util.ArrayList<>();
        java.util.HashSet<String> unique = new java.util.HashSet<>();
        for (String mapping : value.split(",", -1)) {
            int separator = mapping.indexOf('=');
            if (separator <= 0 || separator == mapping.length() - 1) {
                throw new IllegalArgumentException("bootstrap.initialRoleAssignments entry is malformed");
            }
            String roleId = mapping.substring(0, separator).strip();
            Path evidenceFile = Path.of(mapping.substring(separator + 1).strip());
            if (!roleId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}") || !evidenceFile.isAbsolute()
                    || !unique.add(roleId + "|" + evidenceFile.normalize())) {
                throw new IllegalArgumentException("bootstrap.initialRoleAssignments entry is invalid or duplicated");
            }
            evidenceFile = evidenceFile.normalize();
            requireOwnerOnly(evidenceFile);
            assignments.add(new BootstrapRoleAssignment(roleId, evidenceFile));
        }
        return List.copyOf(assignments);
    }

    private static Path absolutePath(Properties properties, String key) {
        Path path = Path.of(required(properties, key));
        if (!path.isAbsolute()) {
            throw new IllegalArgumentException(key + " must be an explicit absolute path");
        }
        return path.normalize();
    }

    private static void requireOwnerOnly(Path path) throws IOException {
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new IOException("protected configuration file is unavailable");
        }
        Set<java.nio.file.attribute.PosixFilePermission> permissions = Files.getPosixFilePermissions(path);
        if (permissions.stream().anyMatch(permission -> permission.name().startsWith("GROUP_")
                || permission.name().startsWith("OTHERS_"))
                || !permissions.contains(java.nio.file.attribute.PosixFilePermission.OWNER_READ)) {
            throw new IOException("protected configuration file must be owner-readable only");
        }
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("required Central configuration is missing");
        }
        return value.strip();
    }

    private static String text(Properties properties, String key, String expression) {
        String value = required(properties, key);
        if (!value.matches(expression)) {
            throw new IllegalArgumentException("Central configuration value is invalid: " + key);
        }
        return value;
    }

    private static String identityUri(Properties properties, String key) {
        String value = required(properties, key);
        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("Central identity URI is malformed: " + key, invalid);
        }
        if (uri.getHost() == null || !secureOrLoopback(uri)) {
            throw new IllegalArgumentException("Central identity URI must use HTTPS except for a loopback test host");
        }
        return value;
    }

    private static boolean secureOrLoopback(URI uri) {
        if ("https".equalsIgnoreCase(uri.getScheme())) {
            return true;
        }
        String host = uri.getHost();
        return "http".equalsIgnoreCase(uri.getScheme()) && host != null
                && Set.of("localhost", "127.0.0.1", "::1", "[::1]").contains(host.toLowerCase(java.util.Locale.ROOT));
    }

    private static int integer(Properties properties, String key) {
        try {
            return Integer.parseInt(required(properties, key));
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException("Central integer configuration is invalid: " + key, invalid);
        }
    }

    private static long positiveLong(Properties properties, String key, long minimum, long maximum) {
        try {
            long value = Long.parseLong(required(properties, key));
            if (value < minimum || value > maximum) {
                throw new IllegalArgumentException("Central numeric configuration is outside its bound: " + key);
            }
            return value;
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException("Central numeric configuration is invalid: " + key, invalid);
        }
    }

    private static List<String> list(Properties properties, String key) {
        List<String> values = Arrays.stream(required(properties, key).split(",", -1))
                .map(String::strip).toList();
        if (values.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("Central list configuration contains an empty entry: " + key);
        }
        return values;
    }

    private static List<String> optionalDatabaseMemberUrls(Properties properties) {
        String value = properties.getProperty("database.memberJdbcUrls");
        if (value == null) {
            return List.of();
        }
        if (value.isBlank()) {
            throw new IllegalArgumentException("database.memberJdbcUrls cannot be blank when configured");
        }
        List<String> urls = Arrays.stream(value.split(",", -1)).map(String::strip).toList();
        if (urls.size() != 2 || urls.stream().anyMatch(url -> !url.matches("jdbc:postgresql:.{1,2048}"))
                || urls.stream().distinct().count() != 2) {
            throw new IllegalArgumentException("database.memberJdbcUrls must identify two distinct PostgreSQL members");
        }
        return urls;
    }

    private static Map<String, String> bindings(Properties properties, String key) {
        Map<String, String> result = new TreeMap<>();
        for (String value : list(properties, key)) {
            int separator = value.indexOf('=');
            if (separator <= 0 || separator == value.length() - 1) {
                throw new IllegalArgumentException("Satellite identity binding is malformed");
            }
            String node = value.substring(0, separator).strip();
            String identity = value.substring(separator + 1).strip();
            if (!node.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                    || !identity.matches("oidc:[0-9a-f]{64}") || result.putIfAbsent(node, identity) != null) {
                throw new IllegalArgumentException("Satellite identity binding is invalid or duplicated");
            }
        }
        return Map.copyOf(result);
    }

    private static String oneOf(String value, Set<String> allowed, String field) {
        if (!allowed.contains(value)) {
            throw new IllegalArgumentException("Central configuration value is unsupported: " + field);
        }
        return value;
    }

    /** One first-install eligibility grant sourced from an individually protected identity-evidence file. */
    public record BootstrapRoleAssignment(String roleId, Path identityEvidenceFile) {
        /** Validates the exact Role and evidence-file location before use by the one-time loader. */
        public BootstrapRoleAssignment {
            Objects.requireNonNull(roleId, "roleId");
            Objects.requireNonNull(identityEvidenceFile, "identityEvidenceFile");
            if (!roleId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}") || !identityEvidenceFile.isAbsolute()) {
                throw new IllegalArgumentException("initial Bootstrap Role assignment is malformed");
            }
        }
    }
}