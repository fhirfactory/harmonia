/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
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
import net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.control.CompositeRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.control.ThemisCauseResolutionVerifier;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport;
import net.fhirfactory.harmonia.themis.core.management.valuesets.CentralManagementStatus;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlStateRecoveryMonitor;
import net.fhirfactory.harmonia.kybernetes.central.control.KybernetesThemisControlSink;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.service.ServiceMemberEvidence;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.kybernetes.central.repository.AuthoritativePostgres;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlStateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcTargetRevisionStore;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostLocalThemisSatellite;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostSatelliteSettings;
import net.fhirfactory.harmonia.kybernetes.host.themis.ProvisionedAgentIdentityBinding;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Integrated DR-7 verification: Kybernetes CentralEngine and Agent hosts enforce decisions of their host-local
 * Themis Satellite, using live Keycloak identity evidence and the live PostgreSQL Themis policy repository,
 * Passport ledger, role eligibility and {@link PassportService}.
 *
 * <p><b>Live elements.</b> Keycloak 26 (OIDC evidence and JWKS verification), PostgreSQL 16.5 (Themis repository,
 * eligibility and Passport ledger tables plus the Kybernetes control tables), real Ed25519 snapshot, heartbeat and
 * Passport signatures, real {@link PassportService} issuance and revocation, the real Satellite PDP composed by
 * {@link HostLocalThemisSatellite}, and the real Kybernetes PEPs ({@link KybernetesThemisAuthorizer} on the
 * CentralEngine host, {@link HostProcessingGate} with {@link ThemisProcessingAuthorizer} on the Agent host).</p>
 *
 * <p><b>Qualification.</b> Signed heartbeats and snapshots reach the Satellites through
 * {@link LiveAuthorityChannel}, an in-process implementation of the Themis {@link SatelliteControlChannel} contract
 * that verifies registration evidence through the live Keycloak verifier and serves the live ledger's revocation
 * currency. The JGroups Themis Central distribution leg is not re-executed here; it is covered by Themis's own
 * accepted {@code ThemisCentralSatelliteLiveIT}.</p>
 */
public class HostLocalThemisAuthorisationLiveIT {
    private static final String ROLE_AGENT = "role.kybernetes-agent";
    private static final String ROLE_OPERATOR = "role.kybernetes-operator";
    private static final String THEMIS_CENTRAL = "themis-central-test";
    private static final String DB_PASSWORD = "kybernetes-themis-live-password";
    public static final Topic HOSTED_WORK_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Service:000\\.001=RepresentativeHostedProcessing");
    public static final String HOSTED_WORK_CONTEXT = "representative.hosted.processing";
    private static final Clock CLOCK = Clock.systemUTC();
    private static final SoftwareComponentInstanceReference AGENT_INSTANCE = new SoftwareComponentInstanceReference(
            "Harmonia", Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=ergon"),
            UUID.fromString("5d7a1a0e-4c55-4a51-9c7e-6c1f0f7b9a01"));
    private static final SoftwareComponentInstanceReference OTHER_INSTANCE = new SoftwareComponentInstanceReference(
            "Harmonia", Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=ergon"),
            UUID.fromString("5d7a1a0e-4c55-4a51-9c7e-6c1f0f7b9a02"));

    private static KeycloakProviderFixture keycloak;
    private static PostgreSQLContainer database;
    private static PassportService passports;
    private static JdbcControlStateStore controls;
    private static ControlPlaneSnapshotReader snapshotReader;
    private static final AtomicBoolean revocationAuditAvailable = new AtomicBoolean(true);
    private static final java.util.concurrent.atomic.AtomicReference<ServiceAssessment> auditCaptureEvidence =
            new java.util.concurrent.atomic.AtomicReference<>();
    private static final java.util.concurrent.atomic.AtomicReference<ServiceMemberEvidence> auditCapturePathEvidence =
            new java.util.concurrent.atomic.AtomicReference<>();
    private static AuditCaptureOutcomeObserver auditCaptureObserver;
    private static final List<StateChangeNotice> controlNotices = new CopyOnWriteArrayList<>();
    private static final AtomicInteger cacheInvalidations = new AtomicInteger();
    private static final List<String> controlSignalTrace = new CopyOnWriteArrayList<>();
    private static LiveAuthorityChannel centralChannel;
    private static LiveAuthorityChannel agentChannel;
    private static HostLocalThemisSatellite centralHost;
    private static HostLocalThemisSatellite agentHost;
    private static KybernetesThemisAuthorizer centralPep;
    private static TrustAnchors trustAnchors;
    private static KybernetesThemisControlSink themisSink;
    private static javax.sql.DataSource controlDataSource;
    private static final Map<String, Boolean> REPOSITORY_RESTORED = Map.of(
            "authoritativeRepositoryAvailable", true, "repositoryIntegrityVerified", true,
            "revisionEligibilityVerified", true, "haPairLossEstablished", false,
            "processingPermissionConfirmed", true, "mandatoryAuditCaptureAvailable", true);

    @BeforeAll
    static void startLiveThemis() throws Exception {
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

        PolicyRepositoryContent content = policy();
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
                HostLocalThemisAuthorisationLiveIT::currentControlEpoch,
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
        MandatoryAuditCapture mandatoryAuditCapture = occurrence -> auditCaptureObserver.capture(
                () -> revocationAuditAvailable.get() || !"PASSPORT_REVOKED".equals(occurrence.outcomeCode()));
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
                () -> trustAnchors, agentChannel, CLOCK, HostLocalThemisAuthorisationLiveIT::hostedWorkFacts);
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

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7/KYBERNETES-SECURITY privilege separation and identity binding on the CentralEngine host")
    void agentAndAdministrativePrivilegesAreSeparatedAndIdentityBound() {
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        SignedPassport operator = passports.issue(keycloak.administratorEvidence, ROLE_OPERATOR,
                Duration.ofMinutes(10));
        Set<KybernetesOperation> agentOperations = EnumSet.of(KybernetesOperation.AGENT_REGISTER,
                KybernetesOperation.AGENT_DEREGISTER, KybernetesOperation.AGENT_HEARTBEAT,
                KybernetesOperation.AGENT_OBSERVATION, KybernetesOperation.AGENT_STATE_READ);
        Set<KybernetesOperation> administrativeOperations = EnumSet.of(KybernetesOperation.TARGET_READ,
                KybernetesOperation.TARGET_ACTIVATE, KybernetesOperation.TARGET_ROLLBACK,
                KybernetesOperation.GLOBAL_HOLD, KybernetesOperation.GLOBAL_RECOVERY,
                KybernetesOperation.SYSTEM_STATE_READ, KybernetesOperation.METRICS_READ);
        for (KybernetesOperation operation : agentOperations) {
            assertTrue(centralPep.permits(agent, operation), "Agent should hold " + operation);
            assertFalse(centralPep.permits(operator, operation), "operator must not hold " + operation);
        }
        for (KybernetesOperation operation : administrativeOperations) {
            assertTrue(centralPep.permits(operator, operation), "operator should hold " + operation);
            assertFalse(centralPep.permits(agent, operation), "Agent must not hold " + operation);
        }

        SignedPassport viaHeader = SignedPassportHeaderCodec.decode(SignedPassportHeaderCodec.encode(agent),
                new PassportCodec(new CanonicalJsonCodec())::decode);
        assertTrue(centralPep.permits(viaHeader, KybernetesOperation.AGENT_HEARTBEAT));

        ProvisionedAgentIdentityBinding binding = new ProvisionedAgentIdentityBinding(Map.of(
                keycloak.user.identityId(), Set.of(AGENT_INSTANCE)));
        assertTrue(binding.test(agent, AGENT_INSTANCE));
        assertFalse(binding.test(agent, OTHER_INSTANCE), "an Agent Passport cannot speak for another instance");
        assertFalse(binding.test(operator, AGENT_INSTANCE), "an unbound identity cannot speak for an instance");
    }

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7/DR-5 Themis refuses Kybernetes Roles to ineligible and bootstrap identities")
    void roleIssuanceRemainsGovernedByThemisEligibility() {
        assertThrows(RuntimeException.class,
                () -> passports.issue(keycloak.userEvidence, ROLE_OPERATOR, Duration.ofMinutes(5)),
                "an Agent identity cannot select the administrative Role");
        assertThrows(RuntimeException.class,
                () -> passports.issue(keycloak.bootstrapEvidence, ROLE_AGENT, Duration.ofMinutes(5)),
                "the bootstrap identity has no Kybernetes Role in normal operation");
        assertThrows(RuntimeException.class,
                () -> passports.issue("not-a-valid-oidc-token", ROLE_AGENT, Duration.ofMinutes(5)));
    }

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7 revocation stops CentralEngine admission and Agent host processing; reissue restores")
    void revocationIsEnforcedOnBothHostRolesAndReissueRestores() {
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        java.util.concurrent.atomic.AtomicReference<SignedPassport> current =
                new java.util.concurrent.atomic.AtomicReference<>(agent);
        HostProcessingGate gate = agentGate(current);
        assertTrue(centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT));
        var initial = gate.evaluate(ProcessingWorkClass.NORMAL);
        assertTrue(initial.permitted(), "Agent host work initially permitted; decision=" + initial);

        passports.revoke(agent, keycloak.userEvidence, "OPERATOR_REQUEST");

        await(() -> !centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT),
                "CentralEngine Satellite applies revocation currency");
        await(() -> !gate.evaluate(ProcessingWorkClass.NORMAL).permitted(),
                "Agent host processing stops after revocation");
        assertFalse(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted()
                && gate.evaluate(ProcessingWorkClass.NORMAL).permitted());

        SignedPassport reissued = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        current.set(reissued);
        await(() -> centralPep.permits(reissued, KybernetesOperation.AGENT_HEARTBEAT), "reissued Passport accepted");
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted(), "Agent host work restored by reissue");
        assertFalse(centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT), "revoked Passport stays revoked");
    }

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-8.3 audit-capture failure holds Kybernetes until post-assertion capture succeeds")
    void auditCaptureFailureHoldsUntilPostAssertionCaptureOutcome() throws Exception {
        SignedPassport operator = passports.issue(keycloak.administratorEvidence, ROLE_OPERATOR,
                Duration.ofMinutes(10));
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        SignedPassport sacrificial = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        resetControlFixture();
        assertEquals(ControlState.NONE, controls.current().state(),
                "control state before the induced failure; signal trace=" + controlSignalTrace);
        int noticesBefore = controlNotices.size();
        int invalidationsBefore = cacheInvalidations.get();
        revocationAuditAvailable.set(false);
        try {
            assertThrows(RuntimeException.class,
                    () -> passports.revoke(sacrificial, keycloak.userEvidence, "OPERATOR_REQUEST"));
        } finally {
            revocationAuditAvailable.set(true);
        }
        JdbcControlStateStore.ControlStateValue held = controls.current();
        assertEquals(ControlState.HOLD_GLOBAL, held.state(), "Themis integrity signal must persist HOLD_GLOBAL");
        assertEquals(noticesBefore + 1, controlNotices.size(),
                "one invalidation notice after persistence; signal trace=" + controlSignalTrace);
        assertEquals(invalidationsBefore + 1, cacheInvalidations.get(), "local cache invalidated after persistence");
        assertEquals(null, controlNotices.getLast().targetRevision(), "no active target is carried as absent");

        boolean agentMayRecover = centralPep.permits(agent, KybernetesOperation.GLOBAL_RECOVERY);
        assertFalse(agentMayRecover, "an Agent Passport cannot clear a global hold");
        assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());

        assertTrue(centralPep.permits(operator, KybernetesOperation.GLOBAL_RECOVERY),
                "the operator may request reassessment; that privilege does not itself clear anything");

        // The live Themis and PostgreSQL boundaries use the candidate verifier and monitor. The audit observation
        // reporter and remaining Echo service assessments are supplied through controlled test ports.
        java.util.concurrent.atomic.AtomicReference<Map<String, Boolean>> readiness =
                new java.util.concurrent.atomic.AtomicReference<>(REPOSITORY_RESTORED);
        ThemisIntegrityRestorationEvidence themisEvidence = new ThemisIntegrityRestorationEvidence(
                centralHost::authorityState, Duration.ofSeconds(4), CLOCK);
        CompositeRecoveryVerifier verifier = recoveryVerifier(themisEvidence, readiness);
        ControlStateRecoveryMonitor monitor = new ControlStateRecoveryMonitor(controls, verifier, CLOCK);
        List<ControlCause> causes = controls.activeCauses();
        assertEquals(1, causes.size(), "the Themis hold is attributed");
        assertEquals(ControlCause.Source.THEMIS, causes.getFirst().source());
        assertEquals("THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE", causes.getFirst().reasonCode());
        assertEquals(held.controlEpoch(), causes.getFirst().controlEpoch(), "cause bound to the hold decision");

        // Themis Central stops publishing signed heartbeats while its integrity gate is closed.
        centralChannel.muted.set(true);
        try {
            assertEquals(null, monitor.check(snapshotReader.read()), "first observation opens the evidence window");
            await(() -> centralHost.authorityState() != AuthorityState.OPERATIONAL,
                    "CentralEngine Satellite blocks without Themis heartbeats");
            Thread.sleep(4_500);
            assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING", verifier.assess(snapshotReader.read()).reasonCode(),
                    "the failed capture outcome blocks recovery before Themis participation is considered");
            ControlStateResult early = monitor.reassess(UUID.randomUUID(), held.controlEpoch(), "passport-operator",
                    snapshotReader.read());
            assertEquals(ControlStateResult.Status.REJECTED, early.status());
            assertEquals("RECOVERY_NOT_VERIFIED", early.reasonCode(), "operator reassessment cannot bypass evidence");
            assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());
        } finally {
            centralChannel.muted.set(false);
        }

        // A live Themis heartbeat alone is not capture evidence. The failed MandatoryAuditCapture outcome is
        // indeterminate service evidence, so neither automatic nor operator recovery can clear the cause.
        await(() -> centralHost.authorityState() == AuthorityState.OPERATIONAL, "Themis currency restored");
        Thread.sleep(4_500);
        for (int attempt = 0; attempt < 3; attempt++) {
            assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING",
                    verifier.assess(snapshotReader.read()).reasonCode());
            assertEquals(null, monitor.check(snapshotReader.read()), "no automatic clearance on heartbeat alone");
            Thread.sleep(500);
        }
        ControlStateResult reassessed = monitor.reassess(UUID.randomUUID(), held.controlEpoch(), "passport-operator",
                snapshotReader.read());
        assertEquals("RECOVERY_NOT_VERIFIED", reassessed.reasonCode());
        assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());

        // A later real Themis Passport issuance exercises the same mandatory capture provider. Its positive,
        // payload-free observation is post-assertion evidence for operational capture-function restoration.
        passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(5));
        java.util.concurrent.atomic.AtomicReference<ControlStateResult> automatic =
                new java.util.concurrent.atomic.AtomicReference<>();
        await(() -> {
            try {
                automatic.set(monitor.check(snapshotReader.read()));
                return automatic.get() != null;
            } catch (Exception unavailable) {
                return false;
            }
        }, "automatic audit-capture-function recovery");
        assertEquals(ControlStateResult.Status.APPLIED, automatic.get().status(), automatic.get().reasonCode());
        assertEquals(ControlState.NONE, controls.current().state());
        assertTrue(auditCaptureObserver.lastObservationAccepted());
        assertTrue(controls.activeCauses().isEmpty());
        assertTrue(controls.current().controlEpoch() > held.controlEpoch(), "verified recovery advances the epoch");
    }

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-8.3 Repository-integrity hold clears automatically only on corresponding current evidence")
    void repositoryIntegrityHoldClearsOnlyOnCorrespondingEvidence() throws Exception {
        resetControlFixture();
        await(() -> centralHost.authorityState() == AuthorityState.OPERATIONAL, "Themis currency before the hold");
        themisSink.request(net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal.HOLD_GLOBAL,
                "THEMIS_REPOSITORY_INTEGRITY_FAILURE");
        JdbcControlStateStore.ControlStateValue held = controls.current();
        assertEquals(ControlState.HOLD_GLOBAL, held.state());

        java.util.concurrent.atomic.AtomicReference<Map<String, Boolean>> readiness =
                new java.util.concurrent.atomic.AtomicReference<>(new java.util.HashMap<>(REPOSITORY_RESTORED));
        readiness.get().put("repositoryIntegrityVerified", false);
        ThemisIntegrityRestorationEvidence themisEvidence = new ThemisIntegrityRestorationEvidence(
                centralHost::authorityState, Duration.ofSeconds(4), CLOCK);
        CompositeRecoveryVerifier verifier = recoveryVerifier(themisEvidence, readiness);
        ControlStateRecoveryMonitor monitor = new ControlStateRecoveryMonitor(controls, verifier, CLOCK);
        assertEquals(null, monitor.check(snapshotReader.read()), "first observation opens the evidence window");
        Thread.sleep(4_500);
        assertEquals("THEMIS_REPOSITORY_NOT_RESTORED", verifier.assess(snapshotReader.read()).reasonCode(),
                "a live heartbeat with the repository still failing does not clear");

        // Repository repaired, but Themis re-asserts the same cause concurrently with verification.
        readiness.set(REPOSITORY_RESTORED);
        net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot before = snapshotReader.read();
        themisSink.request(net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal.HOLD_GLOBAL,
                "THEMIS_REPOSITORY_INTEGRITY_FAILURE");
        JdbcControlStateStore.ControlStateValue reasserted = controls.current();
        assertTrue(reasserted.controlEpoch() > before.authority().controlEpoch(), "re-assertion advances the epoch");
        assertEquals(1, controls.activeCauses().size(), "re-assertion keeps one attributed cause");
        assertEquals(null, monitor.check(before), "verification of the earlier snapshot cannot clear");
        ControlStateResult staleClear = controls.clearAfterVerifiedRecovery(UUID.randomUUID(),
                before.authority().controlEpoch(), "kybernetes.automatic-recovery", true);
        assertEquals("STALE_CONTROL_EPOCH", staleClear.reasonCode());
        ControlStateResult staleOperator = monitor.reassess(UUID.randomUUID(), before.authority().controlEpoch(),
                "passport-operator", snapshotReader.read());
        assertEquals("STALE_CONTROL_EPOCH", staleOperator.reasonCode());

        // Current, corresponding evidence after the re-assertion: automatic clearance, causes resolved atomically.
        java.util.concurrent.atomic.AtomicReference<ControlStateResult> automatic =
                new java.util.concurrent.atomic.AtomicReference<>();
        await(() -> {
            try {
                automatic.set(monitor.check(snapshotReader.read()));
                return automatic.get() != null;
            } catch (Exception unavailable) {
                return false;
            }
        }, "automatic verified recovery");
        assertEquals(ControlStateResult.Status.APPLIED, automatic.get().status(), automatic.get().reasonCode());
        assertEquals(ControlState.NONE, controls.current().state());
        assertTrue(controls.current().controlEpoch() > reasserted.controlEpoch(), "recovery advances the epoch");
        assertTrue(controls.activeCauses().isEmpty(), "the verified clear resolved the attributed cause");
    }

    private static CompositeRecoveryVerifier recoveryVerifier(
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

    private static EssentialServiceEvidenceSource serviceEvidence() {
        return new EssentialServiceEvidenceSource() {
            @Override
            public List<ServiceAssessment> currentAssessments(Instant now) {
                return functioningServices(now);
            }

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

    private static long currentControlEpoch() {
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
    private static void resetControlFixture() throws Exception {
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

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    @DisplayName("KYBERNETES-HALT-0002 independent recovery epoch advance is idempotent and restriction-safe")
    void independentHaltRecoveryUsesDurableCompareAndSetWithoutClearingHolds() throws Exception {
        resetControlFixture();
        try {
            JdbcControlStateStore.ControlStateValue initial = controls.current();
            UUID operationId = UUID.randomUUID();

            ControlStateResult advanced = controls.recordIndependentHaltRecovery(operationId,
                    initial.controlEpoch(), "central-a", true);

            assertEquals(ControlStateResult.Status.APPLIED, advanced.status(), advanced.reasonCode());
            assertEquals(initial.controlEpoch() + 1, advanced.controlEpoch());
            ControlStateResult replay = controls.recordIndependentHaltRecovery(operationId,
                    initial.controlEpoch(), "central-a", true);
            assertEquals(ControlStateResult.Status.APPLIED, replay.status());
            assertEquals(advanced.controlEpoch(), controls.current().controlEpoch(),
                    "idempotent retry does not consume another epoch");

            ControlStateResult stale = controls.recordIndependentHaltRecovery(UUID.randomUUID(),
                    initial.controlEpoch(), "central-a", true);
            assertEquals(ControlStateResult.Status.REJECTED, stale.status());
            assertEquals("STALE_CONTROL_EPOCH", stale.reasonCode());

            JdbcControlStateStore.ControlStateValue beforeUnverified = controls.current();
            ControlStateResult unverified = controls.recordIndependentHaltRecovery(UUID.randomUUID(),
                    beforeUnverified.controlEpoch(), "central-a", false);
            assertEquals(ControlStateResult.Status.REJECTED, unverified.status());
            assertEquals("RECOVERY_NOT_VERIFIED", unverified.reasonCode());
            assertEquals(beforeUnverified.controlEpoch(), controls.current().controlEpoch());

            ControlStateResult hold = controls.recordThemisCause(UUID.randomUUID(),
                    "THEMIS_REPOSITORY_AUDIT_UNAVAILABLE", "themis-central-a");
            assertEquals(ControlStateResult.Status.APPLIED, hold.status());
            ControlStateResult blocked = controls.recordIndependentHaltRecovery(UUID.randomUUID(),
                    hold.controlEpoch(), "central-a", true);
            assertEquals(ControlStateResult.Status.REJECTED, blocked.status());
            assertEquals("DURABLE_RESTRICTION_ACTIVE", blocked.reasonCode());
            assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());
            assertEquals(1, controls.activeCauses().size());
        } finally {
            resetControlFixture();
        }
    }

    private static List<ServiceAssessment> functioningServices(Instant now) {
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

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7 unregistered Satellite and lost Themis currency deny; restored currency resumes")
    void satelliteRegistrationAndCurrencyBoundAuthority() throws Exception {
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        LiveAuthorityChannel rejectedChannel = new LiveAuthorityChannel(keycloak.user.identityId(),
                centralChannel.snapshot, centralChannel.heartbeatSigner, centralChannel.ledger);
        // A genuine Keycloak token for an identity that deployment did not provision as this Satellite.
        try (HostLocalThemisSatellite impostor = new HostLocalThemisSatellite(
                settings("kyb-impostor-host", keycloak.administratorEvidence), () -> trustAnchors,
                rejectedChannel, CLOCK)) {
            impostor.start();
            await(() -> rejectedChannel.rejectedRegistrations.get() > 0, "impostor registration rejected");
            KybernetesThemisAuthorizer impostorPep = new KybernetesThemisAuthorizer(impostor.localAuthoriser(),
                    impostor.operations(), CLOCK);
            assertFalse(impostorPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT));
        }

        centralChannel.muted.set(true);
        try {
            await(() -> !centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT),
                    "lost Themis heartbeat currency blocks CentralEngine decisions");
        } finally {
            centralChannel.muted.set(false);
        }
        await(() -> centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT),
                "restored verified currency resumes decisions");
    }

    private static HostProcessingGate agentGate(java.util.concurrent.atomic.AtomicReference<SignedPassport> passport) {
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
    private static net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts hostedWorkFacts(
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

    private static AuthorisationRequest hostedWorkRequest() {
        AuthorisationRequestItem item = new AuthorisationRequestItem(HOSTED_WORK_CONCEPT, List.of(), null,
                AuthorisationDictionary.CHANGE_FUNCTION, CLOCK.instant(), KybernetesOperationCatalogue.hostLocation());
        return new AuthorisationRequest(UUID.randomUUID(), HOSTED_WORK_CONTEXT, List.of(item));
    }

    private static HostSatelliteSettings settings(String nodeId, String evidence) {
        return new HostSatelliteSettings(nodeId, evidence, Set.of(THEMIS_CENTRAL), Duration.ofSeconds(4),
                Duration.ofSeconds(4), Duration.ofSeconds(5), Duration.ofMillis(250), Duration.ofSeconds(30));
    }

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

    private static AuthorisationProfileItem item(String id, List<TopicMask> concepts, List<TopicMask> functions) {
        AuthorisationConcern concern = new AuthorisationConcern(concepts, functions, TemporalBoundary.universal(),
                LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(concepts, functions,
                TemporalBoundary.universal(), LocationBoundary.universal());
        return new AuthorisationProfileItem(id, id, List.of(concern), List.of(privilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    private static TopicMask mask(Topic topic) {
        return TopicMask.fromCanonicalExpression(topic.getCanonicalNameWithVersion(), false);
    }

    private static void assignRole(DataSource source, String identityId, String roleId) throws Exception {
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

    private static void await(BooleanSupplier condition, String description) {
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

    /**
     * In-process Themis Satellite control channel backed by live Themis Central-side evidence: registration evidence
     * is verified by the live Keycloak verifier, and every heartbeat carries the live ledger's current authority
     * epoch and revocation set, freshly signed by the Themis Central key.
     */
    private static final class LiveAuthorityChannel implements SatelliteControlChannel {
        private final String provisionedSatelliteIdentity;
        private final SignedSnapshot snapshot;
        private final CentralHeartbeatSigner heartbeatSigner;
        private final JdbcPassportLedger ledger;
        private final AtomicBoolean muted = new AtomicBoolean();
        private final AtomicInteger rejectedRegistrations = new AtomicInteger();
        private final List<String> registeredNodes = new ArrayList<>();
        private volatile Listener listener;

        LiveAuthorityChannel(String provisionedSatelliteIdentity, SignedSnapshot snapshot,
                             CentralHeartbeatSigner heartbeatSigner, JdbcPassportLedger ledger) {
            this.provisionedSatelliteIdentity = provisionedSatelliteIdentity;
            this.snapshot = snapshot;
            this.heartbeatSigner = heartbeatSigner;
            this.ledger = ledger;
        }

        @Override
        public void start(Listener value) {
            listener = value;
        }

        @Override
        public synchronized void register(String satelliteNodeId, String identityEvidence) {
            boolean accepted;
            try {
                VerifiedIdentity identity = keycloak.verifier.verify(identityEvidence);
                accepted = identity != null && provisionedSatelliteIdentity.equals(identity.identityId());
            } catch (Exception rejected) {
                accepted = false;
            }
            if (!accepted) {
                rejectedRegistrations.incrementAndGet();
                listener.registrationResult(satelliteNodeId, false, null, null);
                return;
            }
            registeredNodes.add(satelliteNodeId);
            listener.registrationResult(satelliteNodeId, true, heartbeat(), snapshot);
        }

        @Override
        public synchronized void poll(String satelliteNodeId, RepositoryRevision knownRevision) {
            if (muted.get() || !registeredNodes.contains(satelliteNodeId)) {
                return;
            }
            listener.heartbeat(heartbeat());
            if (knownRevision == null || !knownRevision.equals(snapshot.revision())) {
                listener.snapshot(snapshot);
            }
        }

        private net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat heartbeat() {
            var currency = ledger.currentCurrencySnapshot();
            return heartbeatSigner.sign(new CentralAuthorityHeartbeat(THEMIS_CENTRAL, snapshot.revision(),
                    currency.authorityEpoch(), currency.revocationSequence(), currency.revokedPassportIds(),
                    CLOCK.instant()));
        }

        @Override
        public void close() {
            listener = null;
        }
    }
}
