/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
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

import java.io.*;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Independent live policy distribution for the four Kleio processes. Synthetic provisioning only. */
public final class ClusterPolicy {
    private static final boolean REPORT = "report".equals(System.getenv("KLEIO_WITNESS_POLICY"));
    private static final Clock CLOCK = Clock.systemUTC();
    private static final String ROLE = "role.audit-producer";
    private static final List<String> MEMBERS = List.of("capture-a","capture-b","sender-a","sender-b");

    /** Add an isolated single-purpose Role to a fresh live repository and bind the two verified identities. */
    private static void provision(DataSourceFixture fixture, KeycloakProviderFixture identities, boolean journal) throws Exception {
        var current = loadFoundationPolicyRepository();
        var definition = GovernedKybernetesVocabulary.governedCatalogue().find(REPORT ? "kybernetesThemisIntegrityReport" : journal ? "kleioJournalImport" : "kleioSubmit").orElseThrow();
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


    /** The protected pipes supply only the provisioned local credential and verification inputs. */
    public record Distribution(List<Integer> ports, Path file, PublicKey anchor, String registration,
                               List<SignedPassport> credentials) {
        /** Never log credentials. */
        @Override public String toString() { return "Test distribution"; }

        /** Central has the two producer grants. Each sender has only its own. */
        public void send(DataOutputStream out, int index) throws Exception {
            for (int port : ports) out.writeInt(port);
            out.writeUTF(file.toString());
            out.writeUTF(Base64.getEncoder().encodeToString(anchor.getEncoded()));
            out.writeUTF(registration);
            for (int i = 0; i < 2; i++) {
                if (index >= 2 && index != i + 2) continue;
                var credential = credentials.get(i);
                out.writeUTF(credential.keyId());
                out.writeUTF(Base64.getEncoder().encodeToString(credential.canonicalClaims()));
                out.writeUTF(Base64.getEncoder().encodeToString(credential.signature()));
            }
        }
    }

    /** Each child runs a real local Satellite with independently current signed policy. */
    public record Local(HostLocalThemisSatellite satellite, Map<Integer,AuditPolicySession> sessions)
            implements AutoCloseable {
        /** Shut down currency distribution after leaving the capture group. */
        @Override public void close() throws Exception { satellite.close(); }
    }

    /** No Kleio invocation is allowed until both a positive and an inverse grant have been observed. */
    public static Local receive(DataInputStream in, int index) throws Exception {
        return receive(in, index, false);
    }

    /** Start a real import-only Satellite from the same private setup fields as a separate JVM. */
    public static Local importer(Distribution policy, int index) throws Exception {
        var bytes = new ByteArrayOutputStream();
        policy.send(new DataOutputStream(bytes), index);
        return receive(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())), index, true);
    }

    private static Local receive(DataInputStream in, int index, boolean journal) throws Exception {
        var ports = new ArrayList<Integer>();
        for (int i=0; i<5; i++) ports.add(in.readInt());
        var file = Path.of(in.readUTF());
        var anchor = KeyFactory.getInstance("Ed25519").generatePublic(
                new X509EncodedKeySpec(Base64.getDecoder().decode(in.readUTF())));
        var trust = new TrustAnchors(Map.of("central-live-key", anchor));
        var settings = new HostSatelliteSettings(MEMBERS.get(index), in.readUTF(), Set.of("central-a"),
                Duration.ofSeconds(3), Duration.ofSeconds(3), Duration.ofSeconds(1),
                Duration.ofMillis(500), Duration.ofSeconds(15));
        var contexts = new AuditInvocationAuthority(GovernedKybernetesVocabulary.governedCatalogue(), CLOCK, MEMBERS.get(index));
        var satellite = HostLocalThemisSatellite.overJGroups(settings, () -> trust, "themis-live-cluster",
                config(ports,file,index+1), CLOCK, contexts);
        try {
            contexts.register(satellite.contextRegistry());
            satellite.start();
            await(() -> satellite.authorityState() == AuthorityState.OPERATIONAL, Duration.ofSeconds(15), "local policy");
            var sessions = new HashMap<Integer,AuditPolicySession>();
            for (int i=0; i<2; i++) {
                if (index >= 2 && index != i+2) continue;
                var key = in.readUTF();
                var bytes = Base64.getDecoder().decode(in.readUTF());
                var claims = new PassportCodec(new CanonicalJsonCodec()).decode(bytes);
                var passport = new SignedPassport(claims,key,bytes,Base64.getDecoder().decode(in.readUTF()));
                var session = new AuditPolicySession(contexts,satellite.localAuthoriser(),()->passport,CLOCK);
                var submit = AuditInvocationAuthority.Purpose.SUBMISSION;
                var recover = AuditInvocationAuthority.Purpose.JOURNAL_IMPORT;
                if (REPORT) {
                    var pep = new net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer(
                            satellite.localAuthoriser(), satellite.operations(), CLOCK);
                    assertTrue(pep.permits(passport, KybernetesOperation.THEMIS_INTEGRITY_REPORT));
                    assertFalse(pep.permits(passport, KybernetesOperation.GLOBAL_HOLD));
                    assertFalse(pep.permits(passport, KybernetesOperation.GLOBAL_RECOVERY));
                    assertThrows(SecurityException.class, () -> session.require(submit));
                    continue;
                }
                session.require(journal ? recover : submit);
                assertThrows(SecurityException.class, () -> session.require(journal ? submit : recover));
                session.require(journal ? recover : submit);
                sessions.put(i+2,session);
            }
            if (!REPORT) System.err.println((journal ? "PASS live import and ordinary submission denial role="
                    : "PASS live local submission and inverse import decision role=") + index);
            return new Local(satellite,Map.copyOf(sessions));
        } catch (Exception | AssertionError failure) {
            satellite.close();
            throw failure;
        }
    }

    /** Only the five pre-provisioned sockets participate in the protected policy group. */
    private static JGroupsTransportConfiguration config(List<Integer> ports, Path file, int index) {
        return new JGroupsTransportConfiguration("127.0.0.1",ports.get(index),
                List.of("127.0.0.1["+ports.getFirst()+"]"),ports.stream().map(p -> "127.0.0.1/"+p).toList(),
                file.toString(),"JCEKS","themis-jgroups-test-password","themis-test");
    }

    /** Keep Central alive throughout the database fault and peer restart. */
    public interface Work { void run(Distribution policy) throws Exception; }

    /** The test uses independently authenticated producers and a common fixture registration subject. */
    public static void run(Path directory, Work work) throws Exception {
        run(directory, work, false);
    }

    /** Provision one purpose only. Test setup credentials supply no release eligibility evidence. */
    public static void run(Path directory, Work work, boolean journal) throws Exception {
        try (var keys = KeycloakProviderFixture.start();
             var database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                     .withDatabaseName("themis").withUsername("themis").withPassword(DB_PASSWORD)) {
            database.start();
            var fixture = createCentralFixture(database, directory, keys.verifier, keys.bootstrapEvidence,
                    keys.userEvidence, keys.administratorEvidence, keys.userEvidence);
            provision(fixture, keys, journal);
            var ports = new HashSet<>(keys.mappedHostPorts());
            var addresses = new ArrayList<Integer>();
            for (int i=0; i<5; i++) addresses.add(ThemisCentralSatelliteIntegritySupport.reservePort(ports));
            var file = createJGroupsKeyStore(directory.resolve("policy.jceks"));
            var gates = ThemisCentralSatelliteIntegritySupport.operationalGates(fixture);
            assertTrue(gates.first().completeStartup());
            var management = ThemisCentralManagementTestSupport.create(fixture, keys.verifier, gates.first(), gates.second());
            var signer = new CentralHeartbeatSigner(fixture.keys.getPrivate(), "central-live-key",
                    fixture.heartbeatCodec, fixture.signatures);
            var policy = new CentralOperationPolicy(GovernedKybernetesVocabulary.governedCatalogue(),
                    fixture.validator, CLOCK, "central-a", Set.copyOf(MEMBERS));
            var bindings = new HashMap<String,String>();
            MEMBERS.forEach(node -> bindings.put(node, keys.user.identityId()));
            var control = new PolicyBasedSatelliteControlAuthorizer(fixture.eligibility,policy,bindings);
            try (var provider = centralNode("central-a",fixture,config(addresses,file,0),keys.verifier,
                    control,fixture.snapshotSigner,signer,gates.first(),management.first())) {
                provider.start();
                var passports = new PassportService(keys.verifier, fixture.eligibility, fixture.store,
                        fixture.repositoryCodec, fixture.validator, fixture.ledger,
                        new PassportSigner(fixture.keys.getPrivate(), "central-live-key", fixture.passportCodec,
                                fixture.signatures), new PassportVerifier(() -> fixture.trustAnchors, fixture.passportCodec,
                        fixture.signatures, fixture.ledger, CLOCK), occurrence -> true, (signal, reason) -> { },
                        CLOCK, Duration.ofHours(2));
                var credentials = List.of(passports.issue(keys.userEvidence, ROLE, Duration.ofMinutes(5)),
                        passports.issue(keys.administratorEvidence, ROLE, Duration.ofMinutes(5)));
                work.run(new Distribution(addresses,file,fixture.keys.getPublic(),keys.userEvidence,credentials));
            }
        }
    }
}
