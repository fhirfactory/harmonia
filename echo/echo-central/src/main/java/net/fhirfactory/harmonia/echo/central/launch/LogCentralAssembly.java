/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.security.spec.X509EncodedKeySpec;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObservation;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObserver;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath;
import net.fhirfactory.harmonia.echo.central.LogCentralRuntime;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteVerificationTrust;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventQueryService;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.echo.central.transport.CentralDomainChannelConfiguration;
import net.fhirfactory.harmonia.echo.central.transport.JGroupsLogCentralReceiver;
import net.fhirfactory.harmonia.echo.central.transport.LogCentralEventAdmission;
import net.fhirfactory.harmonia.echo.central.retrieval.LogRetrievalHttpServer;
import net.fhirfactory.harmonia.themis.central.launch.CentralConfiguration;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.postgresql.ds.PGSimpleDataSource;

/** Composes Echo Central from existing Themis, PostgreSQL and secured JGroups platform services. */
public final class LogCentralAssembly {
    private LogCentralAssembly() {
    }

    /** Creates the runtime without starting it; lifecycle ordering remains owned by {@link LogCentralRuntime}. */
    public static LogCentralRuntime assemble(LogCentralConfiguration configuration,
                                             LogCentralThemisServices themisServices) throws Exception {
        return assemble(configuration, themisServices, EchoOperationalObserver.NO_OP);
    }

    /** Creates Log-Central with the existing attempt listener publishing only safe persistence outcomes. */
    public static LogCentralRuntime assemble(LogCentralConfiguration configuration,
                                             LogCentralThemisServices themisServices,
                                             EchoOperationalObserver operationalObserver) throws Exception {
        Objects.requireNonNull(configuration, "configuration");
        Objects.requireNonNull(themisServices, "themisServices");
        Objects.requireNonNull(operationalObserver, "operationalObserver");
        SigningMaterial signing = signingMaterial(configuration);
        TrustAnchors satelliteTrust = satelliteTrust(configuration);
        SatelliteVerificationTrust admissionTrust = new SatelliteVerificationTrust(satelliteTrust, Map.of(),
                configuration.satelliteCompromisedKeyFingerprints());
        DataSource writer = writerDataSource(configuration);
        Clock clock = Clock.systemUTC();
        LogWireCodec wireCodec = new LogWireCodec();
        SatelliteSourceAttestationVerifier sourceVerifier =
                new SatelliteSourceAttestationVerifier(satelliteTrust, admissionTrust, wireCodec);
        ThemisOperationGate operationGate = new ThemisOperationGate(themisServices.localAuthoriser(),
                operations(), clock);
        LogCentralPersistenceService persistence = new LogCentralPersistenceService(writer,
                configuration.persistenceCapacity(), configuration.persistenceBatchSize(),
                configuration.persistenceWriters(), configuration.persistenceRetryDelay(), clock,
                attempt -> operationalObserver.observe(new EchoOperationalObservation(
                        EchoOperationalPath.PERSISTENCE, attempt.outcome())), themisServices.lossEvidenceVerifier());
        LogCentralEventAdmission admission = new LogCentralEventAdmission(persistence, operationGate,
                themisServices.servicePassport(), sourceVerifier);
        EnumMap<DeliveryDomain, CentralDomainChannelConfiguration> domains = new EnumMap<>(DeliveryDomain.class);
        domains.putAll(configuration.deliveryChannels());
        JGroupsLogCentralReceiver receiver = new JGroupsLogCentralReceiver(configuration.centralNodeId(), domains,
                wireCodec, clock, signing.privateKey(), satelliteTrust, admission::admit);

        return new LogCentralRuntime(persistence, receiver,
                () -> createViewer(configuration, operationGate, clock, satelliteTrust), operationalObserver);
    }

    private static LogCentralRuntime.ViewerAttempt createViewer(LogCentralConfiguration configuration,
            ThemisOperationGate operationGate, Clock clock, TrustAnchors satelliteTrust)
            throws Exception {
        LogCentralConfiguration.ViewerConfigurationAttempt attempt = configuration.refreshViewerConfiguration();
        if (attempt.configuration().isEmpty()) {
            return LogCentralRuntime.ViewerAttempt.unavailable(attempt.reasonCode());
        }
        LogCentralViewerConfiguration viewerConfiguration = attempt.configuration().orElseThrow();
        RecoverableReaderDataSource reader = readerDataSource(viewerConfiguration);
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
        PassportCodec passportCodec = new PassportCodec(json);
        CentralManagementMessageCodec managementCodec = new CentralManagementMessageCodec(json, repositoryCodec,
                passportCodec);
        JGroupsCentralManagementClient managementClient = new JGroupsCentralManagementClient(
                viewerConfiguration.managementMemberId(), viewerConfiguration.managementCentralId(),
                viewerConfiguration.managementClusterName(), viewerConfiguration.managementTransport(),
                managementCodec, viewerConfiguration.managementRequestTimeout());
        SatelliteVerificationTrust verificationTrust = persistedVerificationTrust(configuration, satelliteTrust);
        SatelliteSourceAttestationVerifier retrievalVerifier = new SatelliteSourceAttestationVerifier(
                satelliteTrust, verificationTrust, new LogWireCodec());
        LogEventQueryService queryService = new LogEventQueryService(reader,
                viewerConfiguration.retrievalMaximumResults(), viewerConfiguration.retrievalMaximumTimeRange(),
                retrievalVerifier);
        LogRetrievalHttpServer retrieval = new LogRetrievalHttpServer(viewerConfiguration.retrievalBindAddress(),
                managementClient, operationGate, viewerConfiguration.operatorPassportLifetime(), queryService, clock);
        LogCentralRuntime.Lifecycle lifecycle = new LogCentralRuntime.Lifecycle() {
            private volatile boolean started;

            @Override
            public void start() throws Exception {
                reader.verifyLogin();
                managementClient.start();
                retrieval.start();
                started = true;
            }

            @Override
            public boolean functional() {
                return started && reader.functional();
            }

            @Override
            public void recover() throws Exception {
                reader.refreshCredential();
            }

            @Override
            public String unavailableReasonCode() {
                return reader.credentialRejected()
                        ? LogCentralRuntime.ViewerAttempt.READER_UNAVAILABLE
                        : LogCentralRuntime.ViewerAttempt.START_FAILED;
            }

            @Override
            public void close() {
                retrieval.close();
                managementClient.close();
            }
        };
        return LogCentralRuntime.ViewerAttempt.available(lifecycle);
    }

    private static InfrastructureOperationCatalogue operations() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        return new InfrastructureOperationCatalogue(new AuthorisationDictionaryGenerator(json,
                new PolicyRepositoryCodec(json), new PolicyValidator()));
    }

    private static DataSource writerDataSource(LogCentralConfiguration configuration) throws IOException {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL(configuration.jdbcUrl());
        source.setUser(configuration.jdbcUser());
        source.setPassword(CentralConfiguration.readSecret(configuration.jdbcPasswordFile()));
        source.setConnectTimeout(5);
        source.setSocketTimeout(10);
        return source;
    }

    private static RecoverableReaderDataSource readerDataSource(LogCentralViewerConfiguration configuration)
            throws IOException {
        return new RecoverableReaderDataSource(createReaderDataSource(configuration),
                () -> createReaderDataSource(configuration));
    }

    private static PGSimpleDataSource createReaderDataSource(LogCentralViewerConfiguration configuration)
            throws IOException {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL(configuration.retrievalJdbcUrl());
        source.setUser(configuration.retrievalJdbcUser());
        source.setPassword(CentralConfiguration.readSecret(configuration.retrievalJdbcPasswordFile()));
        source.setConnectTimeout(5);
        source.setSocketTimeout(10);
        return source;
    }

    private static SigningMaterial signingMaterial(LogCentralConfiguration configuration) throws Exception {
        char[] password = CentralConfiguration.readSecret(configuration.signingPasswordFile()).toCharArray();
        try (var input = Files.newInputStream(configuration.signingKeyStore())) {
            KeyStore store = KeyStore.getInstance(configuration.signingKeyStoreType());
            store.load(input, password);
            Key key = store.getKey(configuration.signingAlias(), password);
            Certificate certificate = store.getCertificate(configuration.signingAlias());
            if (!(key instanceof PrivateKey privateKey) || certificate == null
                    || !isEd25519(privateKey.getAlgorithm()) || !isEd25519(certificate.getPublicKey().getAlgorithm())) {
                throw new IllegalArgumentException("configured Central signing alias must contain an Ed25519 key pair");
            }
            PublicKey publicKey = certificate.getPublicKey();
            Ed25519SignatureService signatures = new Ed25519SignatureService();
            byte[] challenge = "HARMONIA_ECHO_NODE_KEY_CHECK_V1".getBytes(StandardCharsets.US_ASCII);
            byte[] signature = signatures.sign(privateKey, "HARMONIA.ECHO.KEY-CHECK.V1",
                    configuration.signingAlias(), challenge);
            try {
                if (!signatures.verify(publicKey, "HARMONIA.ECHO.KEY-CHECK.V1",
                        configuration.signingAlias(), challenge, signature)) {
                    throw new IllegalArgumentException("configured Central Ed25519 key pair does not match");
                }
            } finally {
                Arrays.fill(signature, (byte) 0);
            }
            return new SigningMaterial(privateKey, publicKey);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static TrustAnchors satelliteTrust(LogCentralConfiguration configuration) throws Exception {
        Map<String, PublicKey> keys = new TreeMap<>();
        for (Map.Entry<String, java.nio.file.Path> entry : configuration.satelliteTrustKeyFiles().entrySet()) {
            keys.put(entry.getKey(), satellitePublicKey(entry.getValue()));
        }
        return new TrustAnchors(keys);
    }

    /** Loads retained keys for Retrieval only, falling back to current anchors when historical material is unavailable. */
    static SatelliteVerificationTrust persistedVerificationTrust(LogCentralConfiguration configuration,
                                                                  TrustAnchors currentTrust) {
        Map<String, List<PublicKey>> historical = new TreeMap<>();
        try {
            Map<String, List<java.nio.file.Path>> keyFiles = configuration.refreshHistoricalVerificationKeyFiles()
                    .configuration().orElseThrow();
            for (Map.Entry<String, List<java.nio.file.Path>> entry : keyFiles.entrySet()) {
                List<PublicKey> keys = new ArrayList<>();
                for (java.nio.file.Path path : entry.getValue()) {
                    keys.add(satellitePublicKey(path));
                }
                historical.put(entry.getKey(), List.copyOf(keys));
            }
            return new SatelliteVerificationTrust(currentTrust, historical,
                    configuration.satelliteCompromisedKeyFingerprints());
        } catch (Exception historicalUnavailable) {
            return new SatelliteVerificationTrust(currentTrust, Map.of(),
                    configuration.satelliteCompromisedKeyFingerprints());
        }
    }

    private static PublicKey satellitePublicKey(java.nio.file.Path path) throws Exception {
        byte[] source = Files.readAllBytes(path);
        if (source.length == 0 || source.length > 16_384) {
            Arrays.fill(source, (byte) 0);
            throw new IOException("configured Satellite public key file has an invalid size");
        }
        byte[] encoded = decodePublicKey(source);
        Arrays.fill(source, (byte) 0);
        try {
            PublicKey key = KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(encoded));
            if (!isEd25519(key.getAlgorithm())) {
                throw new IllegalArgumentException("Satellite trust anchor is not an Ed25519 public key");
            }
            return key;
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    private static byte[] decodePublicKey(byte[] source) {
        String text = new String(source, StandardCharsets.US_ASCII).strip();
        if (text.startsWith("-----BEGIN PUBLIC KEY-----") && text.endsWith("-----END PUBLIC KEY-----")) {
            text = text.substring("-----BEGIN PUBLIC KEY-----".length(),
                    text.length() - "-----END PUBLIC KEY-----".length()).replaceAll("\\s", "");
            return Base64.getDecoder().decode(text);
        }
        return source.clone();
    }

    private static boolean isEd25519(String algorithm) {
        return "ED25519".equalsIgnoreCase(algorithm) || "EDDSA".equalsIgnoreCase(algorithm);
    }

    private record SigningMaterial(PrivateKey privateKey, PublicKey publicKey) {
    }
}
