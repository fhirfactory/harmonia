/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import net.fhirfactory.harmonia.themis.central.launch.CentralConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/**
 * Retrieval-only configuration, parsed and instantiated independently from essential Echo receipt and persistence.
 * Secret files are checked for ownership during parsing but their contents are read only when the viewer starts.
 */
public record LogCentralViewerConfiguration(String retrievalBindHost, int retrievalPort, String retrievalJdbcUrl,
        String retrievalJdbcUser, Path retrievalJdbcPasswordFile, int retrievalMaximumResults,
        Duration retrievalMaximumTimeRange, String managementMemberId, String managementCentralId,
        String managementClusterName, String managementBindAddress, int managementBindPort,
        List<String> managementInitialHosts, List<String> managementAllowedMemberHosts,
        Path managementKeyStore, String managementKeyStoreType, Path managementPasswordFile,
        String managementKeyAlias, Duration managementRequestTimeout, Duration operatorPassportLifetime) {

    /** Validates viewer bounds and snapshots transport host lists without reading viewer credentials. */
    public LogCentralViewerConfiguration {
        Objects.requireNonNull(retrievalBindHost, "retrievalBindHost");
        Objects.requireNonNull(retrievalJdbcUrl, "retrievalJdbcUrl");
        Objects.requireNonNull(retrievalJdbcUser, "retrievalJdbcUser");
        Objects.requireNonNull(retrievalJdbcPasswordFile, "retrievalJdbcPasswordFile");
        Objects.requireNonNull(retrievalMaximumTimeRange, "retrievalMaximumTimeRange");
        Objects.requireNonNull(managementMemberId, "managementMemberId");
        Objects.requireNonNull(managementCentralId, "managementCentralId");
        Objects.requireNonNull(managementClusterName, "managementClusterName");
        Objects.requireNonNull(managementBindAddress, "managementBindAddress");
        Objects.requireNonNull(managementInitialHosts, "managementInitialHosts");
        Objects.requireNonNull(managementAllowedMemberHosts, "managementAllowedMemberHosts");
        Objects.requireNonNull(managementKeyStore, "managementKeyStore");
        Objects.requireNonNull(managementKeyStoreType, "managementKeyStoreType");
        Objects.requireNonNull(managementPasswordFile, "managementPasswordFile");
        Objects.requireNonNull(managementKeyAlias, "managementKeyAlias");
        Objects.requireNonNull(managementRequestTimeout, "managementRequestTimeout");
        Objects.requireNonNull(operatorPassportLifetime, "operatorPassportLifetime");
        managementInitialHosts = List.copyOf(managementInitialHosts);
        managementAllowedMemberHosts = List.copyOf(managementAllowedMemberHosts);
        if (retrievalBindHost.isBlank() || retrievalPort < 1 || retrievalPort > 65_535
                || !retrievalJdbcUrl.matches("jdbc:postgresql:.{1,2048}")
                || retrievalMaximumResults < 1 || retrievalMaximumResults > 10_000
                || retrievalMaximumTimeRange.isZero() || retrievalMaximumTimeRange.isNegative()
                || retrievalMaximumTimeRange.compareTo(Duration.ofDays(366)) > 0
                || managementInitialHosts.isEmpty() || managementInitialHosts.stream().anyMatch(String::isBlank)
                || managementAllowedMemberHosts.isEmpty()
                || managementAllowedMemberHosts.stream().anyMatch(String::isBlank)
                || managementRequestTimeout.isZero() || managementRequestTimeout.isNegative()
                || managementRequestTimeout.compareTo(Duration.ofSeconds(30)) > 0
                || operatorPassportLifetime.isZero() || operatorPassportLifetime.isNegative()
                || operatorPassportLifetime.compareTo(Duration.ofHours(1)) > 0) {
            throw new IllegalArgumentException("Echo Central viewer bounds are invalid");
        }
    }

    /** Parses optional viewer settings and validates credential-file permissions without reading their contents. */
    static LogCentralViewerConfiguration load(Properties properties) throws IOException {
        String retrievalBindHost = required(properties, "retrieval.bindAddress");
        int retrievalPort = integer(properties, "retrieval.port", 1, 65_535);
        String retrievalJdbcUrl = required(properties, "retrieval.database.jdbcUrl");
        String retrievalJdbcUser = required(properties, "retrieval.database.username");
        Path retrievalPassword = ownerOnlyFile(properties, "retrieval.database.passwordFile");
        int maximumResults = integer(properties, "retrieval.maximumResults", 1, 10_000);
        Duration maximumRange = Duration.ofSeconds(
                integer(properties, "retrieval.maximumTimeRangeSeconds", 1, 31_622_400));
        String managementMemberId = required(properties, "themis.memberId");
        String managementCentralId = required(properties, "themis.centralNodeId");
        String managementCluster = required(properties, "themis.clusterName");
        requireIdentifier(managementMemberId, "themis.memberId");
        requireIdentifier(managementCentralId, "themis.centralNodeId");
        requireIdentifier(managementCluster, "themis.clusterName");
        String managementBindAddress = required(properties, "themis.transport.bindAddress");
        int managementBindPort = integer(properties, "themis.transport.bindPort", 1, 65_535);
        List<String> managementInitialHosts = list(properties, "themis.transport.initialHosts");
        List<String> managementAllowedHosts = list(properties, "themis.transport.allowedMemberHosts");
        Path managementKeyStore = ownerOnlyFile(properties, "themis.transport.keyStore");
        String managementKeyStoreType = oneOf(required(properties, "themis.transport.keyStoreType"),
                Set.of("JKS", "JCEKS", "PKCS12"), "themis.transport.keyStoreType");
        Path managementPasswordFile = ownerOnlyFile(properties, "themis.transport.passwordFile");
        String managementKeyAlias = required(properties, "themis.transport.keyAlias");
        requireIdentifier(managementKeyAlias, "themis.transport.keyAlias");
        Duration managementTimeout = Duration.ofMillis(
                integer(properties, "themis.requestTimeoutMillis", 1, 30_000));
        Duration passportLifetime = Duration.ofSeconds(
                integer(properties, "themis.operatorPassportLifetimeSeconds", 1, 3_600));
        return new LogCentralViewerConfiguration(retrievalBindHost, retrievalPort, retrievalJdbcUrl, retrievalJdbcUser,
                retrievalPassword, maximumResults, maximumRange, managementMemberId,
                managementCentralId, managementCluster, managementBindAddress, managementBindPort,
                managementInitialHosts, managementAllowedHosts, managementKeyStore, managementKeyStoreType,
                managementPasswordFile, managementKeyAlias, managementTimeout, passportLifetime);
    }

    /** Resolves the operator-facing bind host only when a viewer start is attempted. */
    public InetSocketAddress retrievalBindAddress() {
        return new InetSocketAddress(retrievalBindHost, retrievalPort);
    }

    /** Reads the management credential only when a viewer start or recovery attempt is made. */
    public JGroupsTransportConfiguration managementTransport() throws IOException {
        return new JGroupsTransportConfiguration(managementBindAddress, managementBindPort, managementInitialHosts,
                managementAllowedMemberHosts, managementKeyStore.toString(), managementKeyStoreType,
                CentralConfiguration.readSecret(managementPasswordFile), managementKeyAlias);
    }

    /** Redacts JDBC endpoints, file paths and credentials from viewer configuration diagnostics. */
    @Override
    public String toString() {
        return "LogCentralViewerConfiguration{retrieval=enabled, readerCredential=redacted, "
                + "managementCredential=redacted}";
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
            throw new IllegalArgumentException("required Echo Central viewer property is missing: " + key);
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

    private static String oneOf(String value, Set<String> allowed, String key) {
        if (!allowed.contains(value)) {
            throw new IllegalArgumentException(key + " is outside the supported value set");
        }
        return value;
    }

    private static void requireIdentifier(String value, String key) {
        if (!value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException(key + " has an invalid bounded identifier");
        }
    }
}