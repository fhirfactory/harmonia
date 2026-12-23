/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch;

import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.EssentialOperation;
import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.security.cert.Certificate;
import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.repository.PolicyRepositoryManagement;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapOperationRequestFactory;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapRoleEligibilityProvisioner;
import net.fhirfactory.harmonia.themis.central.bootstrap.ThemisBootstrapRepositoryLoader;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.distribution.JGroupsCentralNode;
import net.fhirfactory.harmonia.themis.central.distribution.JdbcCentralAuthoritySnapshotReader;
import net.fhirfactory.harmonia.themis.central.distribution.PolicyBasedSatelliteControlAuthorizer;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.identity.OidcJwtVerifier;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.journal.SourceJournal;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementEndpoint;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.operation.PostgresMemberProbe;
import net.fhirfactory.harmonia.themis.central.operation.RepositoryAuthorityProbe;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.PolicyBasedRepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryManagementService;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertionVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.postgresql.ds.PGSimpleDataSource;

/**
 * Assembles one production Central process from explicit configuration and existing module-owned services. External
 * audit and processing-permission ports come from one explicit host or standalone discovery; missing permission is never promoted to
 * an implicit grant, while missing audit capture makes all audited management operations fail closed.
 */
public final class CentralAssembly {
    private CentralAssembly() {
    }

    /**
     * Constructs and starts the Central runtime after validating its keystore, persisted repository and external gates.
     *
     * @param configuration validated deployment configuration
     * @return started runtime owning the secure JGroups node and lifecycle services
     * @throws Exception if a configuration, durable authority, trust or transport prerequisite is unavailable
     * @throws NullPointerException if configuration is {@code null}
     */
    public static CentralRuntime start(CentralConfiguration configuration) throws Exception {
        return assemble(configuration, null);
    }

    /**
     * Start within a trusted host. Bind all four dependencies together without consulting
     * process-wide providers. A missing binding prevents startup, including during recovery.
     */
    public static CentralRuntime startHosted(CentralConfiguration configuration, CentralHostBindings host)
            throws Exception {
        return assemble(configuration, java.util.Objects.requireNonNull(host, "host"));
    }

    /** Both launch paths use the same owner-controlled journal, repository and operational gates. */
    private static CentralRuntime assemble(CentralConfiguration configuration, CentralHostBindings host)
            throws Exception {
        java.util.Objects.requireNonNull(configuration, "configuration");
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
        PolicyValidator policyValidator = new PolicyValidator(java.util.Set.of(configuration.bootstrapRoleId()));
        DataSource dataSource = dataSource(configuration);
        JdbcPolicyRepositoryStore repositoryStore = new JdbcPolicyRepositoryStore(dataSource);
        JdbcPassportLedger passportLedger = new JdbcPassportLedger(dataSource);
        JdbcIdentityRoleEligibility roleEligibility = new JdbcIdentityRoleEligibility(dataSource);
        repositoryStore.initialize();
        passportLedger.initialize();
        roleEligibility.initialize();

        SigningMaterial signing = signingMaterial(configuration);
        IdentityEvidenceVerifier identityVerifier = new OidcJwtVerifier(configuration.identityIssuer(),
                configuration.identityAudience(), configuration.identityJwksUri(), HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build(), json, Clock.systemUTC());
        prepareJournalDirectory(configuration.journalFile());
        var custody = new FileOccurrenceJournal(configuration.journalFile(), readHmacKey(configuration), json);
        OccurrenceJournal journal;
        java.util.Optional<MandatoryAuditCapture> auditProvider;
        ProcessingPermissionSource processingPermission;
        ControlSignalSink controlSignals;
        if (host == null) {
            journal = exactlyOne(SourceJournal.Identity.class)
                    .<OccurrenceJournal>map(identity -> new SourceJournal(custody,
                            identity.authenticatedOrigin(configuration.centralNodeId()), Clock.systemUTC()))
                    .orElse(custody);
            auditProvider = exactlyOne(MandatoryAuditCapture.class);
            processingPermission = requiredProcessingPermission();
            controlSignals = controlSignalSink();
        } else {
            var source = new SourceJournal(custody, host.identity().authenticatedOrigin(configuration.centralNodeId()),
                    Clock.systemUTC());
            journal = source;
            auditProvider = java.util.Optional.of(host.capture().apply(source));
            processingPermission = host.permissions();
            controlSignals = host.signals();
        }
        MandatoryAuditCapture auditCapture = auditProvider.orElse(occurrence -> false);

        InfrastructureOperationCatalogue catalogue = new InfrastructureOperationCatalogue(
                new AuthorisationDictionaryGenerator(json, repositoryCodec, policyValidator));
        CentralOperationPolicy operationPolicy = new CentralOperationPolicy(catalogue, policyValidator,
                Clock.systemUTC(), configuration.centralNodeId(), configuration.satelliteIdentityBindings().keySet());
        BootstrapOperationRequestFactory bootstrapRequests = new BootstrapOperationRequestFactory(
                configuration.centralNodeId(), Clock.systemUTC());
        PolicyRepositoryContent bootstrapPolicy = repositoryCodec.decode(readBounded(configuration.bootstrapPolicyFile()));
        BootstrapAuthority bootstrapAuthority = new BootstrapAuthority(identityVerifier,
                configuration.bootstrapIdentityIds(), bootstrapPolicy, configuration.bootstrapRoleId(),
                bootstrapRequests.adjudicator(policyValidator), repositoryStore, repositoryCodec, policyValidator,
                journal, controlSignals,
                processingPermission, Clock.systemUTC());
        var committedRepository = repositoryStore.latestCommitted();
        var effectiveRepository = repositoryStore.current();
        if (committedRepository.isEmpty() || effectiveRepository.isEmpty()) {
            boolean freshRepository = committedRepository.isEmpty();
            if (!freshRepository && committedRepository.get().revision().number() != 1) {
                throw new BootstrapEligibilityUnresolvedException(committedRepository.get().operationId(),
                        committedRepository.get().revision().number(),
                        "only the restricted initial Bootstrap revision can be reconciled at startup");
            }
            if (configuration.initialRepositoryFile() == null
                    || configuration.bootstrapIdentityEvidenceFile() == null
                    || (freshRepository && configuration.initialRoleAssignments().isEmpty())) {
                if (!freshRepository) {
                    throw new BootstrapEligibilityUnresolvedException(committedRepository.get().operationId(),
                            committedRepository.get().revision().number(),
                            "protected repository and restricted actor evidence are required to reconcile it");
                }
                throw new IllegalStateException("empty Central store requires protected Bootstrap repository, actor "
                        + "evidence and initial Role assignments");
            }
            PolicyRepositoryContent initialRepository = repositoryCodec.decode(
                    readBounded(configuration.initialRepositoryFile()));
            String bootstrapEvidence = CentralConfiguration.readIdentityEvidence(
                    configuration.bootstrapIdentityEvidenceFile());
            new ThemisBootstrapRepositoryLoader(bootstrapAuthority, repositoryStore, repositoryCodec,
                    policyValidator, journal, auditCapture, controlSignals, Clock.systemUTC()).loadInitial(
                    initialRepository, freshRepository ? UUID.randomUUID() : committedRepository.get().operationId(),
                    bootstrapEvidence, bootstrapRequests.initialRepositoryLoadRequest());
            if (freshRepository || !configuration.initialRoleAssignments().isEmpty()) {
                BootstrapRoleEligibilityProvisioner roleProvisioner = new BootstrapRoleEligibilityProvisioner(
                        identityVerifier, bootstrapAuthority, roleEligibility, repositoryStore, repositoryCodec,
                        policyValidator, journal, controlSignals, Clock.systemUTC());
                for (CentralConfiguration.BootstrapRoleAssignment assignment : configuration.initialRoleAssignments()) {
                    roleProvisioner.provision(bootstrapEvidence,
                            CentralConfiguration.readIdentityEvidence(assignment.identityEvidenceFile()),
                            assignment.roleId(), bootstrapRequests.roleEligibilityGrantRequest());
                }
            }
        } else if (configuration.initialRepositoryFile() != null
                || configuration.bootstrapIdentityEvidenceFile() != null
                || !configuration.initialRoleAssignments().isEmpty()) {
            throw new IllegalStateException("fresh-store Bootstrap inputs are valid only for an empty repository store");
        }
        try {
            bootstrapAuthority.completeBootstrap();
        } catch (IllegalStateException permissionWithheld) {
            if (bootstrapAuthority.state() != net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState.BOOTSTRAP
                    || processingPermissionGranted(processingPermission)) {
                throw permissionWithheld;
            }
        }
        verifiedCurrentRepository(repositoryStore, repositoryCodec, policyValidator);

        RepositoryAuthorityProbe repositoryProbe = new RepositoryAuthorityProbe(repositoryStore, repositoryCodec,
                policyValidator, memberProbes(configuration));
        CentralOperationalGate operationalGate = new CentralOperationalGate(bootstrapAuthority, processingPermission,
                auditProvider.isPresent(), repositoryProbe::health, controlSignals);
        operationalGate.completeStartup();
        Ed25519SignatureService signatures = new Ed25519SignatureService();
        PassportCodec passportCodec = new PassportCodec(json);
        PassportSigner passportSigner = new PassportSigner(signing.privateKey(), configuration.signingAlias(),
                passportCodec, signatures);
        TrustAnchors trustAnchors = new TrustAnchors(Map.of(configuration.signingAlias(), signing.publicKey()));
        PassportVerifier passportVerifier = new PassportVerifier(() -> trustAnchors, passportCodec, signatures,
                passportLedger, Clock.systemUTC());
        TrustAnchors deploymentTrust = new TrustAnchors(Map.of(configuration.deploymentIdentityKeyId(),
                deploymentPublicKey(configuration)));
        DeploymentIdentityAssertionVerifier deploymentIdentityVerifier = new DeploymentIdentityAssertionVerifier(
                () -> deploymentTrust, configuration.bootstrapIdentityIds(), json, signatures, Clock.systemUTC(),
                Duration.ofMinutes(2), Duration.ofSeconds(15));
        PolicyRepositoryManagement management = new PolicyRepositoryManagementService(repositoryStore,
                repositoryCodec, policyValidator, passportVerifier,
                new PolicyBasedRepositoryOperationAuthorizer(operationPolicy.adjudicator(), operationPolicy),
                new SnapshotSigner(signing.privateKey(), configuration.signingAlias(), repositoryCodec,
                        policyValidator, signatures), auditCapture, controlSignals);
        PassportAuthority passports = new PassportService(identityVerifier, roleEligibility, repositoryStore,
                repositoryCodec, policyValidator, passportLedger, passportSigner, passportVerifier, auditCapture,
                controlSignals, Clock.systemUTC(), Duration.ofSeconds(configuration.maximumPassportLifetimeSeconds()));
        IdentityRoleAssignmentService roleAssignments = new IdentityRoleAssignmentService(roleEligibility,
                repositoryStore, repositoryCodec, policyValidator,
                passportVerifier, new PolicyBasedRepositoryOperationAuthorizer(operationPolicy.adjudicator(),
                operationPolicy), auditCapture, controlSignals, Clock.systemUTC(), operationalGate);
        PolicyRepositoryManagement guardedRepositoryManagement =
                new OperationalRepositoryManagement(management, operationalGate);
        PassportAuthority guardedPassportAuthority = new OperationalPassportAuthority(passports, operationalGate);
        CentralManagementEndpoint managementEndpoint = new CentralManagementEndpoint(configuration.centralNodeId(),
                new CentralManagementMessageCodec(json, repositoryCodec, passportCodec), guardedRepositoryManagement,
                guardedPassportAuthority, roleAssignments, operationalGate, passportVerifier, repositoryStore,
                repositoryCodec, operationPolicy, deploymentIdentityVerifier);

        CentralHeartbeatCodec heartbeatCodec = new CentralHeartbeatCodec(json);
        JGroupsCentralNode node = new JGroupsCentralNode(configuration.centralNodeId(), configuration.clusterName(),
                configuration.transport(), new SatelliteControlMessageCodec(json, heartbeatCodec), identityVerifier,
                new PolicyBasedSatelliteControlAuthorizer(roleEligibility, operationPolicy,
                        configuration.satelliteIdentityBindings()), repositoryCodec, policyValidator,
                new JdbcCentralAuthoritySnapshotReader(dataSource),
                new SnapshotSigner(signing.privateKey(), configuration.signingAlias(), repositoryCodec,
                        policyValidator, signatures),
                new CentralHeartbeatSigner(signing.privateKey(), configuration.signingAlias(), heartbeatCodec,
                        signatures), Clock.systemUTC(), Duration.ofMillis(configuration.heartbeatIntervalMillis()),
                operationalGate, managementEndpoint);
        try {
            node.start();
        } catch (Exception failure) {
            operationalGate.fail();
            node.close();
            throw failure;
        }
        return new CentralRuntime(configuration.centralNodeId(), node, operationalGate,
                guardedRepositoryManagement, guardedPassportAuthority, roleAssignments);
    }

    private static DataSource dataSource(CentralConfiguration configuration) throws IOException {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL(configuration.jdbcUrl());
        source.setUser(configuration.jdbcUser());
        source.setPassword(CentralConfiguration.readSecret(configuration.jdbcPasswordFile()));
        source.setConnectTimeout(5);
        source.setSocketTimeout(10);
        return source;
    }

    /** Builds bounded, member-specific read-only probes using the configured PostgreSQL credentials. */
    private static List<PostgresMemberProbe> memberProbes(CentralConfiguration configuration) throws IOException {
        if (configuration.memberJdbcUrls().isEmpty()) {
            return List.of();
        }
        String password = CentralConfiguration.readSecret(configuration.jdbcPasswordFile());
        return configuration.memberJdbcUrls().stream().map(url -> {
            PGSimpleDataSource source = new PGSimpleDataSource();
            source.setURL(url);
            source.setUser(configuration.jdbcUser());
            source.setPassword(password);
            source.setConnectTimeout(3);
            source.setSocketTimeout(3);
            return new PostgresMemberProbe(source);
        }).toList();
    }

    private static PolicyRepositoryContent verifiedCurrentRepository(JdbcPolicyRepositoryStore store,
                                                                      PolicyRepositoryCodec codec,
                                                                      PolicyValidator validator) {
        var stored = store.current().orElseThrow(() ->
                new CentralAccessDeniedException("persisted repository must be initialized before Central starts"));
        PolicyRepositoryContent content = codec.decode(stored.canonicalContent());
        if (!validator.validate(content).valid() || !codec.sha256(content).equals(stored.revision().contentSha256())) {
            throw new IllegalStateException("persisted repository authority failed validation");
        }
        return content;
    }


    private static SigningMaterial signingMaterial(CentralConfiguration configuration) throws Exception {
        String password = CentralConfiguration.readSecret(configuration.signingPasswordFile());
        char[] chars = password.toCharArray();
        try (var input = Files.newInputStream(configuration.signingKeyStore())) {
            KeyStore store = KeyStore.getInstance(configuration.signingKeyStoreType());
            store.load(input, chars);
            Key key = store.getKey(configuration.signingAlias(), chars);
            Certificate certificate = store.getCertificate(configuration.signingAlias());
            if (!(key instanceof PrivateKey privateKey) || certificate == null) {
                throw new IllegalArgumentException("configured signing alias must contain a private key and certificate");
            }
            return new SigningMaterial(privateKey, certificate.getPublicKey());
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    private static byte[] readHmacKey(CentralConfiguration configuration) throws IOException {
        Path keyFile = configuration.journalKeyFile();
        String key = CentralConfiguration.readSecret(keyFile);
        byte[] bytes = java.util.Base64.getDecoder().decode(key);
        if (bytes.length < 32 || bytes.length > 128) {
            Arrays.fill(bytes, (byte) 0);
            throw new IOException("journal HMAC key material has an invalid length");
        }
        return bytes;
    }

    private static PublicKey deploymentPublicKey(CentralConfiguration configuration) throws Exception {
        byte[] encoded = java.util.Base64.getDecoder().decode(
                CentralConfiguration.readSecret(configuration.deploymentIdentityTrustFile()));
        try {
            return KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(encoded));
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    private static byte[] readBounded(Path path) throws IOException {
        long length = Files.size(path);
        if (length <= 0 || length > 12L * 1024 * 1024) {
            throw new IOException("bootstrap policy file is empty or exceeds its configured size bound");
        }
        return Files.readAllBytes(path);
    }

    private static void prepareJournalDirectory(Path journalFile) throws IOException {
        Path directory = journalFile.getParent();
        if (directory == null) {
            throw new IOException("journal file has no parent directory");
        }
        Files.createDirectories(directory);
        Files.setPosixFilePermissions(directory, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE));
    }


    private static ProcessingPermissionSource requiredProcessingPermission() {
        return exactlyOne(ProcessingPermissionSource.class).orElse(() -> false);
    }

    private static boolean processingPermissionGranted(ProcessingPermissionSource source) {
        try {
            return source.mayProcess();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static ControlSignalSink controlSignalSink() {
        return exactlyOne(ControlSignalSink.class).orElse((signal, reason) ->
                System.err.println("THEMIS_CONTROL_SIGNAL_REQUESTED signal=" + signal + " reason=" + reason));
    }

    private static <T> java.util.Optional<T> exactlyOne(Class<T> serviceType) {
        var providers = ServiceLoader.load(serviceType).stream().map(ServiceLoader.Provider::get).toList();
        if (providers.size() > 1) {
            throw new IllegalStateException("multiple providers are installed for " + serviceType.getSimpleName());
        }
        return providers.stream().findFirst();
    }

    /** Keep the matching private and public signing keys local to this Central assembly. */
    private record SigningMaterial(PrivateKey privateKey, PublicKey publicKey) {
    }

    /** Check current operational authority before delegating repository mutations and reads. */
    private record OperationalRepositoryManagement(PolicyRepositoryManagement delegate,
                                                   CentralOperationalGate gate)
            implements PolicyRepositoryManagement {
        /** Withhold repository changes while normal processing is restricted. */
        @Override
        public net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision load(
                PolicyRepositoryContent content, java.util.UUID operationId, long expectedCurrentRevision,
                net.fhirfactory.harmonia.model.core.security.passport.SignedPassport actor) {
            requireOperational(gate);
            return delegate.load(content, operationId, expectedCurrentRevision, actor);
        }

        /** Apply the snapshot-specific gate before accessing effective policy. */
        @Override
        public net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot currentSnapshot(
                net.fhirfactory.harmonia.model.core.security.passport.SignedPassport requester) {
            requireEssential(gate, EssentialOperation.POLICY_SNAPSHOT);
            return delegate.currentSnapshot(requester);
        }
    }

    /** Separate routine Passport operations from individually permitted recovery actions. */
    private record OperationalPassportAuthority(PassportAuthority delegate, CentralOperationalGate gate)
            implements PassportAuthority {
        /** Require normal processing before issuing a new Passport. */
        @Override
        public net.fhirfactory.harmonia.model.core.security.passport.SignedPassport issue(
                String identityEvidence, String selectedRoleId, Duration lifetime) {
            requireOperational(gate);
            return delegate.issue(identityEvidence, selectedRoleId, lifetime);
        }

        /** Check permission for renewal before invoking the Passport authority. */
        @Override
        public net.fhirfactory.harmonia.model.core.security.passport.SignedPassport renew(
                net.fhirfactory.harmonia.model.core.security.passport.SignedPassport current,
                String identityEvidence, Duration lifetime) {
            requireEssential(gate, EssentialOperation.PASSPORT_RENEWAL);
            return delegate.renew(current, identityEvidence, lifetime);
        }

        /** Withhold routine Role selection while normal processing is blocked. */
        @Override
        public net.fhirfactory.harmonia.model.core.security.passport.SignedPassport changeSelectedRole(
                net.fhirfactory.harmonia.model.core.security.passport.SignedPassport current,
                String identityEvidence, String selectedRoleId, Duration lifetime) {
            requireOperational(gate);
            return delegate.changeSelectedRole(current, identityEvidence, selectedRoleId, lifetime);
        }

        /** Apply the revocation-specific gate before forwarding to the Passport authority. */
        @Override
        public void revoke(net.fhirfactory.harmonia.model.core.security.passport.SignedPassport passport,
                           String identityEvidence, String reasonCode) {
            requireEssential(gate, EssentialOperation.PASSPORT_REVOCATION);
            delegate.revoke(passport, identityEvidence, reasonCode);
        }
    }

    private static void requireOperational(CentralOperationalGate gate) {
        if (!gate.permitsNormalOperation()) {
            throw new CentralAccessDeniedException("Central readiness does not permit normal operations");
        }
    }

    private static void requireEssential(CentralOperationalGate gate, EssentialOperation operation) {
        if (!gate.permitsEssentialOperation(operation)) {
            throw new CentralAccessDeniedException("Central essential permission does not permit this operation");
        }
    }
}