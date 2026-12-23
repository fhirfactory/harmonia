/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteSupport.*;
import static net.fhirfactory.harmonia.kleio.core.AuditGranularity.*;
import static net.fhirfactory.harmonia.kleio.core.AuditPriority.*;
import static net.fhirfactory.harmonia.kleio.core.AuditCaptureOutcome.Status.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.kleio.core.*;
import net.fhirfactory.harmonia.kybernetes.agent.control.*;
import net.fhirfactory.harmonia.kybernetes.api.domain.*;
import net.fhirfactory.harmonia.kybernetes.host.themis.*;
import net.fhirfactory.harmonia.model.core.information.entity.*;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.*;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.QualityGrade;
import net.fhirfactory.harmonia.model.core.naming.*;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.policy.*;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.*;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.passport.*;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Two authenticated producer roles exercise Agent overloads through a live
 * Central and registered Satellite. Local grants seed the operating state.
 * The downstream recorder measures dispatch only and never returns success.
 */
class KleioAgentAuthorityLiveIT {
    private static final Clock CLOCK = Clock.systemUTC();
    private static final Topic C = Topic.builder().addEntry("System", "Synthetic", "1")
            .addEntry("Concept", "Configuration", "2").build();
    private static final ContainerMetadata BOX = ContainerMetadata.of(C, C, "text/plain");
    private static final ContentMetadata TEXT = ContentMetadata.of(C, C, "text/plain", ContentDetail.empty());
    private static final String DATA = "Aé\n";
    private static final String ROLE = "role.audit-producer";
    private static final SoftwareComponentInstanceReference A =
            new SoftwareComponentInstanceReference("Alpha", C, new UUID(1, 2));
    private static final SoftwareComponentInstanceReference B =
            new SoftwareComponentInstanceReference("alpha", C, new UUID(1, 3));

    /** Add an isolated submission-only Role to a fresh live repository and bind the two verified identities. */
    private static void provision(DataSourceFixture fixture, KeycloakProviderFixture identities) throws Exception {
        var current = loadFoundationPolicyRepository();
        var definition = GovernedKybernetesVocabulary.governedCatalogue().find("kleioSubmit").orElseThrow();
        var concepts = List.of(TopicMask.fromCanonicalExpression(definition.concept().getCanonicalNameWithVersion(), false));
        var functions = List.of(TopicMask.fromCanonicalExpression(definition.function().getCanonicalNameWithVersion(), false));
        var concern = new AuthorisationConcern(concepts, functions, TemporalBoundary.universal(),
                LocationBoundary.universal(), List.of(TopicMask.all()));
        var privilege = new AuthorisationPrivilege(concepts, functions, TemporalBoundary.universal(), LocationBoundary.universal());
        var item = new AuthorisationProfileItem("capture", "capture", List.of(concern), List.of(privilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING, List.of(definition.contextId()));
        var items = new HashMap<>(current.profileItems());
        items.put(item.id(), item);
        var roles = new HashMap<>(current.roles());
        roles.put(ROLE, new Role(ROLE, ROLE, List.of(item.id()), List.of()));
        var revision = new PolicyRepositoryContent("software-0.0.3", current.policies(), items,
                current.profiles(), roles, current.roleRetrievalScopes());
        var operation = UUID.randomUUID();
        var stored = fixture.store.commit(fixture.repositoryCodec.encode(revision),
                fixture.repositoryCodec.sha256(revision), operation, identities.administrator.identityId(), 1);
        var release = fixture.store.releaseOccurrence(operation, stored);
        fixture.store.confirmEligibility(operation, stored, release.occurrenceId());
        for (var actor : List.of(identities.user, identities.administrator)) {
            try (var connection = fixture.dataSource.getConnection();
                 var statement = connection.prepareStatement("INSERT INTO themis_identity_role_assignment "
                         + "(assignment_id, identity_id, role_id, granted_by) VALUES (?, ?, ?, ?)")) {
                statement.setObject(1, UUID.randomUUID());
                statement.setString(2, actor.identityId());
                statement.setString(3, ROLE);
                statement.setString(4, identities.bootstrap.identityId());
                statement.executeUpdate();
            }
        }
    }

    /** Start real encrypted currency distribution and await a signed, locally usable policy. */
    @Test @Timeout(180)
    void liveHost(@TempDir Path directory) throws Exception {
        try (var keys = KeycloakProviderFixture.start();
             var database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                     .withDatabaseName("themis").withUsername("themis").withPassword(DB_PASSWORD)) {
            database.start();
            var fixture = createCentralFixture(database, directory, keys.verifier, keys.bootstrapEvidence,
                    keys.userEvidence, keys.administratorEvidence, keys.userEvidence);
            provision(fixture, keys);
            var ports = new HashSet<>(keys.mappedHostPorts());
            int central = ThemisCentralSatelliteIntegritySupport.reservePort(ports);
            int sender = ThemisCentralSatelliteIntegritySupport.reservePort(ports);
            var file = createJGroupsKeyStore(directory.resolve("control.jceks"));
            java.util.function.IntFunction<JGroupsTransportConfiguration> config = port ->
                    new JGroupsTransportConfiguration("127.0.0.1", port, List.of("127.0.0.1[" + central + "]"),
                            List.of("127.0.0.1/" + central, "127.0.0.1/" + sender), file.toString(),
                            "JCEKS", "themis-jgroups-test-password", "themis-test");
            var gates = ThemisCentralSatelliteIntegritySupport.operationalGates(fixture);
            assertTrue(gates.first().completeStartup());
            var management = ThemisCentralManagementTestSupport.create(fixture, keys.verifier, gates.first(), gates.second());
            var signer = new CentralHeartbeatSigner(fixture.keys.getPrivate(), "central-live-key",
                    fixture.heartbeatCodec, fixture.signatures);
            var contexts = new AuditInvocationAuthority(GovernedKybernetesVocabulary.governedCatalogue(), CLOCK, "agent-host");
            var settings = new HostSatelliteSettings(SATELLITE_ID, keys.userEvidence, Set.of("central-a"),
                    Duration.ofSeconds(3), Duration.ofSeconds(3), Duration.ofSeconds(1),
                    Duration.ofMillis(500), Duration.ofSeconds(15));
            try (var provider = centralNode("central-a", fixture, config.apply(central), keys.verifier,
                    satelliteControlAuthorizer(fixture, new AtomicInteger(), keys.user), fixture.snapshotSigner,
                    signer, gates.first(), management.first());
                 var host = HostLocalThemisSatellite.overJGroups(settings, () -> fixture.trustAnchors,
                         "themis-live-cluster", config.apply(sender), CLOCK, contexts)) {
                contexts.register(host.contextRegistry());
                provider.start();
                host.start();
                await(() -> host.authorityState() == AuthorityState.OPERATIONAL, Duration.ofSeconds(20), "local currency");
                var passports = new PassportService(keys.verifier, fixture.eligibility, fixture.store,
                        fixture.repositoryCodec, fixture.validator, fixture.ledger,
                        new PassportSigner(fixture.keys.getPrivate(), "central-live-key", fixture.passportCodec,
                                fixture.signatures), new PassportVerifier(() -> fixture.trustAnchors, fixture.passportCodec,
                        fixture.signatures, fixture.ledger, CLOCK), occurrence -> true, (signal, reason) -> { },
                        CLOCK, Duration.ofHours(2));
                var credentials = Map.of(A, passports.issue(keys.userEvidence, ROLE, Duration.ofMinutes(5)),
                        B, passports.issue(keys.administratorEvidence, ROLE, Duration.ofMinutes(5)));
                var gatesById = new HashMap<SoftwareComponentInstanceReference,HostProcessingGate>();
                for (var me : List.of(A,B)) {
                    var identity = new ComponentIdentity(me, 1);
                    var gate = new HostProcessingGate(identity, CLOCK, Duration.ofSeconds(3),
                            work -> host.authorityState() == AuthorityState.OPERATIONAL,
                            work -> contexts.decide(host.localAuthoriser(), credentials.get(me),
                                    AuditInvocationAuthority.Purpose.SUBMISSION).permits());
                    assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));
                    var now = CLOCK.instant();
                    assertTrue(gate.installGrant(new PermissionGrant(UUID.randomUUID(), identity,
                            PermissionScope.NORMAL, 1, 1, now, now.plusMillis(2500))));
                    gatesById.put(me, gate);
                }
                exercise(gatesById);
                for (var me : List.of(A,B)) {
                    var now = CLOCK.instant();
                    assertTrue(gatesById.get(me).installGrant(new PermissionGrant(UUID.randomUUID(),
                            new ComponentIdentity(me, 1), PermissionScope.NORMAL, 1, 1, now, now.plusMillis(2500))));
                }
                configurations(gatesById);
            }
        }
    }

    /** Trusted raw classification and independently selected source requirements. */
    private static final class Source implements NormalAuditHost.Source {
        private Topic extracted;
        private boolean required;

        /** Read the revision classification from the IU, or use the host's raw source facts. */
        @Override public AuditAgent.Decision inspect(InformationUnit unit, InformationRepresentation representation) {
            return new AuditAgent.Decision(AuditAgent.Obligation.OPTIONAL,
                    unit == null ? extracted : unit.getInformationConcept(), required,
                    List.of(AuditParcel.auditCompartmentTopic()));
        }
    }

    /** Use the production component binding and the live, submission-specific processing gate. */
    private static NormalAuditHost bind(SoftwareComponentInstanceReference me, HostProcessingGate gate,
                                         AuditAgent.Configuration settings, Source source) {
        return new NormalAuditHost(me, settings,
                () -> gate.evaluate(ProcessingWorkClass.NORMAL).permitted(), source);
    }

    /** A downstream observation has no persistence or receipt authority. */
    private static void exercise(Map<SoftwareComponentInstanceReference,HostProcessingGate> gates) throws Exception {
        var seen = new LinkedBlockingQueue<AuditSatellite.Submission>();
        var timing = AuditTiming.supplied();
        try (var satellite = new AuditSatellite(timing.dispatch(), (batch, remaining) -> {
            for (var submission : batch) {
                assertTrue(gates.get(submission.parcel().getOrigin()).evaluate(ProcessingWorkClass.NORMAL).permitted());
                seen.add(submission);
            }
            return Map.of();
        })) {
            for (var me : List.of(A,B)) {
                var priority = me.equals(A) ? MEDIUM : LOW;
                var source = new Source();
                var binding = bind(me, gates.get(me), new AuditAgent.Configuration(priority,
                        me.equals(A) ? AuditLevelAssignment.NORMAL : AuditLevelAssignment.COARSE), source);
                var agent = new AuditAgent(me, binding, satellite, CLOCK);
                var unit = InformationUnit.builder().id(UUID.randomUUID()).description("").informationConcept(C)
                        .quality(InformationQuality.of("synthetic", QualityGrade.INFORMATIONAL, Map.of()))
                        .metadata(InformationMetadata.initial(C).withOrigin(OriginMetadata.unknown()
                                .establishSourceSystem(C).establishEntryInstant(CLOCK.instant())))
                        .representation(InformationRepresentation.of(BOX, TEXT, Content.inlineText(DATA))).build()
                        .withPersistenceLifecycle(PersistenceLifecycleMetadata.notEstablished().withManagedRevision(7));
                check(seen, me, agent.auditContent(me, unit, COARSE, HIGH), HIGH, C, unit);
                check(seen, me, agent.auditContent(me, unit, COARSE), priority, C, unit);
                check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE, HIGH), HIGH, null, null);
                check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE), priority, null, null);
                source.extracted = C;
                check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, C, COARSE, HIGH), HIGH, C, null);
                check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, C, COARSE), priority, C, null);
                check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE, HIGH), HIGH, C, null);
                assertEquals(FAILED, agent.auditContent(me, BOX, TEXT, DATA, null, HIGH).status());
                assertEquals(FAILED, agent.auditContent(me, BOX, TEXT, DATA, COARSE, null).status());
                assertEquals(FAILED, agent.auditContent(me, BOX, TEXT, DATA,
                        AuditParcel.auditCompartmentTopic(), COARSE, HIGH).status());
                source.extracted = null;
                source.required = true;
                assertEquals(FAILED, agent.auditContent(me, BOX, TEXT, DATA, COARSE, HIGH).status());
                assertTrue(seen.isEmpty());
                source.extracted = C;
                check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE), priority, C, null);
                var foreign = me.equals(A) ? B : A;
                assertThrows(SecurityException.class, () -> binding.configuration(foreign));
                assertEquals(DENIED, agent.auditContent(foreign, BOX, TEXT, DATA, COARSE).status());
                check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE), priority, C, null);
            }
        }
        assertTrue(seen.isEmpty());
    }

    /** Concurrent construction and priority isolation use separate recording lanes and the same live authority. */
    private static void configurations(Map<SoftwareComponentInstanceReference,HostProcessingGate> gates)
            throws Exception {
        var barrier = new CyclicBarrier(2);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var runs = new ArrayList<Future<Void>>();
            for (var me : List.of(A, B)) {
                runs.add(pool.submit(() -> {
                    var seen = new LinkedBlockingQueue<AuditSatellite.Submission>();
                    var priority = me.equals(A) ? MEDIUM : LOW;
                    var source = new Source();
                    var binding = bind(me, gates.get(me), new AuditAgent.Configuration(priority,
                            me.equals(A) ? AuditLevelAssignment.NORMAL : AuditLevelAssignment.COARSE), source);
                    try (var satellite = new AuditSatellite(AuditTiming.supplied().dispatch(), (batch, remaining) -> {
                        assertTrue(gates.get(me).evaluate(ProcessingWorkClass.NORMAL).permitted());
                        seen.addAll(batch);
                        return Map.of();
                    })) {
                        barrier.await(3, TimeUnit.SECONDS);
                        var agent = new AuditAgent(me, binding, satellite, CLOCK);
                        check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE), priority, null, null);
                        barrier.await(3, TimeUnit.SECONDS);
                        var result = agent.auditContent(me, BOX, TEXT, DATA, NORMAL);
                        if (me.equals(A)) {
                            check(seen, me, result, MEDIUM, null, null);
                            check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, NORMAL, LOW), LOW, null, null);
                            var omitted = agent.auditContent(me, BOX, TEXT, DATA, NORMAL);
                            check(seen, me, omitted, MEDIUM, null, null);
                            var explicit = agent.auditContent(me, BOX, TEXT, DATA, NORMAL, MEDIUM);
                            check(seen, me, explicit, MEDIUM, null, null);
                            assertNotEquals(omitted.occurrence(), explicit.occurrence());
                            var highDefault = bind(me, gates.get(me),
                                    new AuditAgent.Configuration(MANDATORY, AuditLevelAssignment.NORMAL), source);
                            assertEquals(FILTERED, new AuditAgent(me, highDefault, satellite, CLOCK)
                                    .auditContent(me, BOX, TEXT, DATA, FINE, LOW).status());
                        } else {
                            assertEquals(FILTERED, result.status());
                            assertTrue(seen.isEmpty());
                            check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE, HIGH), HIGH, null, null);
                            check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE), LOW, null, null);
                        }
                        assertTrue(seen.isEmpty());
                        assertThrows(NullPointerException.class, () -> new AuditAgent(me,
                                bind(me, gates.get(me), null, source), satellite, CLOCK));
                        try (var input = AuditTiming.class.getResourceAsStream("/kleio-timing.xml")) {
                            var xml = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                            byte[] missing = xml.replaceAll("(?m)^.*agent.submission.*$", "")
                                    .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                            assertThrows(IllegalArgumentException.class, () -> AuditTiming.read(
                                    new java.io.ByteArrayInputStream(missing)));
                        }
                        check(seen, me, agent.auditContent(me, BOX, TEXT, DATA, COARSE), priority, null, null);
                    }
                    assertTrue(seen.isEmpty());
                    return null;
                }));
            }
            for (var run : runs) run.get(10, TimeUnit.SECONDS);
        }
    }

    /** Verify occurrence, instruction, exact source bytes, revision, metadata and classification independently. */
    private static void check(BlockingQueue<AuditSatellite.Submission> seen, SoftwareComponentInstanceReference me,
                              AuditCaptureOutcome outcome, AuditPriority priority, Topic topic, InformationUnit unit) {
        assertEquals(INDETERMINATE, outcome.status());
        var submission = seen.remove();
        assertEquals(me, submission.parcel().getOrigin());
        assertEquals(outcome.occurrence(), submission.parcel().getIdentifier());
        assertEquals(priority, submission.priority());
        assertEquals(Optional.ofNullable(topic), submission.parcel().getClassification());
        assertSame(unit, submission.unit());
        if (unit != null) assertEquals(7, unit.getMetadata().getPersistenceLifecycle().getManagedRevision().orElseThrow());
        var info = submission.parcel().getInformation();
        assertEquals(BOX, info.getContainerMetadata());
        assertEquals(TEXT, info.getContentMetadata());
        assertArrayEquals(new byte[] {65, -61, -87, 10}, info.getContent().getData().orElseThrow());
    }
}
