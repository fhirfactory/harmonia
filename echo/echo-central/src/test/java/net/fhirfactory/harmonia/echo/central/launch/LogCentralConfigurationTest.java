/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.central.provenance.LegacyTestAttestations;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteVerificationTrust;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Validates protected Echo Central deployment inputs without needing a live database or JGroups cluster. */
class LogCentralConfigurationTest {
    @Test
    void loadsBoundedDeploymentAndRedactsDatabaseEndpoint(@TempDir Path directory) throws Exception {
        Fixture fixture = fixture(directory);

        LogCentralConfiguration configuration = LogCentralConfiguration.load(fixture.configurationFile());

        assertEquals(2, configuration.deliveryChannels().size());
        assertEquals(2, configuration.persistenceWriters());
        assertEquals(1, configuration.satelliteHistoricalVerificationKeyFiles().get(
                "123e4567-e89b-42d3-a456-426614174001").size());
        assertEquals(Set.of("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"),
                configuration.satelliteCompromisedKeyFingerprints());
        assertTrue(configuration.viewerConfigurationAttempt().configuration().isPresent());
        assertEquals("AVAILABLE", configuration.viewerConfigurationAttempt().reasonCode());
        assertTrue(configuration.toString().contains("databaseEndpoints=redacted"));
        assertFalse(configuration.toString().contains("postgresql://db.example.internal"));
        assertFalse(configuration.toString().contains("secret-value"));
    }

    @Test
    void rejectsGroupReadableCredentialFiles(@TempDir Path directory) throws Exception {
        Fixture fixture = fixture(directory);
        Files.setPosixFilePermissions(fixture.jdbcPasswordFile(),
                EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE,
                        PosixFilePermission.GROUP_READ));

        assertThrows(IOException.class, () -> LogCentralConfiguration.load(fixture.configurationFile()));
    }

    @Test
    void rejectsNonV4CentralIdentity(@TempDir Path directory) throws Exception {
        Fixture fixture = fixture(directory);
        String configuration = Files.readString(fixture.configurationFile())
                .replace(fixture.centralNodeId().toString(), "123e4567-e89b-12d3-a456-426614174002");
        Files.writeString(fixture.configurationFile(), configuration);

        assertThrows(IllegalArgumentException.class, () -> LogCentralConfiguration.load(fixture.configurationFile()));
    }

    @Test
    void missingHistoricalVerificationKeyDoesNotPreventEssentialConfiguration(@TempDir Path directory)
            throws Exception {
        Fixture fixture = fixture(directory);
        Files.delete(fixture.satelliteHistoricalPublicKey());

        LogCentralConfiguration configuration = LogCentralConfiguration.load(fixture.configurationFile());

        assertEquals(2, configuration.deliveryChannels().size());
        assertTrue(configuration.viewerConfigurationAttempt().configuration().isPresent());
        assertTrue(configuration.refreshHistoricalVerificationKeyFiles().configuration().isEmpty());
    }

    @Test
    void malformedHistoricalKeyFallsBackToCurrentOnlyAndRejectsRetiredSignatures(@TempDir Path directory)
            throws Exception {
        Fixture fixture = fixture(directory);
        Files.writeString(fixture.satelliteHistoricalPublicKey(), "malformed historical key bytes");
        LogCentralConfiguration configuration = LogCentralConfiguration.load(fixture.configurationFile());
        UUID origin = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
        var currentKey = LegacyTestAttestations.keyPair(origin);
        TrustAnchors currentTrust = new TrustAnchors(Map.of(origin.toString(), currentKey.getPublic()));

        SatelliteVerificationTrust verificationTrust = LogCentralAssembly.persistedVerificationTrust(
                configuration, currentTrust);
        assertEquals(List.of(currentKey.getPublic()), verificationTrust.persistedVerificationKeys(origin));

        var event = new LogEventFactory(origin, Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC))
                .create(LogSeverity.INFO, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                        LogClassification.APPLICATION_EVENT);
        UUID legacyCorrelation = UUID.fromString("123e4567-e89b-42d3-a456-426614174004");
        var retiredKey = LegacyTestAttestations.keyPair(UUID.fromString("123e4567-e89b-42d3-a456-426614174003"));
        var legacyAttestation = LegacyTestAttestations.signLegacy(event, legacyCorrelation, retiredKey);
        SatelliteSourceAttestationVerifier verifier = new SatelliteSourceAttestationVerifier(currentTrust,
                verificationTrust, new LogWireCodec());
        assertFalse(verifier.verifiesLegacy(event, legacyCorrelation, legacyAttestation));

        String compromisedConfigurationText = Files.readString(fixture.configurationFile())
                .replace("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                        SatelliteVerificationTrust.fingerprint(currentKey.getPublic()));
        Files.writeString(fixture.configurationFile(), compromisedConfigurationText);
        LogCentralConfiguration compromisedConfiguration = LogCentralConfiguration.load(fixture.configurationFile());
        assertThrows(IllegalArgumentException.class, () -> LogCentralAssembly.persistedVerificationTrust(
                compromisedConfiguration, currentTrust));
    }

    private static Fixture fixture(Path directory) throws IOException {
        UUID centralId = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
        UUID satelliteId = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
        Path jdbcPassword = privateFile(directory.resolve("jdbc.password"), "secret-value");
        Path retrievalPassword = privateFile(directory.resolve("retrieval.password"), "reader-secret-value");
        Path syncPassword = privateFile(directory.resolve("sync.password"), "secret-value");
        Path asyncPassword = privateFile(directory.resolve("async.password"), "secret-value");
        Path managementPassword = privateFile(directory.resolve("management.password"), "secret-value");
        Path signingPassword = privateFile(directory.resolve("signing.password"), "secret-value");
        Path syncKeyStore = privateFile(directory.resolve("sync.jceks"), "not-loaded-by-config");
        Path asyncKeyStore = privateFile(directory.resolve("async.jceks"), "not-loaded-by-config");
        Path managementKeyStore = privateFile(directory.resolve("management.jceks"), "not-loaded-by-config");
        Path signingKeyStore = privateFile(directory.resolve("signing.p12"), "not-loaded-by-config");
        Path satellitePublicKey = directory.resolve("satellite-public.pem");
        Files.writeString(satellitePublicKey, "public key fixture");
        Path satelliteHistoricalPublicKey = directory.resolve("satellite-retired-public.pem");
        Files.writeString(satelliteHistoricalPublicKey, "retired public key fixture");
        Path properties = directory.resolve("echo-central.properties");
        String content = """
                central.nodeId=%s
                retrieval.bindAddress=127.0.0.1
                retrieval.port=8098
                database.jdbcUrl=jdbc:postgresql://db.example.internal:5432/harmonia
                database.username=echo_log_writer
                database.passwordFile=%s
                retrieval.database.jdbcUrl=jdbc:postgresql://db.example.internal:5432/harmonia
                retrieval.database.username=echo_log_reader
                retrieval.database.passwordFile=%s
                retrieval.maximumResults=1000
                retrieval.maximumTimeRangeSeconds=86400
                persistence.capacity=128
                persistence.batchSize=16
                persistence.writers=2
                persistence.retryDelayMillis=1000
                signing.keyStore=%s
                signing.keyStoreType=PKCS12
                signing.passwordFile=%s
                signing.keyAlias=%s
                signing.satelliteTrustAnchors=%s=%s
                signing.satelliteHistoricalVerificationKeys=%s=%s
                signing.satelliteCompromisedKeyFingerprints=0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef
                jgroups.synchronous.clusterName=Log-Event-Synchronous
                jgroups.synchronous.bindAddress=127.0.0.1
                jgroups.synchronous.bindPort=7801
                jgroups.synchronous.initialHosts=127.0.0.1[7801]
                jgroups.synchronous.allowedMemberHosts=127.0.0.1/7801
                jgroups.synchronous.keyStore=%s
                jgroups.synchronous.keyStoreType=JCEKS
                jgroups.synchronous.passwordFile=%s
                jgroups.synchronous.keyAlias=echo-sync
                jgroups.asynchronous.clusterName=Log-Event-Asynchronous
                jgroups.asynchronous.bindAddress=127.0.0.1
                jgroups.asynchronous.bindPort=7802
                jgroups.asynchronous.initialHosts=127.0.0.1[7802]
                jgroups.asynchronous.allowedMemberHosts=127.0.0.1/7802
                jgroups.asynchronous.keyStore=%s
                jgroups.asynchronous.keyStoreType=JCEKS
                jgroups.asynchronous.passwordFile=%s
                jgroups.asynchronous.keyAlias=echo-async
                themis.memberId=echo-central-retrieval
                themis.centralNodeId=themis-central-001
                themis.clusterName=Themis-Central-Management
                themis.requestTimeoutMillis=3000
                themis.operatorPassportLifetimeSeconds=120
                themis.transport.bindAddress=127.0.0.1
                themis.transport.bindPort=7901
                themis.transport.initialHosts=127.0.0.1[7901]
                themis.transport.allowedMemberHosts=127.0.0.1/7901
                themis.transport.keyStore=%s
                themis.transport.keyStoreType=JCEKS
                themis.transport.passwordFile=%s
                themis.transport.keyAlias=themis-management
                """.formatted(centralId, jdbcPassword, retrievalPassword, signingKeyStore, signingPassword, centralId,
                satelliteId, satellitePublicKey, satelliteId, satelliteHistoricalPublicKey, syncKeyStore,
                syncPassword, asyncKeyStore, asyncPassword,
                managementKeyStore, managementPassword);
        Files.writeString(properties, content);
        return new Fixture(properties, jdbcPassword, centralId, satelliteHistoricalPublicKey);
    }

    private static Path privateFile(Path path, String content) throws IOException {
        Files.writeString(path, content);
        Files.setPosixFilePermissions(path, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        return path;
    }

    private record Fixture(Path configurationFile, Path jdbcPasswordFile, UUID centralNodeId,
                           Path satelliteHistoricalPublicKey) {
    }
}
