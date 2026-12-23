/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ThemisProcessingAuthorizer;
import net.fhirfactory.harmonia.kybernetes.agent.AuditCaptureOutcomeObserver;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.control.CompositeRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.control.ThemisCauseResolutionVerifier;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport;
import net.fhirfactory.harmonia.themis.core.management.valuesets.CentralManagementStatus;
import net.fhirfactory.harmonia.kybernetes.central.control.KybernetesThemisControlSink;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.service.ServiceMemberEvidence;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.kybernetes.central.repository.AuthoritativePostgres;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcTargetRevisionStore;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostLocalThemisSatellite;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostSatelliteSettings;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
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
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Shared live identity, policy, control and lifecycle fixtures for host authorisation scenarios. */
abstract class HostAuthorisationFixture {
    static final String ROLE_AGENT = "role.kybernetes-agent";
    static final String ROLE_OPERATOR = "role.kybernetes-operator";
    static final String THEMIS_CENTRAL = "themis-central-test";
    static final String DB_PASSWORD = "kybernetes-themis-live-password";
    public static final Topic HOSTED_WORK_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Service:000\\.001=RepresentativeHostedProcessing");
    public static final String HOSTED_WORK_CONTEXT = "representative.hosted.processing";
    static final Clock CLOCK = Clock.systemUTC();
    static final SoftwareComponentInstanceReference AGENT_INSTANCE = new SoftwareComponentInstanceReference(
            "Harmonia", Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=ergon"),
            UUID.fromString("5d7a1a0e-4c55-4a51-9c7e-6c1f0f7b9a01"));
    static final SoftwareComponentInstanceReference OTHER_INSTANCE = new SoftwareComponentInstanceReference(
            "Harmonia", Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=ergon"),
            UUID.fromString("5d7a1a0e-4c55-4a51-9c7e-6c1f0f7b9a02"));

    static KeycloakProviderFixture keycloak;
    static PostgreSQLContainer database;
    static PassportService passports;
    static JdbcControlStateStore controls;
    static ControlPlaneSnapshotReader snapshotReader;
    static final AtomicBoolean revocationAuditAvailable = new AtomicBoolean(true);
    static final java.util.concurrent.atomic.AtomicReference<ServiceAssessment> auditCaptureEvidence =
            new java.util.concurrent.atomic.AtomicReference<>();
    static final java.util.concurrent.atomic.AtomicReference<ServiceMemberEvidence> auditCapturePathEvidence =
            new java.util.concurrent.atomic.AtomicReference<>();
    static AuditCaptureOutcomeObserver auditCaptureObserver;
    static final java.util.concurrent.atomic.AtomicReference<
            net.fhirfactory.harmonia.themis.central.journal.Occurrence> withheldRevocation =
            new java.util.concurrent.atomic.AtomicReference<>();
    static final List<StateChangeNotice> controlNotices = new CopyOnWriteArrayList<>();
    static final AtomicInteger cacheInvalidations = new AtomicInteger();
    static final List<String> controlSignalTrace = new CopyOnWriteArrayList<>();
    static LiveAuthorityChannel centralChannel;
    static LiveAuthorityChannel agentChannel;
    static HostLocalThemisSatellite centralHost;
    static HostLocalThemisSatellite agentHost;
    static KybernetesThemisAuthorizer centralPep;
    static TrustAnchors trustAnchors;
    static KybernetesThemisControlSink themisSink;
    static javax.sql.DataSource controlDataSource;
    static final Map<String, Boolean> REPOSITORY_RESTORED = Map.of(
            "authoritativeRepositoryAvailable", true, "repositoryIntegrityVerified", true,
            "revisionEligibilityVerified", true, "haPairLossEstablished", false,
            "processingPermissionConfirmed", true, "mandatoryAuditCaptureAvailable", true);

    @BeforeAll
    static void startLiveThemis(org.junit.jupiter.api.TestInfo suite) throws Exception {
        boolean kleio = suite.getTestClass().orElseThrow() == KleioInvocationLiveIT.class;
        keycloak = KeycloakProviderFixture.start();
        database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName("kybernetes").withUsername("kybernetes_admin").withPassword(DB_PASSWORD);
        database.start();
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL(database.getJdbcUrl());
        source.setUser("kybernetes_admin");
        source.setPassword(DB_PASSWORD);

        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyValidator validator = new PolicyValidator();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
        PassportCodec passportCodec = new PassportCodec(json);
        Ed25519SignatureService signatures = new Ed25519SignatureService();
        var keys = java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        trustAnchors = new TrustAnchors(Map.of("central-test-key", keys.getPublic()));

        PolicyRepositoryContent content = kleio ? KleioInvocationLiveIT.withCaptureRoles(policy()) : policy();
        JdbcPolicyRepositoryStore repositoryStore = new JdbcPolicyRepositoryStore(source);
        JdbcPassportLedger ledger = new JdbcPassportLedger(source);
        JdbcIdentityRoleEligibility eligibility = new JdbcIdentityRoleEligibility(source);
        repositoryStore.initialize();
        ledger.initialize();
        eligibility.initialize();
        UUID repositoryOperation = UUID.randomUUID();
        var stored = repositoryStore.commit(repositoryCodec.encode(content), repositoryCodec.sha256(content),
                repositoryOperation, "kybernetes-live-bootstrap", 0);
        repositoryStore.confirmEligibility(repositoryOperation, stored, UUID.randomUUID());
        if (kleio) {
            assignRole(source, keycloak.user.identityId(), KleioInvocationLiveIT.SUBMIT);
            assignRole(source, keycloak.user.identityId(), KleioInvocationLiveIT.REPORT);
            assignRole(source, keycloak.administrator.identityId(), KleioInvocationLiveIT.IMPORT);
        }
        assignRole(source, keycloak.user.identityId(), ROLE_AGENT);
        assignRole(source, keycloak.administrator.identityId(), ROLE_OPERATOR);

        new JdbcTargetRevisionStore(new AuthoritativePostgres(source), new TargetXmlCodec(), CLOCK,
                Duration.ofSeconds(5)).initializeSchema();
        controls = new JdbcControlStateStore(new AuthoritativePostgres(source), CLOCK);
        snapshotReader = new ControlPlaneSnapshotReader(new AuthoritativePostgres(source), new TargetXmlCodec(), CLOCK,
                Duration.ofSeconds(30), Duration.ofSeconds(30));
        KybernetesThemisControlSink holdSink = new KybernetesThemisControlSink("central-a", controls,
                () -> 0L, () -> 0L, controlNotices::add, cacheInvalidations::incrementAndGet, CLOCK);
        themisSink = holdSink;
        controlDataSource = source;

        SignedSnapshot snapshot = new SnapshotSigner(keys.getPrivate(), "central-test-key", repositoryCodec,
                validator, signatures).sign(content, 1);
        CentralHeartbeatSigner heartbeatSigner = new CentralHeartbeatSigner(keys.getPrivate(), "central-test-key",
                new CentralHeartbeatCodec(json), signatures);
        PassportVerifier centralVerifier = new PassportVerifier(() -> trustAnchors, passportCodec, signatures,
                ledger, CLOCK);
        auditCaptureObserver = new AuditCaptureOutcomeObserver(new ComponentIdentity(AGENT_INSTANCE, 1),
                "themis-central-a", "Harmonia", "themis-central-a", CLOCK, Duration.ofSeconds(30),
                HostAuthorisationFixture::currentControlEpoch,
                (identity, componentId, observation) -> {
                    int functional = observation.functional() ? 1 : 0;
                    ServiceCondition condition = observation.functional()
                            ? ServiceCondition.AVAILABLE : ServiceCondition.INDETERMINATE;
                    auditCaptureEvidence.set(new ServiceAssessment(EssentialServiceAssessor.AUDIT_CAPTURE,
                            condition, functional, 1, true, observation.observedAt(), observation.validUntil(),
                            Set.of("themis-central-a"), "AUDIT_CAPTURE_OUTCOME"));
                    auditCapturePathEvidence.set(new ServiceMemberEvidence(EssentialServiceAssessor.AUDIT_CAPTURE,
                            observation.deploymentScope(), observation.memberId(), "themis-central-a",
                            observation.functional(), observation.observedAt(), observation.validUntil(), true,
                            observation.capabilityPath(), observation.decisionEpoch()));
                    return true;
                });
        MandatoryAuditCapture mandatoryAuditCapture = occurrence -> auditCaptureObserver.capture(() -> {
            if ("PASSPORT_REVOKED".equals(occurrence.outcomeCode()) && !revocationAuditAvailable.get()) {
                withheldRevocation.set(occurrence);
                return false;
            }
            return true;
        });
        passports = new PassportService(keycloak.verifier, eligibility, repositoryStore, repositoryCodec, validator,
                ledger, new PassportSigner(keys.getPrivate(), "central-test-key", passportCodec, signatures),
                centralVerifier, mandatoryAuditCapture,
                (signal, reason) -> {
                    try {
                        holdSink.request(signal, reason);
                        controlSignalTrace.add(signal + ":" + reason + ":APPLIED");
                    } catch (RuntimeException failure) {
                        controlSignalTrace.add(signal + ":" + reason + ":" + failure.getMessage());
                        throw failure;
                    }
                }, CLOCK, Duration.ofHours(1));

        String satelliteIdentity = keycloak.user.identityId();
        centralChannel = new LiveAuthorityChannel(satelliteIdentity, snapshot, heartbeatSigner, ledger);
        agentChannel = new LiveAuthorityChannel(satelliteIdentity, snapshot, heartbeatSigner, ledger);
        centralHost = new HostLocalThemisSatellite(settings("kyb-central-host-a", keycloak.userEvidence),
                () -> trustAnchors, centralChannel, CLOCK);
        agentHost = new HostLocalThemisSatellite(settings("kyb-agent-host-1", keycloak.userEvidence),
                () -> trustAnchors, agentChannel, CLOCK, kleio
                        ? KleioInvocationLiveIT.INVOCATIONS : HostAuthorisationFixture::hostedWorkFacts);
        if (kleio) KleioInvocationLiveIT.INVOCATIONS.register(agentHost.contextRegistry());
        agentHost.contextRegistry().register(new AuthorisationContext(HOSTED_WORK_CONTEXT, HOSTED_WORK_CONCEPT,
                AuthorisationDictionary.CHANGE_FUNCTION, false));
        centralHost.start();
        agentHost.start();
        await(() -> centralHost.authorityState() == AuthorityState.OPERATIONAL, "CentralEngine Satellite");
        await(() -> agentHost.authorityState() == AuthorityState.OPERATIONAL, "Agent Satellite");
        centralPep = new KybernetesThemisAuthorizer(centralHost.localAuthoriser(), centralHost.operations(), CLOCK);
    }

    @AfterAll
    static void stopLiveThemis() throws Exception {
        for (AutoCloseable resource : new AutoCloseable[] {agentHost, centralHost}) {
            if (resource != null) {
                resource.close();
            }
        }
        if (database != null) {
            database.stop();
        }
        if (keycloak != null) {
            keycloak.close();
        }
    }

    static CompositeRecoveryVerifier recoveryVerifier(
            ThemisIntegrityRestorationEvidence themisEvidence,
            java.util.concurrent.atomic.AtomicReference<Map<String, Boolean>> readiness) {
        EssentialServiceEvidenceSource services = serviceEvidence();
        ThemisCauseResolutionVerifier causeResolution = new ThemisCauseResolutionVerifier(
                member -> new CentralManagementStatusReport(CentralManagementStatus.INDETERMINATE, true,
                        Map.copyOf(readiness.get())),
                Set.of("themis-central-a"), themisEvidence, services, CLOCK);
        return new CompositeRecoveryVerifier(services, themisEvidence,
                centralHost::authorityState, controls::activeCauses, causeResolution, CLOCK);
    }

    static EssentialServiceEvidenceSource serviceEvidence() {
        return new EssentialServiceEvidenceSource() {
            /** Supply the fixture’s complete service assessment at the requested evaluation time. */
            @Override
            public List<ServiceAssessment> currentAssessments(Instant now) {
                return functioningServices(now);
            }

            /** Supply path-specific observations separately from general service availability. */
            @Override
            public List<ServiceMemberEvidence> evidenceSince(String serviceId, String capabilityPath,
                                                             long decisionEpoch, Instant notBefore, Instant now) {
                ServiceMemberEvidence evidence = auditCapturePathEvidence.get();
                if (evidence == null || !evidence.serviceId().equals(serviceId)
                        || !evidence.capabilityPath().equals(capabilityPath)
                        || evidence.decisionEpoch() != decisionEpoch || !evidence.observedAt().isAfter(notBefore)) {
                    return List.of();
                }
                return List.of(evidence);
            }
        };
    }

    static long currentControlEpoch() {
        try {
            return controls == null ? 0 : controls.current().controlEpoch();
        } catch (Exception unavailable) {
            return 0;
        }
    }

    /**
     * Test-fixture reset between control scenarios in the shared container. It deliberately bypasses the production
     * store, which offers no way to discard an unresolved cause; it is never used by production code.
     */
    static void resetControlFixture() throws Exception {
        auditCaptureEvidence.set(null);
        auditCapturePathEvidence.set(null);
        try (java.sql.Connection connection = controlDataSource.getConnection();
             java.sql.Statement statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE kybernetes_control_cause SET resolved_epoch = control_epoch + 1 "
                    + "WHERE resolved_epoch IS NULL");
            statement.executeUpdate("UPDATE kybernetes_control_state SET state = 'NONE', "
                    + "control_epoch = control_epoch + 1 WHERE singleton = TRUE");
        }
    }

    static List<ServiceAssessment> functioningServices(Instant now) {
        List<ServiceAssessment> services = new ArrayList<>();
        for (String serviceId : EssentialServiceAssessor.REQUIRED_SERVICE_IDS) {
            ServiceAssessment captureEvidence = serviceId.equals(EssentialServiceAssessor.AUDIT_CAPTURE)
                    ? auditCaptureEvidence.get() : null;
            services.add(captureEvidence != null ? captureEvidence
                    : new ServiceAssessment(serviceId, ServiceCondition.AVAILABLE, 2, 2, true,
                            now.minusSeconds(1), now.plusSeconds(30), Set.of("central-a", "central-b"),
                            "MEMBERS_FUNCTIONAL"));
        }
        return services;
    }

    static HostProcessingGate agentGate(java.util.concurrent.atomic.AtomicReference<SignedPassport> passport) {
        ComponentIdentity self = new ComponentIdentity(AGENT_INSTANCE, 1);
        ThemisProcessingAuthorizer authorizer = new ThemisProcessingAuthorizer(agentHost.localAuthoriser(),
                passport::get, workClass -> hostedWorkRequest());
        HostProcessingGate gate = new HostProcessingGate(self, CLOCK, Duration.ofMinutes(5), work -> true,
                authorizer);
        assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));
        Instant issuedAt = CLOCK.instant();
        assertTrue(gate.installGrant(new PermissionGrant(UUID.randomUUID(), self, PermissionScope.NORMAL, 1, 1,
                issuedAt, issuedAt.plus(Duration.ofMinutes(4)))));
        return gate;
    }

    /**
     * Host-owned facts for the representative hosted-processing context. The Satellite deliberately reports
     * non-Kybernetes contexts as UNAVAILABLE unless the host supplies such a source; this source establishes the
     * host location itself and accepts only a recent request instant, rather than echoing arbitrary claims.
     */
    static net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts hostedWorkFacts(
            String contextId, AuthorisationRequestItem request) {
        net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus invalid =
                net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus.INVALID;
        Instant now = CLOCK.instant();
        Instant claimed = request.associatedInstant();
        if (!HOSTED_WORK_CONTEXT.equals(contextId) || claimed == null
                || claimed.isAfter(now.plusSeconds(1)) || claimed.isBefore(now.minusSeconds(30))
                || !KybernetesOperationCatalogue.hostLocation().equals(request.associatedLocation())) {
            return new net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts(invalid, null, null, null,
                    null);
        }
        return new net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts(
                net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus.VERIFIED, HOSTED_WORK_CONCEPT,
                AuthorisationDictionary.CHANGE_FUNCTION, claimed, KybernetesOperationCatalogue.hostLocation());
    }

    static AuthorisationRequest hostedWorkRequest() {
        AuthorisationRequestItem item = new AuthorisationRequestItem(HOSTED_WORK_CONCEPT, List.of(), null,
                AuthorisationDictionary.CHANGE_FUNCTION, CLOCK.instant(), KybernetesOperationCatalogue.hostLocation());
        return new AuthorisationRequest(UUID.randomUUID(), HOSTED_WORK_CONTEXT, List.of(item));
    }

    static HostSatelliteSettings settings(String nodeId, String evidence) {
        return new HostSatelliteSettings(nodeId, evidence, Set.of(THEMIS_CENTRAL), Duration.ofSeconds(4),
                Duration.ofSeconds(4), Duration.ofSeconds(5), Duration.ofMillis(250), Duration.ofSeconds(30));
    }

    /** Build the synthetic Role and privilege set used by the live host-local enforcement tests. */
    public static PolicyRepositoryContent policy() {
        KybernetesOperationCatalogue catalogue = new KybernetesOperationCatalogue(
                new InMemoryAuthorisationContextRegistry());
        // Explicit, wildcard-free privileges: one Kybernetes information concept per item, carrying exactly the
        // governed Themis functions its contexts use (see kybernetes/README.md, "Themis information types").
        List<TopicMask> accessChange = List.of(mask(AuthorisationDictionary.ACCESS_FUNCTION),
                mask(AuthorisationDictionary.CHANGE_FUNCTION));
        List<TopicMask> change = List.of(mask(AuthorisationDictionary.CHANGE_FUNCTION));
        List<TopicMask> access = List.of(mask(AuthorisationDictionary.ACCESS_FUNCTION));
        AuthorisationProfileItem agentItem = item("item.kybernetes-agent-participation", List.of(
                mask(catalogue.concept(KybernetesOperation.AGENT_HEARTBEAT))), accessChange);
        AuthorisationProfileItem hostedItem = item("item.representative-hosted-processing",
                List.of(mask(HOSTED_WORK_CONCEPT)), change);
        AuthorisationProfileItem controlItem = item("item.kybernetes-global-control",
                List.of(mask(catalogue.concept(KybernetesOperation.GLOBAL_HOLD))), change);
        AuthorisationProfileItem targetItem = item("item.kybernetes-target-administration",
                List.of(mask(catalogue.concept(KybernetesOperation.TARGET_ACTIVATE))), accessChange);
        AuthorisationProfileItem stateItem = item("item.kybernetes-state-read",
                List.of(mask(catalogue.concept(KybernetesOperation.SYSTEM_STATE_READ))), access);
        AuthorisationProfile agentProfile = new AuthorisationProfile("kybernetes-agent-profile",
                "Kybernetes Agent participation", List.of(agentItem.id(), hostedItem.id()), List.of());
        AuthorisationProfile operatorProfile = new AuthorisationProfile("kybernetes-operator-profile",
                "Kybernetes operations", List.of(controlItem.id(), targetItem.id(), stateItem.id()), List.of());
        return new PolicyRepositoryContent("software-0.0.2", Map.of("kybernetes-policy",
                new NamedPolicy("kybernetes-policy", "Kybernetes live verification policy")),
                Map.of(agentItem.id(), agentItem, hostedItem.id(), hostedItem, controlItem.id(), controlItem,
                        targetItem.id(), targetItem, stateItem.id(), stateItem),
                Map.of(agentProfile.id(), agentProfile, operatorProfile.id(), operatorProfile),
                Map.of(ROLE_AGENT, new Role(ROLE_AGENT, "Kybernetes Agent", List.of(), List.of(agentProfile.id())),
                        ROLE_OPERATOR, new Role(ROLE_OPERATOR, "Kybernetes operator", List.of(),
                                List.of(operatorProfile.id()))),
                Map.of());
    }

    static AuthorisationProfileItem item(String id, List<TopicMask> concepts, List<TopicMask> functions) {
        AuthorisationConcern concern = new AuthorisationConcern(concepts, functions, TemporalBoundary.universal(),
                LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(concepts, functions,
                TemporalBoundary.universal(), LocationBoundary.universal());
        return new AuthorisationProfileItem(id, id, List.of(concern), List.of(privilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    static TopicMask mask(Topic topic) {
        return TopicMask.fromCanonicalExpression(topic.getCanonicalNameWithVersion(), false);
    }

    static void assignRole(DataSource source, String identityId, String roleId) throws Exception {
        try (var connection = source.getConnection(); var statement = connection.prepareStatement(
                "INSERT INTO themis_identity_role_assignment (assignment_id, identity_id, role_id, granted_by) "
                        + "VALUES (?, ?, ?, ?)")) {
            statement.setObject(1, UUID.randomUUID());
            statement.setString(2, identityId);
            statement.setString(3, roleId);
            statement.setString(4, "kybernetes-live-bootstrap");
            statement.executeUpdate();
        }
    }

    static void await(BooleanSupplier condition, String description) {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(45));
        while (Instant.now().isBefore(deadline)) {
            if (condition.getAsBoolean()) {
                return;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new AssertionError("interrupted awaiting " + description, interrupted);
            }
        }
        throw new AssertionError("timed out awaiting " + description);
    }

}
