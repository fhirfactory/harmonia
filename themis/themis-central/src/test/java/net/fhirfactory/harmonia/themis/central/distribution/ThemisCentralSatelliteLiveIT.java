/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ServerSocket;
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
import javax.sql.DataSource;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.central.distribution.JdbcCentralAuthoritySnapshotReader;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.bootstrap.ThemisBootstrapRepositoryLoader;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryManagementService;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.distribution.SatelliteRegistrationAuthorizer;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import net.fhirfactory.harmonia.themis.satellite.distribution.JGroupsSatelliteControlChannel;
import net.fhirfactory.harmonia.themis.satellite.SatelliteAgent;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
/** Live two-Central JGroups registration, signed snapshot, local PDP and Passport revocation flow. */
class ThemisCentralSatelliteLiveIT {
    private static final String DB_PASSWORD = "themis-cluster-password";
    private static final Topic CONCEPT = AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
    private static final Topic READ = AuthorisationDictionary.ACCESS_FUNCTION;
    private static final Topic CHANGE = AuthorisationDictionary.CHANGE_FUNCTION;
    private static final Topic REPOSITORY_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "System:1=Harmonia.Resource:1=PolicyRepository");
    private static final Topic BOOTSTRAP_LOAD = Topic.fromCanonicalName("Function=BOOTSTRAP_LOAD");
    private static final String SATELLITE_ID = "satellite-live-1";
    private static final InformationUnitReference REPOSITORY_IU = new InformationUnitReference(CONCEPT,
            UUID.fromString("a65a7c29-404b-4a14-856d-bf20bb91da83"), 4);

    @Test
    void twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation(@TempDir Path directory)
            throws Exception {
        int centralPortA = availablePort();
        int centralPortB = uniquePort(centralPortA);
        int satellitePort = uniquePort(centralPortA, centralPortB);
        List<String> initialHosts = List.of("127.0.0.1[" + centralPortA + "]", "127.0.0.1[" + centralPortB + "]");
        List<String> allowedMembers = List.of("127.0.0.1/" + centralPortA,
                "127.0.0.1/" + centralPortB, "127.0.0.1/" + satellitePort);
        Path keyStore = createJGroupsKeyStore(directory.resolve("central-satellite.jceks"));
        String storePassword = "themis-jgroups-test-password";
        JGroupsTransportConfiguration centralConfigA = new JGroupsTransportConfiguration("127.0.0.1",
                centralPortA, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");
        JGroupsTransportConfiguration centralConfigB = new JGroupsTransportConfiguration("127.0.0.1",
                centralPortB, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");
        JGroupsTransportConfiguration satelliteConfig = new JGroupsTransportConfiguration("127.0.0.1",
                satellitePort, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");

        PostgreSQLContainer database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName("themis")
                .withUsername("themis")
                .withPassword(DB_PASSWORD);
        JGroupsCentralNode centralA = null;
        JGroupsCentralNode centralB = null;
        SatelliteAgent satellite = null;
        try {
            database.start();
            DataSourceFixture fixture = createCentralFixture(database, directory);
            Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
            Passport passport = new Passport(UUID.randomUUID(), "oidc:satellite-live-user", "role.patient-reader",
                    now.minusSeconds(1), now.plusSeconds(1800), fixture.ledger.currentAuthorityEpoch());
            SignedPassport signedPassport = new PassportSigner(fixture.keys.getPrivate(), "central-live-key",
                    fixture.passportCodec, fixture.signatures).sign(passport);
            fixture.ledger.register(passport);

            CentralHeartbeatSigner heartbeatSigner = new CentralHeartbeatSigner(fixture.keys.getPrivate(),
                    "central-live-key", fixture.heartbeatCodec, fixture.signatures);
            IdentityEvidenceVerifier identityVerifier = evidence -> new VerifiedIdentity(
                    "issuer", evidence, Instant.now());
            SatelliteRegistrationAuthorizer registrationAuthorizer = (identity, nodeId, repository) ->
                    SATELLITE_ID.equals(nodeId) && "satellite-registration-credential".equals(identity.subject())
                            && repository.roles().containsKey("role.patient-reader");
            JGroupsTransportConfiguration[] centralConfigs = {centralConfigA, centralConfigB};
            centralA = centralNode("central-a", fixture, centralConfigs[0], identityVerifier,
                    registrationAuthorizer, fixture.snapshotSigner, heartbeatSigner);
            centralB = centralNode("central-b", fixture, centralConfigs[1], identityVerifier,
                    registrationAuthorizer, fixture.snapshotSigner, heartbeatSigner);
            centralA.start();
            centralB.start();

            PassportVerifier centralPassportVerifier = new PassportVerifier(() -> fixture.trustAnchors,
                    fixture.passportCodec, fixture.signatures, fixture.ledger, Clock.systemUTC());
            RepositoryOperationAuthorizer managementFixture = (administrator, operation, current, revision) -> {
                if (operation != RepositoryOperation.LOAD
                        || !administrator.selectedRoleId().equals("role.patient-reader")) {
                    return null;
                }
                Instant decidedAt = Instant.now();
                AuthorisationDecision itemDecision = new AuthorisationDecision(DecisionOutcome.PERMIT,
                        ReasonCode.PERMITTED, revision, administrator.selectedRoleId(), decidedAt);
                return new GroupedAuthorisationDecision(UUID.randomUUID(), DecisionOutcome.PERMIT,
                        ReasonCode.PERMITTED, List.of(itemDecision), revision,
                        administrator.selectedRoleId(), decidedAt);
            };
            PolicyRepositoryManagementService managementService = new PolicyRepositoryManagementService(
                    fixture.store, fixture.repositoryCodec, fixture.validator, centralPassportVerifier,
                    managementFixture, fixture.snapshotSigner, occurrence -> true,
                    (signal, reason) -> { });

            Set<String> trustedCentralIds = Set.of("central-a", "central-b");
            SatelliteAuthorityState authorityState = new SatelliteAuthorityState(trustedCentralIds,
                    Duration.ofSeconds(10), Clock.systemUTC());
            CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(
                    () -> fixture.trustAnchors, fixture.heartbeatCodec, fixture.signatures,
                    Clock.systemUTC(), Duration.ofSeconds(10), Duration.ofSeconds(5));
            CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(
                    () -> fixture.trustAnchors, fixture.repositoryCodec, fixture.validator, fixture.signatures);
            SatelliteControlMessageCodec wireCodec = new SatelliteControlMessageCodec(
                    new CanonicalJsonCodec(), fixture.heartbeatCodec);
            JGroupsSatelliteControlChannel channel = new JGroupsSatelliteControlChannel(SATELLITE_ID,
                    "themis-live-cluster", satelliteConfig, wireCodec);
            SatelliteLocalAuthoriser localAuthoriser = fixture.localAuthoriser(authorityState);
            satellite = new SatelliteAgent(SATELLITE_ID, "satellite-registration-credential", channel,
                    authorityState, heartbeatVerifier, snapshotVerifier, localAuthoriser, Duration.ofMillis(250));
            satellite.start();
            SatelliteAgent activeSatellite = satellite;
            await(() -> activeSatellite.state() == net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState.OPERATIONAL,
                    Duration.ofSeconds(30), "Satellite registration and snapshot activation");

            assertEquals(DecisionOutcome.PERMIT,
                    satellite.authorise(signedPassport, fixture.request()).outcome());
            assertEquals(DecisionOutcome.DENY,
                    satellite.authorise(signedPassport, fixture.request(CHANGE)).outcome());
            PolicyRepositoryContent changed = withChangeGrant(loadFoundationPolicyRepository());
            assertEquals(2, managementService.load(changed, UUID.randomUUID(), 1, signedPassport).number());
            await(() -> authorityState.state() == net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState.OPERATIONAL
                            && authorityState.activeRevision() != null
                            && authorityState.activeRevision().number() == 2,
                    Duration.ofSeconds(30), "Satellite activation of the next full revision");
            assertEquals(DecisionOutcome.PERMIT,
                    satellite.authorise(signedPassport, fixture.request()).outcome());
            assertEquals(DecisionOutcome.PERMIT,
                    satellite.authorise(signedPassport, fixture.request(CHANGE)).outcome());

            fixture.ledger.revoke(passport, "LIVE_TEST_REVOCATION");
            await(() -> authorityState.check(passport) == PassportCurrencyStatus.REVOKED,
                    Duration.ofSeconds(30), "Satellite receipt of the revocation sequence");
            var denied = satellite.authorise(signedPassport, fixture.request());
            assertEquals(DecisionOutcome.DENY, denied.outcome());
            assertEquals(net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode.REVOKED_PASSPORT, denied.reason());
        } finally {
            if (satellite != null) {
                satellite.close();
            }
            if (centralB != null) {
                centralB.close();
            }
            if (centralA != null) {
                centralA.close();
            }
            database.stop();
        }
    }

    private static JGroupsCentralNode centralNode(String nodeId, DataSourceFixture fixture,
                                                   JGroupsTransportConfiguration configuration,
                                                   IdentityEvidenceVerifier identityVerifier,
                                                   SatelliteRegistrationAuthorizer registrationAuthorizer,
                                                   SnapshotSigner snapshotSigner,
                                                   CentralHeartbeatSigner heartbeatSigner) {
        return new JGroupsCentralNode(nodeId, "themis-live-cluster", configuration, fixture.wireCodec,
                identityVerifier, registrationAuthorizer, fixture.repositoryCodec, fixture.validator,
                fixture.snapshotReader, snapshotSigner, heartbeatSigner, Clock.systemUTC(), Duration.ofMillis(500));
    }

    private static DataSourceFixture createCentralFixture(PostgreSQLContainer database, Path evidenceDirectory)
            throws Exception {
        DataSource dataSource = new net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource(
                "jdbc:postgresql://" + database.getHost() + ":" + database.getMappedPort(5432)
                        + "/themis?sslmode=disable", "themis", DB_PASSWORD);
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(new CanonicalJsonCodec());
        PolicyValidator validator = new PolicyValidator();
        JdbcPolicyRepositoryStore store = new JdbcPolicyRepositoryStore(dataSource);
        JdbcPassportLedger ledger = new JdbcPassportLedger(dataSource);
        store.initialize();
        ledger.initialize();
        PolicyRepositoryContent content = loadFoundationPolicyRepository();
        Clock clock = Clock.systemUTC();
        IdentityEvidenceVerifier bootstrapIdentityVerifier = evidence ->
                new VerifiedIdentity("issuer", evidence, clock.instant());
        VerifiedIdentity bootstrapIdentity = bootstrapIdentityVerifier.verify("deployment-bootstrap-identity");
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        FileOccurrenceJournal journal = new FileOccurrenceJournal(
                evidenceDirectory.resolve("protected/themis-bootstrap-journal.jsonl"), new byte[32], json);
        var bootstrapRegistry = new InMemoryAuthorisationContextRegistry();
        bootstrapRegistry.register(new AuthorisationContext("bootstrap.initial.load", REPOSITORY_CONCEPT,
                BOOTSTRAP_LOAD));
        var bootstrapContextFacts = new RegisteredRequestContextFactsProvider(bootstrapRegistry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, REPOSITORY_CONCEPT,
                        BOOTSTRAP_LOAD, request.associatedInstant(), request.associatedLocation()));
        InformationUnitReference bootstrapIU = new InformationUnitReference(REPOSITORY_CONCEPT,
                UUID.fromString("24497fe9-9acd-4201-a42f-30a01adba5a2"), 1);
        var bootstrapAdjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                new RequestValidator(reference -> new InformationUnitFacts(FactsStatus.VERIFIED,
                        bootstrapIU, List.of()), bootstrapContextFacts), new CompleteItemAdjudicator(), clock);
        PolicyRepositoryContent bootstrapPolicy = bootstrapPolicyContent();
        BootstrapAuthority bootstrapAuthority = new BootstrapAuthority(bootstrapIdentityVerifier,
                Set.of(bootstrapIdentity.identityId()), bootstrapPolicy, "bootstrap-role", bootstrapAdjudicator,
                store, repositoryCodec, validator, journal, (signal, reason) -> { }, () -> true, clock);
        ThemisBootstrapRepositoryLoader bootstrapLoader = new ThemisBootstrapRepositoryLoader(bootstrapAuthority,
                store, repositoryCodec, validator, journal, (signal, reason) -> { }, clock);
        AuthorisationRequest initialLoad = new AuthorisationRequest(UUID.randomUUID(), "bootstrap.initial.load",
                List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT, List.of(), bootstrapIU,
                        BOOTSTRAP_LOAD, clock.instant(), "deployment-bootstrap")));
        bootstrapLoader.loadInitial(content, UUID.randomUUID(), "deployment-bootstrap-identity", initialLoad);
        bootstrapAuthority.completeBootstrap();
        if (bootstrapAuthority.state() != BootstrapState.OPERATIONAL || journal.replay().size() != 2) {
            throw new IllegalStateException("initial repository bootstrap did not complete with durable evidence");
        }
        java.security.KeyPair keys = java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        TrustAnchors trustAnchors = new TrustAnchors(Map.of("central-live-key", keys.getPublic()));
        var signatures = new net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService();
        var heartbeatCodec = new net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec(json);
        var passportCodec = new net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec(json);
        var snapshotSigner = new SnapshotSigner(keys.getPrivate(), "central-live-key", repositoryCodec,
                validator, signatures);
        return new DataSourceFixture(store, ledger, new JdbcCentralAuthoritySnapshotReader(dataSource),
                repositoryCodec, validator, keys, trustAnchors, signatures, heartbeatCodec,
                passportCodec, snapshotSigner, new SatelliteControlMessageCodec(json, heartbeatCodec));
    }

    private static void await(Condition condition, Duration timeout, String description) throws Exception {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (condition.isMet()) {
                return;
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("bounded wait expired while awaiting " + description);
    }

    private static int availablePort() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static int uniquePort(int... others) throws Exception {
        int candidate;
        boolean used;
        do {
            candidate = availablePort();
            used = false;
            for (int other : others) {
                if (other == candidate) {
                    used = true;
                    break;
                }
            }
        } while (used);
        return candidate;
    }

    private static Path createJGroupsKeyStore(Path path) throws Exception {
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

    private static PolicyRepositoryContent withChangeGrant(PolicyRepositoryContent source) {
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

    private static PolicyRepositoryContent bootstrapPolicyContent() {
        List<TopicMask> bootstrapFunctions = List.of(
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_LOAD", false));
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

    private static PolicyRepositoryContent loadFoundationPolicyRepository() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        return new AuthorisationDictionaryGenerator(json, new PolicyRepositoryCodec(json),
                new PolicyValidator()).loadDefaultPolicyRepository();
    }

    private static final class DataSourceFixture {
        private final JdbcPolicyRepositoryStore store;
        private final JdbcPassportLedger ledger;
        private final JdbcCentralAuthoritySnapshotReader snapshotReader;
        private final PolicyRepositoryCodec repositoryCodec;
        private final PolicyValidator validator;
        private final java.security.KeyPair keys;
        private final TrustAnchors trustAnchors;
        private final Ed25519SignatureService signatures;
        private final CentralHeartbeatCodec heartbeatCodec;
        private final PassportCodec passportCodec;
        private final SnapshotSigner snapshotSigner;
        private final SatelliteControlMessageCodec wireCodec;

        private DataSourceFixture(JdbcPolicyRepositoryStore store, JdbcPassportLedger ledger,
                                  JdbcCentralAuthoritySnapshotReader snapshotReader,
                                  PolicyRepositoryCodec repositoryCodec, PolicyValidator validator,
                                  java.security.KeyPair keys, TrustAnchors trustAnchors,
                                  Ed25519SignatureService signatures, CentralHeartbeatCodec heartbeatCodec,
                                  PassportCodec passportCodec, SnapshotSigner snapshotSigner,
                                  SatelliteControlMessageCodec wireCodec) {
            this.store = store;
            this.ledger = ledger;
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

        private SatelliteLocalAuthoriser localAuthoriser(SatelliteAuthorityState state) {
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

        private AuthorisationRequest request() {
            AuthorisationRequestItem requestItem = new AuthorisationRequestItem(CONCEPT, List.of(),
                    REPOSITORY_IU, READ, Instant.now().truncatedTo(ChronoUnit.MICROS), "live-satellite-location");
            return AuthorisationDictionary.patientInformationAccess(UUID.randomUUID(), REPOSITORY_IU,
                    List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT), requestItem.associatedInstant(),
                    requestItem.associatedLocation());
        }

        private AuthorisationRequest request(Topic function) {
            Instant at = Instant.now().truncatedTo(ChronoUnit.MICROS);
            return function.equals(CHANGE)
                    ? AuthorisationDictionary.patientInformationChange(UUID.randomUUID(), REPOSITORY_IU,
                    List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT), at, "live-satellite-location")
                    : AuthorisationDictionary.patientInformationAccess(UUID.randomUUID(), REPOSITORY_IU,
                    List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT), at, "live-satellite-location");
        }
    }

    @FunctionalInterface
    private interface Condition {
        boolean isMet();
    }
}