/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.net.ServerSocket;
import net.fhirfactory.harmonia.themis.central.distribution.ClusterPolicy;
import net.fhirfactory.harmonia.kleio.core.AuditInvocationAuthority;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;
import net.fhirfactory.harmonia.kleio.core.AuditAgent;
import net.fhirfactory.harmonia.kleio.core.AuditLevelAssignment;
import net.fhirfactory.harmonia.kleio.core.transport.AuditProducerHost;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditPriority;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditSatellite;
import net.fhirfactory.harmonia.kleio.core.transport.JGroupsAuditExchange;
import net.fhirfactory.harmonia.kleio.core.transport.ProtectedAuditChannel;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.jgroups.Address;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.kybernetes.central.launch.ThemisAuditCapture;
import net.fhirfactory.harmonia.kleio.core.AuditCaptureOutcome;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.*;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.themis.central.journal.*;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

import java.nio.file.attribute.PosixFilePermission;
import java.time.Duration;
import java.time.Clock;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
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
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;

import net.fhirfactory.harmonia.themis.central.bootstrap.*;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Controlled host with real protected journal, Themis adapter, JGroups and PostgreSQL. */
public class BootstrapWitness {
    /** Bind an ephemeral encryption key to both test endpoints without sharing signing keys. */
    private static JGroupsTransportConfiguration config(int port, int peer, Path path, String password) {
        return new JGroupsTransportConfiguration("127.0.0.1", port,
                List.of("127.0.0.1[" + port + "]", "127.0.0.1[" + peer + "]"),
                List.of("127.0.0.1/" + port, "127.0.0.1/" + peer), path.toString(), "JCEKS", password, "audit");
    }

    /** No keys or payloads are passed on the command line. */
    public static void main(String[] args) throws Exception {
        Path workspace = Files.createTempDirectory(Path.of(System.getProperty("java.io.tmpdir")), "port-");
        ClusterPolicy.run(workspace, policy -> {
            try (var sender = ClusterPolicy.importer(policy, 2);
                 var receiver = ClusterPolicy.importer(policy, 0)) {
                recover(workspace, sender, receiver);
            }
        }, true);
    }

    /** The still-pending repository cannot supply its own import authority. */
    private static void recover(Path workspace, ClusterPolicy.Local submitting, ClusterPolicy.Local receiving)
            throws Exception {
        var permit = submitting.sessions().get(2);
        int first;
        int second;
        try (var a = new ServerSocket(0); var b = new ServerSocket(0)) {
            first = a.getLocalPort();
            second = b.getLocalPort();
        }
        var password = UUID.randomUUID().toString();
        var file = workspace.resolve("group.jceks");
        var keys = KeyStore.getInstance("JCEKS");
        keys.load(null, password.toCharArray());
        keys.setKeyEntry("audit", KeyGenerator.getInstance("AES").generateKey(), password.toCharArray(), null);
        try (var out = Files.newOutputStream(file)) {
            keys.store(out, password.toCharArray());
        }
        var signer = KeyPairGenerator.getInstance("Ed25519");
        var sender = signer.generateKeyPair();
        var receiver = signer.generateKeyPair();
        var central = UUID.randomUUID();
        var satellite = UUID.randomUUID();
        var group = "Audit-" + UUID.randomUUID();
        try (var identity = KeycloakProviderFixture.start();
             var repository = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))) {
        repository.start();
        var db = new DriverManagerDataSource(repository.getJdbcUrl(), repository.getUsername(), repository.getPassword());
        var revisions = new JdbcPolicyRepositoryStore(db);
        revisions.initialize();
        Clock clock = Clock.systemUTC();
        var json = new CanonicalJsonCodec();
        var codec = new PolicyRepositoryCodec(json);
        var validator = new PolicyValidator();
        var initial = new AuthorisationDictionaryGenerator(json, codec, validator).loadDefaultPolicyRepository();
        var origin = component("source", 2);
        var journal = new SourceJournal(new FileOccurrenceJournal(workspace.resolve("protected/source"),
                new java.security.SecureRandom().generateSeed(32), json), origin, clock);
        var requests = new BootstrapOperationRequestFactory("central-bootstrap-live", clock);
        var authority = new BootstrapAuthority(identity.verifier, Set.of(identity.bootstrap.identityId()),
                bootstrapPolicyContent(), "bootstrap-role", requests.adjudicator(validator), revisions, codec,
                validator, journal, (signal, reason) -> { }, () -> true, clock);
        UUID id = UUID.randomUUID();
        // A controlled unavailable port leaves a real committed release and a protected completion.
        var firstLoad = new ThemisBootstrapRepositoryLoader(authority, revisions, codec, validator,
                journal, occurrence -> false, (signal, reason) -> { }, clock);
        var pending = assertThrows(BootstrapOutcomeUncertainException.class, () ->
                firstLoad.loadInitial(initial, id, identity.bootstrapEvidence, requests.initialRepositoryLoadRequest()));
        assertEquals(1L, pending.committedRevision().number());
        assertTrue(revisions.current().isEmpty());
        var event = journal.replay().stream().filter(entry -> id.equals(entry.occurrenceId())).findFirst().orElseThrow();
        assertEquals(origin, event.origin());
        var operation = new AuditOperation(id, "synthetic", "assigned", null, 1L,
                event.actorIdentity(), event.originalTime(), event.outcomeCode(), null);
        var topic = Topic.builder().addEntry("Component", "Central", "1").build();
        var assignment = new ThemisAuditCapture.Assignment(operation, origin, event.capturedAt(),
                ContainerMetadata.of(topic, topic, "application/json"),
                ContentMetadata.of(topic, topic, "application/json", ContentDetail.empty()), null,
                List.of(AuditParcel.auditCompartmentTopic()));
        var bytes = json.encode(Map.of("occurrenceId", id.toString(), "originalTime", event.originalTime().toString(),
                "actorIdentity", event.actorIdentity(), "context", event.context(), "outcomeCode", event.outcomeCode()));
        var expected = AuditParcel.captured(id, event.capturedAt(), origin, Map.of(), null,
                SecurityMetadata.of(assignment.compartments()), AuditParcelContent.of(assignment.container(),
                        assignment.metadata(), Content.inline(bytes), AuditParcelContent.checksum(bytes)));
        var ordinary = new AtomicBoolean(true);
        var importing = new AtomicBoolean(false);
        var custody = new ThemisAuditCapture.Deployment() {
            public net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference
                    authenticatedOrigin(String node) { return origin; }
            public boolean mayReadForImport(UUID selection) {
                if (!id.equals(selection) || !importing.get()) return false;
                permit.require(AuditInvocationAuthority.Purpose.JOURNAL_IMPORT);
                return true;
            }
            public ThemisAuditCapture.Assignment authorise(Occurrence occurrence, boolean fromJournal) {
                if (!(fromJournal ? importing : ordinary).get() || !event.equals(occurrence)) {
                    throw new SecurityException();
                }
                return assignment;
            }
        };
        try (var provider = new ProtectedAuditChannel(config(first, second, file, password), central,
                     receiver.getPrivate(), new TrustAnchors(Map.of(satellite.toString(), sender.getPublic())), true);
             var client = new ProtectedAuditChannel(config(second, first, file, password), satellite,
                     sender.getPrivate(), new TrustAnchors(Map.of(central.toString(), receiver.getPublic())), false)) {
            start();
            var writer = store(dataSource);
            var proof = new AuditEnforcement.Evidence(UUID.randomUUID(), UUID.randomUUID(),
                    AuditEnforcement.Path.JOURNAL_IMPORT);
            var authorityAtWriter = new GovernedCentralAuthority.Host() {
                /** The independent local Satellite must still allow the importer at precommit. */
                public GovernedCentralAuthority.Assessment assess(UUID member, AuditParcel parcel, boolean journalPath) {
                    if (!satellite.equals(member) || !journalPath || !importing.get() || !expected.sameAssertion(parcel)) {
                        throw new SecurityException();
                    }
                    var facts = new AuditEnforcement.Facts(proof.establishmentReference(),
                            clock.instant().plusSeconds(5), AuditEnforcement.Capability.AVAILABLE,
                            AuditEnforcement.Verdict.PERMIT, AuditEnforcement.Obligation.ARCHITECTURAL,
                            true, true, true, false, true, true, true);
                    return new GovernedCentralAuthority.Assessment(receiving.sessions().get(2), DETECTOR,
                            operation, proof.dispatchReference(), facts);
                }
                public CentralCapacity.Work workload(UUID member, AuditCentral.Admission admission, AuditParcel source) {
                    return CentralCapacity.Work.RECOVERY;
                }
                public boolean mayRespond(UUID peer, AuditCentral.Admission admission, AuditParcel stored) {
                    return satellite.equals(peer) && expected.sameAssertion(stored);
                }
            };
            JGroupsAuditExchange.serve(provider, group, new AuditCentral(writer,
                    new GovernedCentralAuthority(authorityAtWriter)));
            var host = new AuditProducerHost.Authority() {
                public Address destination() { return provider.address(); }
                public AuditAgent.Configuration configuration(SoftwareComponentInstanceReference me) {
                    assertEquals(origin, me);
                    return new AuditAgent.Configuration(AuditPriority.HIGH, AuditLevelAssignment.NORMAL);
                }
                public AuditAgent.Decision decide(SoftwareComponentInstanceReference me, InformationUnit unit,
                        InformationRepresentation source, Topic topic, AuditPriority priority) {
                    throw new AssertionError("Unexpected application capture");
                }
                public AuditOperation operation(AuditParcel source, InformationUnit unit) { return operation; }
                public boolean permitted(AuditSatellite.Submission input) {
                    return expected.sameAssertion(input.parcel()) && operation.equals(input.operation())
                            && (input.journalImport() ? importing : ordinary).get();
                }
                public AuditProducerHost.Dispatch verify(AuditSatellite.Submission input) {
                    if (!permitted(input)) throw new SecurityException();
                    return new AuditProducerHost.Dispatch(operation, new AuditEnforcement.Facts(
                            proof.dispatchReference(), clock.instant().plusSeconds(5), AuditEnforcement.Capability.AVAILABLE,
                            AuditEnforcement.Verdict.PERMIT, AuditEnforcement.Obligation.ARCHITECTURAL,
                            true, true, true, false, true, importing.get(), importing.get()));
                }
                public boolean accepts(UUID peer, AuditSatellite.Submission input, byte[] binding) {
                    return central.equals(peer) && MessageDigest.isEqual(binding, operation.binding());
                }
                public void confirmed(JGroupsAuditExchange.VerifiedReceipt receipt) {
                    assertTrue(receipt.matches(expected));
                    assertTrue(receipt.matchesOperation(operation.binding(), true));
                }
                public void escalate(UUID occurrence, long age) { fail("Unexpected escalation"); }
                public void fault() { fail("Custody unavailable"); }
            };
            try (var producer = new AuditProducerHost(origin, client, group, host, clock,
                    Files.createTempDirectory(workspace, "pending-"), KeyGenerator.getInstance("AES").generateKey(), permit)) {
                var bindings = ThemisAuditCapture.hosted(custody, producer, () -> true, (signal, reason) -> { });
                var adapter = bindings.capture().apply(journal);
                var recovery = new ThemisBootstrapRepositoryLoader(authority, revisions, codec, validator,
                        journal, adapter, bindings.signals(), clock);
                assertThrows(BootstrapOutcomeUncertainException.class, () -> recovery.loadInitial(initial, id,
                        identity.bootstrapEvidence, requests.initialRepositoryLoadRequest()));
                assertTrue(revisions.current().isEmpty());
                assertTrue(writer.retrieve(id).isEmpty());
                ordinary.set(false);
                importing.set(true);
                var released = recovery.loadInitial(initial, id, identity.bootstrapEvidence,
                        requests.initialRepositoryLoadRequest());
                assertEquals(pending.committedRevision(), released);
                assertEquals(released, new JdbcPolicyRepositoryStore(db).current().orElseThrow().revision());
                var original = writer.retrieve(id).orElseThrow();
                assertTrue(expected.sameAssertion(original));
                assertTrue(adapter.importConfirmed(event));
                assertEquals(original, writer.retrieve(id).orElseThrow());
                assertEquals(0, producer.custody().outstanding());
                assertEquals(1, rowCount("kleio.audit_context", id));
                assertStoredValueIsExactAndUnique(id, bytes);
                assertEquals(List.of(event), journal.replay().stream()
                        .filter(entry -> id.equals(entry.occurrenceId())).toList());
                System.out.println("PASS committed revision withheld, withheld local selection denied replay, live import released original revision once, one exact event");
            }
        } finally {
            stop();
        }
        }
    }

    public static PolicyRepositoryContent bootstrapPolicyContent() {
        List<TopicMask> functions = List.of(TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_LOAD", false),
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_ROLE_GRANT", false));
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), functions,
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()), functions,
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("bootstrap.item", "Initial repository load",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy
                .ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                java.util.Map.of("bootstrap.policy", new NamedPolicy("bootstrap.policy", "Restricted bootstrap")),
                java.util.Map.of(item.id(), item),
                java.util.Map.of("bootstrap.profile", new AuthorisationProfile("bootstrap.profile", "Bootstrap",
                        List.of(item.id()), List.of())),
                java.util.Map.of("bootstrap-role", new Role("bootstrap-role", "Bootstrap Role",
                        List.of(), List.of("bootstrap.profile"))));
    }

}
