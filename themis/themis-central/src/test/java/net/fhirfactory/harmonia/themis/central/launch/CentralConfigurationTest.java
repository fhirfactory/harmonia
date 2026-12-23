/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.EnumSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;
import java.util.stream.Stream;

/** Verifies protected configuration input and redacted diagnostics for the maintained Central startup case. */
class CentralConfigurationTest {
    /** Missing and over-broad secret inputs fail before assembly, and rendered configuration discloses no password. */
    @Test
    @DisplayName("THEMIS-CENT-0001 Valid protected configuration loads without secret disclosure")
    void protectedConfigurationLoadsAndRendersRedacted(@TempDir Path directory) throws Exception {
        Path config = validConfiguration(directory);
        CentralConfiguration loaded = CentralConfiguration.load(config);
        String rendered = loaded.toString();
        assertTrue(rendered.contains("central-test"));
        assertFalse(rendered.contains("database-secret"));
        assertFalse(rendered.contains("transport-secret"));
        assertFalse(rendered.contains("signing-secret"));
        assertFalse(rendered.contains("dsn-secret"));

    }

    @Test
    @DisplayName("Central HA configuration preserves two independently addressable PostgreSQL members")
    void acceptsTwoDistinctPostgresMembers(@TempDir Path directory) throws Exception {
        Path config = validConfiguration(directory);
        Properties values = readProperties(config);
        List<String> members = List.of("jdbc:postgresql://primary.example.invalid/themis",
                "jdbc:postgresql://standby.example.invalid/themis");
        values.setProperty("database.memberJdbcUrls", String.join(",", members));
        writeProperties(config, values);

        assertEquals(members, CentralConfiguration.load(config).memberJdbcUrls());
    }

    @TestFactory
    Stream<DynamicTest> rejectsIncompleteOrAmbiguousPostgresMemberSets(@TempDir Path directory) {
        return Stream.of("", "jdbc:postgresql://primary.example.invalid/themis",
                "jdbc:postgresql://primary.example.invalid/themis,jdbc:postgresql://primary.example.invalid/themis",
                "jdbc:postgresql://primary.example.invalid/themis,https://standby.example.invalid/themis")
                .map(value -> DynamicTest.dynamicTest("rejects member set " + value, () -> {
                    Path vectorDirectory = Files.createDirectory(directory.resolve("members-" + Math.abs(value.hashCode())));
                    Path config = validConfiguration(vectorDirectory);
                    Properties values = readProperties(config);
                    values.setProperty("database.memberJdbcUrls", value);
                    writeProperties(config, values);
                    assertThrows(IllegalArgumentException.class, () -> CentralConfiguration.load(config));
                }));
    }

    @Test
    @DisplayName("THEMIS-CENT-0001.01 Group-readable secret is rejected")
    void rejectsGroupReadableSecret(@TempDir Path directory) throws Exception {
        Path config = validConfiguration(directory);
        Path password = directory.resolve("database.password");
        Files.setPosixFilePermissions(password, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE, PosixFilePermission.GROUP_READ));
        assertThrows(IOException.class, () -> CentralConfiguration.load(config));
    }

    @Test
    @DisplayName("THEMIS-CENT-0001.02 Missing required node identity is rejected")
    void rejectsMissingNodeIdentity(@TempDir Path directory) throws Exception {
        Path incomplete = directory.resolve("incomplete.properties");
        Files.writeString(incomplete, "central.clusterName=cluster\n");
        assertThrows(IllegalArgumentException.class, () -> CentralConfiguration.load(incomplete));
    }

    @TestFactory
    Stream<DynamicTest> missingRequiredConfigurationVectors(@TempDir Path directory) {
        return Stream.of(
                missing("THEMIS-CENT-0001.03", "central.clusterName"),
                missing("THEMIS-CENT-0001.04", "database.jdbcUrl"),
                missing("THEMIS-CENT-0001.05", "database.username"),
                missing("THEMIS-CENT-0001.06", "transport.bindAddress"),
                missing("THEMIS-CENT-0001.07", "transport.bindPort"),
                missing("THEMIS-CENT-0001.08", "transport.initialHosts"),
                missing("THEMIS-CENT-0001.09", "transport.allowedMemberHosts"),
                missing("THEMIS-CENT-0001.10", "transport.keyStore"),
                missing("THEMIS-CENT-0001.11", "transport.keyStoreType"),
                missing("THEMIS-CENT-0001.12", "transport.passwordFile"),
                missing("THEMIS-CENT-0001.13", "transport.keyAlias"),
                missing("THEMIS-CENT-0001.14", "signing.keyStore"),
                missing("THEMIS-CENT-0001.15", "signing.keyStoreType"),
                missing("THEMIS-CENT-0001.16", "signing.passwordFile"),
                missing("THEMIS-CENT-0001.17", "signing.keyAlias"),
                missing("THEMIS-CENT-0001.18", "identity.issuer"),
                missing("THEMIS-CENT-0001.19", "identity.audience"),
                missing("THEMIS-CENT-0001.20", "identity.jwksUri"),
                missing("THEMIS-CENT-0001.21", "deploymentIdentity.keyId"),
                missing("THEMIS-CENT-0001.22", "deploymentIdentity.publicKeyFile"),
                missing("THEMIS-CENT-0001.23", "journal.file"),
                missing("THEMIS-CENT-0001.24", "journal.hmacKeyFile"),
                missing("THEMIS-CENT-0001.25", "bootstrap.policyFile"),
                missing("THEMIS-CENT-0001.26", "bootstrap.roleId"),
                missing("THEMIS-CENT-0001.27", "bootstrap.identityIds"),
                missing("THEMIS-CENT-0001.28", "satellite.identityBindings"),
                missing("THEMIS-CENT-0001.29", "central.heartbeatIntervalMillis"),
                missing("THEMIS-CENT-0001.30", "passport.maximumLifetimeSeconds"),
                missingBootstrapInput("THEMIS-CENT-0001.31", true),
                missingBootstrapInput("THEMIS-CENT-0001.32", false),
                missing("THEMIS-CENT-0001.33", "database.passwordFile"))
                .map(vector -> DynamicTest.dynamicTest(vector.id() + " Missing " + vector.property(), () -> {
                    Path vectorDirectory = Files.createDirectory(directory.resolve(vector.id().replace('.', '-')));
                    Path valid = validConfiguration(vectorDirectory);
                    Properties values = new Properties();
                    try (var input = Files.newInputStream(valid)) {
                        values.load(input);
                    }
                    if (vector.bootstrapEvidencePresent() != null) {
                        Path initial = secret(vectorDirectory.resolve("initial-repository.json"), "{}");
                        Path evidence = secret(vectorDirectory.resolve("bootstrap-identity.jwt"), "opaque-test-evidence");
                        values.setProperty("bootstrap.initialRepositoryFile", initial.toString());
                        values.setProperty("bootstrap.identityEvidenceFile", evidence.toString());
                        values.remove(vector.bootstrapEvidencePresent()
                                ? "bootstrap.initialRepositoryFile" : "bootstrap.identityEvidenceFile");
                    } else {
                        values.remove(vector.property());
                    }
                    Path incomplete = vectorDirectory.resolve("invalid.properties");
                    try (var output = Files.newOutputStream(incomplete)) {
                        values.store(output, null);
                    }
                    assertThrows(IllegalArgumentException.class, () -> CentralConfiguration.load(incomplete));
                }));
    }

    private static ConfigVector missing(String id, String property) {
        return new ConfigVector(id, property, null);
    }

    private static ConfigVector missingBootstrapInput(String id, boolean bootstrapEvidencePresent) {
        return new ConfigVector(id, "bootstrap initial repository/evidence pair",
                bootstrapEvidencePresent);
    }

    private record ConfigVector(String id, String property, Boolean bootstrapEvidencePresent) {
    }

    private static Path validConfiguration(Path directory) throws IOException {
        Path password = secret(directory.resolve("database.password"), "database-secret");
        Path transportPassword = secret(directory.resolve("transport.password"), "transport-secret");
        Path signingPassword = secret(directory.resolve("signing.password"), "signing-secret");
        Path journalKey = secret(directory.resolve("journal.key"), "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=");
        Path keyStore = secret(directory.resolve("signing.p12"), "placeholder-keystore");
        Path deploymentKey = secret(directory.resolve("deployment-identity.pub"), "deployment-public-key");
        Path bootstrapPolicy = secret(directory.resolve("bootstrap.json"), "{}");
        return properties(directory.resolve("central.properties"), password, transportPassword,
                signingPassword, journalKey, keyStore, deploymentKey, bootstrapPolicy);
    }

    private static Properties readProperties(Path config) throws IOException {
        Properties values = new Properties();
        try (var input = Files.newInputStream(config)) {
            values.load(input);
        }
        return values;
    }

    private static void writeProperties(Path config, Properties values) throws IOException {
        try (var output = Files.newOutputStream(config)) {
            values.store(output, null);
        }
    }

    private static Path properties(Path config, Path databasePassword, Path transportPassword,
                                   Path signingPassword, Path journalKey, Path signingKeyStore,
                                   Path deploymentKey, Path bootstrapPolicy) throws IOException {
        String identity = "oidc:" + "a".repeat(64);
        Files.writeString(config, """
                central.nodeId=central-test
                central.clusterName=themis-test-cluster
                central.heartbeatIntervalMillis=500
                database.jdbcUrl=jdbc:postgresql://localhost/themis?password=dsn-secret
                database.username=themis
                database.passwordFile=%s
                transport.bindAddress=127.0.0.1
                transport.bindPort=7800
                transport.initialHosts=127.0.0.1[7800],127.0.0.1[7801]
                transport.allowedMemberHosts=127.0.0.1/7800,127.0.0.1/7801
                transport.keyStore=%s
                transport.keyStoreType=JCEKS
                transport.passwordFile=%s
                transport.keyAlias=themis-test
                signing.keyStore=%s
                signing.keyStoreType=PKCS12
                signing.passwordFile=%s
                signing.keyAlias=themis-test
                identity.issuer=https://identity.example.invalid/realms/harmonia
                identity.audience=themis-central
                identity.jwksUri=https://identity.example.invalid/realms/harmonia/protocol/openid-connect/certs
                deploymentIdentity.keyId=deployment-test-key
                deploymentIdentity.publicKeyFile=%s
                journal.file=%s/central.journal
                journal.hmacKeyFile=%s
                bootstrap.policyFile=%s
                bootstrap.roleId=role.themis-bootstrap
                bootstrap.identityIds=%s
                satellite.identityBindings=satellite-test=%s
                passport.maximumLifetimeSeconds=7200
                """.formatted(databasePassword, signingKeyStore, transportPassword, signingKeyStore,
                signingPassword, deploymentKey, config.getParent(), journalKey, bootstrapPolicy, identity, identity));
        return config;
    }

    private static Path secret(Path path, String contents) throws IOException {
        Files.writeString(path, contents);
        Files.setPosixFilePermissions(path, Set.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        return path;
    }
}