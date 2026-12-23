/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyStore;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.KeyGenerator;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapRoleEligibilityProvisioner;
import net.fhirfactory.harmonia.themis.central.bootstrap.ThemisBootstrapRepositoryLoader;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.distribution.JdbcCentralAuthoritySnapshotReader;
import net.fhirfactory.harmonia.themis.central.distribution.PolicyBasedSatelliteControlAuthorizer;
import net.fhirfactory.harmonia.themis.central.distribution.SatelliteControlAuthorizer;
import net.fhirfactory.harmonia.themis.central.distribution.valuesets.SatelliteControlOperation;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.SatelliteAgent;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import net.fhirfactory.harmonia.themis.satellite.distribution.JGroupsSatelliteControlChannel;

/** Test-only bootstrap, control and data-source fixtures for the Satellite/Central integration scenario. */
final class ThemisCentralSatelliteSupport {
    static final String DB_PASSWORD = "themis-cluster-password";
    static final Topic CONCEPT = AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
    static final Topic READ = AuthorisationDictionary.ACCESS_FUNCTION;
    static final Topic CHANGE = AuthorisationDictionary.CHANGE_FUNCTION;
    static final Topic REPOSITORY_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "System:1=Harmonia.Resource:1=PolicyRepository");
    static final Topic BOOTSTRAP_LOAD = Topic.fromCanonicalName("Function=BOOTSTRAP_LOAD");
    static final Topic BOOTSTRAP_ROLE_GRANT = Topic.fromCanonicalName("Function=BOOTSTRAP_ROLE_GRANT");
    static final String SATELLITE_ID = "satellite-live-1";
    static final String MANAGEMENT_ID = "management-live-1";
    static final InformationUnitReference REPOSITORY_IU = new InformationUnitReference(CONCEPT,
            UUID.fromString("a65a7c29-404b-4a14-856d-bf20bb91da83"), 4);

    private ThemisCentralSatelliteSupport() {
    }

    static JGroupsCentralNode centralNode(String nodeId, DataSourceFixture fixture,
                                          JGroupsTransportConfiguration configuration,
                                          IdentityEvidenceVerifier identityVerifier,
                                          SatelliteControlAuthorizer controlAuthorizer,
                                          SnapshotSigner snapshotSigner,
                                          CentralHeartbeatSigner heartbeatSigner,
                                          net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate gate,
                                          net.fhirfactory.harmonia.themis.central.management.CentralManagementEndpoint endpoint) {
        return new JGroupsCentralNode(nodeId, "themis-live-cluster", configuration, fixture.wireCodec,
                identityVerifier, controlAuthorizer, fixture.repositoryCodec, fixture.validator,
                fixture.snapshotReader, snapshotSigner, heartbeatSigner, Clock.systemUTC(), Duration.ofMillis(500),
                gate, endpoint);
    }

    static SatelliteControlAuthorizer satelliteControlAuthorizer(DataSourceFixture fixture,
                                                                 AtomicInteger deniedRegistrations,
                                                                 VerifiedIdentity satelliteIdentity) {
        Clock clock = Clock.systemUTC();
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        InfrastructureOperationCatalogue catalogue = new InfrastructureOperationCatalogue(
                new AuthorisationDictionaryGenerator(json, fixture.repositoryCodec, fixture.validator));
        CentralOperationPolicy operationPolicy = new CentralOperationPolicy(catalogue, fixture.validator, clock,
                "central-a", Set.of(SATELLITE_ID));
        SatelliteControlAuthorizer delegate = new PolicyBasedSatelliteControlAuthorizer(fixture.eligibility,
                operationPolicy, Map.of(SATELLITE_ID, satelliteIdentity.identityId()));
        return (identity, nodeId, operation, content, revision) -> {
            boolean permitted = delegate.authorize(identity, nodeId, operation, content, revision);
            if (!permitted) {
                deniedRegistrations.incrementAndGet();
            }
            return permitted;
        };
    }

    static SatelliteAgent satelliteAgent(String nodeId, String identityEvidence, String clusterName,
                                         JGroupsTransportConfiguration configuration,
                                         DataSourceFixture fixture) {
        Clock clock = Clock.systemUTC();
        SatelliteAuthorityState state = new SatelliteAuthorityState(Set.of("central-a", "central-b"),
                Duration.ofSeconds(10), clock);
        CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(() -> fixture.trustAnchors,
                fixture.heartbeatCodec, fixture.signatures, clock, Duration.ofSeconds(10), Duration.ofSeconds(5));
        CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(
                () -> fixture.trustAnchors, fixture.repositoryCodec, fixture.validator, fixture.signatures);
        JGroupsSatelliteControlChannel channel = new JGroupsSatelliteControlChannel(nodeId, clusterName,
                configuration, fixture.wireCodec);
        return new SatelliteAgent(nodeId, identityEvidence, channel, state, heartbeatVerifier, snapshotVerifier,
                fixture.localAuthoriser(state), Duration.ofMillis(250));
    }

    static void assertJGroupsMemberCannotActivate(String nodeId, String identityEvidence, String clusterName,
                                                 JGroupsTransportConfiguration configuration,
                                                 DataSourceFixture fixture) throws Exception {
        Clock clock = Clock.systemUTC();
        SatelliteAuthorityState state = new SatelliteAuthorityState(Set.of("central-a", "central-b"),
                Duration.ofSeconds(10), clock);
        CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(() -> fixture.trustAnchors,
                fixture.heartbeatCodec, fixture.signatures, clock, Duration.ofSeconds(10), Duration.ofSeconds(5));
        CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(
                () -> fixture.trustAnchors, fixture.repositoryCodec, fixture.validator, fixture.signatures);
        JGroupsSatelliteControlChannel channel = new JGroupsSatelliteControlChannel(nodeId, clusterName,
                configuration, fixture.wireCodec);
        SatelliteAgent agent = new SatelliteAgent(nodeId, identityEvidence, channel, state,
                heartbeatVerifier, snapshotVerifier, fixture.localAuthoriser(state), Duration.ofMillis(100));
        try {
            try {
                agent.start();
            } catch (Exception rejectedBeforeJoin) {
                // A fixed-membership refusal may reject startup before a control request can be sent.
            }
            Thread.sleep(750);
            org.junit.jupiter.api.Assertions.assertFalse(state.state() == AuthorityState.OPERATIONAL);
            org.junit.jupiter.api.Assertions.assertTrue(state.activeAuthority().isEmpty());
        } finally {
            agent.close();
        }
    }

    static DataSourceFixture createCentralFixture(org.testcontainers.containers.GenericContainer<?> database,
                                                  Path evidenceDirectory,
                                                  IdentityEvidenceVerifier identityVerifier,
                                                  String bootstrapEvidence,
                                                  String patientEvidence,
                                                  String administratorEvidence,
                                                  String satelliteEvidence) throws Exception {
        DataSource dataSource = new DriverManagerDataSource("jdbc:postgresql://" + database.getHost() + ":"
                + database.getMappedPort(5432) + "/themis?sslmode=disable", "themis", DB_PASSWORD);
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(new CanonicalJsonCodec());
        PolicyValidator validator = new PolicyValidator();
        JdbcPolicyRepositoryStore store = new JdbcPolicyRepositoryStore(dataSource);
        JdbcPassportLedger ledger = new JdbcPassportLedger(dataSource);
        JdbcIdentityRoleEligibility eligibility = new JdbcIdentityRoleEligibility(dataSource);
        store.initialize();
        ledger.initialize();
        eligibility.initialize();
        PolicyRepositoryContent content = loadFoundationPolicyRepository();
        Clock clock = Clock.systemUTC();
        VerifiedIdentity bootstrapIdentity = identityVerifier.verify(bootstrapEvidence);
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        FileOccurrenceJournal journal = new FileOccurrenceJournal(
                evidenceDirectory.resolve("protected/themis-bootstrap-journal.jsonl"), new byte[32], json);
        var bootstrapRegistry = new InMemoryAuthorisationContextRegistry();
        bootstrapRegistry.register(new AuthorisationContext("bootstrap.initial.load", REPOSITORY_CONCEPT,
                BOOTSTRAP_LOAD));
        bootstrapRegistry.register(new AuthorisationContext("bootstrap.role.grant", REPOSITORY_CONCEPT,
                BOOTSTRAP_ROLE_GRANT));
        var bootstrapContextFacts = new RegisteredRequestContextFactsProvider(bootstrapRegistry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, REPOSITORY_CONCEPT,
                        contextId.equals("bootstrap.role.grant") ? BOOTSTRAP_ROLE_GRANT : BOOTSTRAP_LOAD,
                        request.associatedInstant(), request.associatedLocation()));
        InformationUnitReference bootstrapIU = new InformationUnitReference(REPOSITORY_CONCEPT,
                UUID.fromString("24497fe9-9acd-4201-a42f-30a01adba5a2"), 1);
        var bootstrapAdjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                new RequestValidator(reference -> new InformationUnitFacts(FactsStatus.VERIFIED,
                        bootstrapIU, List.of()), bootstrapContextFacts), new CompleteItemAdjudicator(), clock);
        BootstrapAuthority bootstrapAuthority = new BootstrapAuthority(identityVerifier,
                Set.of(bootstrapIdentity.identityId()), bootstrapPolicyContent(), "bootstrap-role", bootstrapAdjudicator,
                store, repositoryCodec, validator, journal, (signal, reason) -> { }, () -> true, clock);
        ThemisBootstrapRepositoryLoader bootstrapLoader = new ThemisBootstrapRepositoryLoader(bootstrapAuthority,
                store, repositoryCodec, validator, journal, occurrence -> true, (signal, reason) -> { }, clock);
        AuthorisationRequest initialLoad = new AuthorisationRequest(UUID.randomUUID(), "bootstrap.initial.load",
                List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT, List.of(), bootstrapIU,
                        BOOTSTRAP_LOAD, clock.instant(), "deployment-bootstrap")));
        bootstrapLoader.loadInitial(content, UUID.randomUUID(), bootstrapEvidence, initialLoad);
        BootstrapRoleEligibilityProvisioner roleProvisioner = new BootstrapRoleEligibilityProvisioner(
                identityVerifier, bootstrapAuthority, eligibility, store, repositoryCodec, validator,
                journal, (signal, reason) -> { }, clock);
        roleProvisioner.provision(bootstrapEvidence, satelliteEvidence,
                "role.themis-satellite-agent", bootstrapRoleGrantRequest(bootstrapIU, clock));
        roleProvisioner.provision(bootstrapEvidence, administratorEvidence,
                "role.themis-administrator", bootstrapRoleGrantRequest(bootstrapIU, clock));
        roleProvisioner.provision(bootstrapEvidence, patientEvidence,
                "role.patient-reader", bootstrapRoleGrantRequest(bootstrapIU, clock));
        roleProvisioner.provision(bootstrapEvidence, patientEvidence,
                "role.themis-operator", bootstrapRoleGrantRequest(bootstrapIU, clock));
        bootstrapAuthority.completeBootstrap();
        int occurrenceCount = journal.replay().size();
        if (bootstrapAuthority.state() != BootstrapState.OPERATIONAL || occurrenceCount != 10) {
            throw new IllegalStateException("Bootstrap fixture did not complete: state=" + bootstrapAuthority.state()
                    + ", protectedOccurrenceCount=" + occurrenceCount);
        }
        java.security.KeyPair keys = java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        TrustAnchors trustAnchors = new TrustAnchors(Map.of("central-live-key", keys.getPublic()));
        var signatures = new Ed25519SignatureService();
        var heartbeatCodec = new net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec(json);
        var passportCodec = new net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec(json);
        var snapshotSigner = new SnapshotSigner(keys.getPrivate(), "central-live-key", repositoryCodec,
                validator, signatures);
        return new DataSourceFixture(bootstrapAuthority, store, ledger, eligibility,
                dataSource, new JdbcCentralAuthoritySnapshotReader(dataSource), repositoryCodec, validator, keys,
                trustAnchors, signatures, heartbeatCodec, passportCodec, snapshotSigner,
                new SatelliteControlMessageCodec(json, heartbeatCodec));
    }

    static AuthorisationRequest bootstrapRoleGrantRequest(InformationUnitReference bootstrapIU, Clock clock) {
        return new AuthorisationRequest(UUID.randomUUID(), "bootstrap.role.grant",
                List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT, List.of(), bootstrapIU,
                        BOOTSTRAP_ROLE_GRANT, clock.instant(), "deployment-bootstrap")));
    }

    static void await(Condition condition, Duration timeout, String description) throws Exception {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (condition.isMet()) {
                return;
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("bounded wait expired while awaiting " + description);
    }



    static Path createJGroupsKeyStore(Path path) throws Exception {
        char[] password = "themis-jgroups-test-password".toCharArray();
        KeyStore store = KeyStore.getInstance("JCEKS");
        store.load(null, password);
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);
        store.setKeyEntry("themis-test", generator.generateKey(), password, null);
        try (var output = Files.newOutputStream(path, java.nio.file.StandardOpenOption.CREATE_NEW,
                java.nio.file.StandardOpenOption.WRITE)) {
            store.store(output, password);
        }
        Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rw-------"));
        return path;
    }

    static PolicyRepositoryContent withChangeGrant(PolicyRepositoryContent source) {
        AuthorisationConcern concern = new AuthorisationConcern(
                List.of(TopicMask.fromCanonicalExpression(AuthorisationDictionary.PATIENT_RECORD_CONCEPT
                        .getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(AuthorisationDictionary.CHANGE_FUNCTION
                        .getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal(),
                List.of(TopicMask.fromCanonicalExpression(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT
                        .getCanonicalNameWithVersion(), false)));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(
                List.of(TopicMask.fromCanonicalExpression(AuthorisationDictionary.PATIENT_RECORD_CONCEPT
                        .getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(AuthorisationDictionary.CHANGE_FUNCTION
                        .getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem changeItem = new AuthorisationProfileItem("item.patient-change",
                "Controlled Patient information change", List.of(concern), List.of(privilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        Map<String, NamedPolicy> policies = new java.util.TreeMap<>(source.policies());
        policies.put("policy.patient-change", new NamedPolicy("policy.patient-change",
                "Controlled Patient information change"));
        Map<String, AuthorisationProfileItem> items = new java.util.TreeMap<>(source.profileItems());
        items.put(changeItem.id(), changeItem);
        Map<String, AuthorisationProfile> profiles = new java.util.TreeMap<>(source.profiles());
        AuthorisationProfile readerProfile = profiles.get("profile.patient-reader");
        profiles.put(readerProfile.id(), new AuthorisationProfile(readerProfile.id(), readerProfile.name(),
                List.of("item.patient-access", changeItem.id()), readerProfile.containedProfileIds()));
        return new PolicyRepositoryContent(source.softwareRelease(), policies, items, profiles, source.roles());
    }

    static PolicyRepositoryContent withoutSatelliteAccess(PolicyRepositoryContent source) {
        AuthorisationProfileItem satelliteItem = source.profileItems().get("item.themis-satellite-agent");
        if (satelliteItem == null) {
            throw new IllegalArgumentException("foundation content lacks the Satellite Agent vocabulary item");
        }
        List<AuthorisationPrivilege> changeOnlyPrivileges = satelliteItem.grantedPrivileges().stream()
                .map(privilege -> new AuthorisationPrivilege(privilege.informationEnvelope(),
                        List.of(TopicMask.fromCanonicalExpression("Function=CHANGE", false)),
                        privilege.temporalEnvelope(), privilege.locationEnvelope()))
                .toList();
        AuthorisationProfileItem changed = new AuthorisationProfileItem(satelliteItem.id(), satelliteItem.name(),
                satelliteItem.securityConcerns(), changeOnlyPrivileges, satelliteItem.strategy());
        Map<String, AuthorisationProfileItem> items = new java.util.TreeMap<>(source.profileItems());
        items.put(changed.id(), changed);
        return new PolicyRepositoryContent(source.softwareRelease(), source.policies(), items,
                source.profiles(), source.roles());
    }


    static PolicyRepositoryContent bootstrapPolicyContent() {
        List<TopicMask> bootstrapFunctions = List.of(
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_LOAD", false),
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_ROLE_GRANT", false));
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), bootstrapFunctions,
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                bootstrapFunctions, TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("bootstrap.item", "Initial repository load",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("bootstrap.policy", new NamedPolicy("bootstrap.policy", "Restricted bootstrap")),
                Map.of(item.id(), item),
                Map.of("bootstrap.profile", new AuthorisationProfile("bootstrap.profile", "Bootstrap",
                        List.of(item.id()), List.of())),
                Map.of("bootstrap-role", new Role("bootstrap-role", "Bootstrap Role",
                        List.of(), List.of("bootstrap.profile"))));
    }

    static PolicyRepositoryContent loadFoundationPolicyRepository() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        return new AuthorisationDictionaryGenerator(json, new PolicyRepositoryCodec(json),
                new PolicyValidator()).loadDefaultPolicyRepository();
    }

    static void replaceCommittedRepositoryBytes(DataSource dataSource, long revision, byte[] canonicalContent)
            throws java.sql.SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "UPDATE themis_policy_revision SET canonical_content = ? WHERE revision_number = ?")) {
            statement.setBytes(1, canonicalContent);
            statement.setLong(2, revision);
            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("test authority mutation did not identify exactly one revision row");
            }
        }
    }

    @FunctionalInterface
    interface Condition {
        boolean isMet();
    }

    static final class DataSourceFixture {
        final BootstrapAuthority bootstrapAuthority;
        final JdbcPolicyRepositoryStore store;
        final JdbcPassportLedger ledger;
        final JdbcIdentityRoleEligibility eligibility;
        final DataSource dataSource;
        final JdbcCentralAuthoritySnapshotReader snapshotReader;
        final PolicyRepositoryCodec repositoryCodec;
        final PolicyValidator validator;
        final java.security.KeyPair keys;
        final TrustAnchors trustAnchors;
        final Ed25519SignatureService signatures;
        final net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec heartbeatCodec;
        final PassportCodec passportCodec;
        final SnapshotSigner snapshotSigner;
        final SatelliteControlMessageCodec wireCodec;

        private DataSourceFixture(BootstrapAuthority bootstrapAuthority,
                                  JdbcPolicyRepositoryStore store, JdbcPassportLedger ledger,
                                  JdbcIdentityRoleEligibility eligibility,
                                  DataSource dataSource,
                                  JdbcCentralAuthoritySnapshotReader snapshotReader,
                                  PolicyRepositoryCodec repositoryCodec, PolicyValidator validator,
                                  java.security.KeyPair keys, TrustAnchors trustAnchors,
                                  Ed25519SignatureService signatures,
                                  net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec heartbeatCodec,
                                  PassportCodec passportCodec, SnapshotSigner snapshotSigner,
                                  SatelliteControlMessageCodec wireCodec) {
            this.bootstrapAuthority = bootstrapAuthority;
            this.store = store;
            this.ledger = ledger;
            this.eligibility = eligibility;
            this.dataSource = dataSource;
            this.snapshotReader = snapshotReader;
            this.repositoryCodec = repositoryCodec;
            this.validator = validator;
            this.keys = keys;
            this.trustAnchors = trustAnchors;
            this.signatures = signatures;
            this.heartbeatCodec = heartbeatCodec;
            this.passportCodec = passportCodec;
            this.snapshotSigner = snapshotSigner;
            this.wireCodec = wireCodec;
        }

        SatelliteLocalAuthoriser localAuthoriser(SatelliteAuthorityState state) {
            var registry = new InMemoryAuthorisationContextRegistry();
            registry.register(new AuthorisationContext(AuthorisationDictionary.PATIENT_ACCESS_CONTEXT_ID,
                    CONCEPT, READ));
            registry.register(new AuthorisationContext(AuthorisationDictionary.PATIENT_CHANGE_CONTEXT_ID,
                    CONCEPT, CHANGE));
            var contexts = new RegisteredRequestContextFactsProvider(registry,
                    (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, CONCEPT,
                            contextId.equals(AuthorisationDictionary.PATIENT_CHANGE_CONTEXT_ID) ? CHANGE : READ,
                            request.associatedInstant(), request.associatedLocation()));
            var requestFacts = new RequestValidator(reference ->
                    new InformationUnitFacts(FactsStatus.VERIFIED, REPOSITORY_IU,
                            List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT)), contexts);
            var adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                    requestFacts, new CompleteItemAdjudicator(), Clock.systemUTC());
            var passportVerifier = new PassportVerifier(() -> trustAnchors, passportCodec,
                    signatures, state, Clock.systemUTC());
            return new SatelliteLocalAuthoriser(state, passportVerifier, adjudicator, Clock.systemUTC());
        }

        AuthorisationRequest request() {
            AuthorisationRequestItem requestItem = new AuthorisationRequestItem(CONCEPT, List.of(),
                    REPOSITORY_IU, READ, Instant.now().truncatedTo(ChronoUnit.MICROS), "live-satellite-location");
            return AuthorisationDictionary.patientInformationAccess(UUID.randomUUID(), REPOSITORY_IU,
                    List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT), requestItem.associatedInstant(),
                    requestItem.associatedLocation());
        }

        AuthorisationRequest request(Topic function) {
            Instant at = Instant.now().truncatedTo(ChronoUnit.MICROS);
            return function.equals(CHANGE)
                    ? AuthorisationDictionary.patientInformationChange(UUID.randomUUID(), REPOSITORY_IU,
                    List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT), at, "live-satellite-location")
                    : AuthorisationDictionary.patientInformationAccess(UUID.randomUUID(), REPOSITORY_IU,
                    List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT), at, "live-satellite-location");
        }
    }
}