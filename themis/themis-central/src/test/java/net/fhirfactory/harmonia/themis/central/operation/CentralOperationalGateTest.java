/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation;

import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.EssentialOperation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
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
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralRepositoryHealth;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.EligibilityConfirmationResult;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves differentiated local withholding, member-pair loss and restoration through the operational gate. */
class CentralOperationalGateTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Topic REPOSITORY = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Repository");
    private static final InformationUnitReference IU = new InformationUnitReference(REPOSITORY,
            UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e"), 1);
    private final PolicyValidator validator = new PolicyValidator();
    private final PolicyRepositoryCodec codec = new PolicyRepositoryCodec(new CanonicalJsonCodec());

    /** Restart cannot forget a pending probe even when the new repository observation is healthy. */
    @Test void startupRequiresOriginalIntegrityReceipt() {
        var permitted = new AtomicBoolean(true);
        var pending = UUID.randomUUID();
        var acknowledged = new AtomicBoolean();
        var sink = new net.fhirfactory.harmonia.themis.central.control.ControlSignalSink() {
            /** Reopen the occurrence retained before process loss. */
            @Override public java.util.Optional<UUID> pendingIntegrityProbe() { return java.util.Optional.of(pending); }
            /** Reject anonymous delivery. */
            @Override public void request(ControlSignal signal, String reason) { throw new AssertionError(); }
            /** Withhold the first receipt and require the same identity on recovery. */
            @Override public void request(UUID id, ControlSignal signal, String reason) {
                assertEquals(pending, id);
                assertEquals(ControlSignal.HOLD_GLOBAL, signal);
                assertEquals("THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE", reason);
                if (!acknowledged.get()) throw new IllegalStateException();
            }
        };
        var gate = new CentralOperationalGate(operationalAuthority(permitted), permitted::get, true,
                () -> CentralRepositoryHealth.AVAILABLE, sink);
        assertFalse(gate.completeStartup());
        assertFalse(gate.permitsNormalOperation());
        acknowledged.set(true);
        assertTrue(gate.completeStartup());
    }

    /** Dropped and uncertain delivery must retain the cause through apparent storage recovery. */
    @Test void retriesIntegrityHandoffWithoutInventingANewCause() {
        var permitted = new AtomicBoolean(true);
        var health = new AtomicReference<>(CentralRepositoryHealth.AVAILABLE);
        var ids = new java.util.ArrayList<UUID>();
        var sink = new net.fhirfactory.harmonia.themis.central.control.ControlSignalSink() {
            /** An uncorrelated retry cannot establish the expected idempotency contract. */
            public void request(ControlSignal signal, String reason) { throw new AssertionError(); }
            /** Drop the first two acknowledgements. */
            public void request(UUID id, ControlSignal signal, String reason) {
                assertEquals(ControlSignal.HOLD_GLOBAL, signal);
                ids.add(id);
                if (ids.size() < 3) throw new IllegalStateException();
            }
        };
        var gate = new CentralOperationalGate(operationalAuthority(permitted), permitted::get, true, health::get, sink);
        assertTrue(gate.completeStartup());
        health.set(CentralRepositoryHealth.INTEGRITY_FAILURE);
        assertFalse(gate.permitsNormalOperation());
        health.set(CentralRepositoryHealth.AVAILABLE);
        assertFalse(gate.permitsNormalOperation());
        permitted.set(false);
        assertFalse(gate.permitsNormalOperation());
        assertEquals(3, ids.size());
        assertEquals(1, ids.stream().distinct().count());
        health.set(CentralRepositoryHealth.INTEGRITY_FAILURE);
        gate.statusReport();
        assertEquals(2, ids.stream().distinct().count());
    }

    @Test
    @DisplayName("Central withholds on local uncertainty, signals only confirmed integrity or HA-pair loss, and rechecks restoration")
    void distinguishesRepositoryLossAndRestoresOnlyAfterAllGates() {
        AtomicReference<CentralRepositoryHealth> health = new AtomicReference<>(CentralRepositoryHealth.AVAILABLE);
        AtomicBoolean permitted = new AtomicBoolean(true);
        List<ControlSignal> signals = new java.util.concurrent.CopyOnWriteArrayList<>();
        BootstrapAuthority authority = operationalAuthority(permitted);
        CentralOperationalGate gate = new CentralOperationalGate(authority, permitted::get, true, health::get,
                (signal, reason) -> signals.add(signal));

        assertTrue(gate.completeStartup());
        health.set(CentralRepositoryHealth.UNAVAILABLE);
        assertFalse(gate.permitsNormalOperation());
        assertFalse(Boolean.TRUE.equals(gate.statusReport().readinessFacts().get("haPairLossEstablished")));
        assertTrue(signals.isEmpty(), "a single local endpoint failure is not global repository loss");
        health.set(CentralRepositoryHealth.NO_ELIGIBLE_REVISION);
        assertFalse(gate.permitsNormalOperation());
        assertTrue(signals.isEmpty(), "missing eligible authority withholds locally without claiming repository corruption");

        health.set(CentralRepositoryHealth.INTEGRITY_FAILURE);
        gate.statusReport();
        assertEquals(List.of(ControlSignal.HOLD_GLOBAL), signals);
        health.set(CentralRepositoryHealth.HA_PAIR_LOST);
        assertTrue(Boolean.TRUE.equals(gate.statusReport().readinessFacts().get("haPairLossEstablished")));
        assertEquals(List.of(ControlSignal.HOLD_GLOBAL, ControlSignal.SYSTEM_HALT), signals);

        health.set(CentralRepositoryHealth.AVAILABLE);
        permitted.set(false);
        assertFalse(gate.permitsNormalOperation(), "restored storage alone cannot override withheld permissions");
        permitted.set(true);
        assertTrue(gate.permitsNormalOperation(), "authority resumes only after fresh repository and permission checks");
    }

    @Test
    @DisplayName("DR-8.2 essential permission does not grant normal processing")
    void essentialPermissionKeepsControlAvailableWithoutNormalPermission() {
        AtomicBoolean normalPermission = new AtomicBoolean(false);
        AtomicBoolean essentialPermission = new AtomicBoolean(true);
        ProcessingPermissionSource permissions = ProcessingPermissionSource.of(normalPermission::get,
                essentialPermission::get);
        CentralOperationalGate gate = new CentralOperationalGate(operationalAuthority(permissions), permissions,
                true, () -> CentralRepositoryHealth.AVAILABLE, (signal, reason) -> { });

        assertTrue(gate.completeStartup(), "startup may complete under essential permission");
        assertTrue(gate.permitsEssentialOperation());
        for (var operation : EssentialOperation.values()) {
            assertFalse(gate.permitsEssentialOperation(operation), "broad permission is insufficient");
        }
        var scoped = ProcessingPermissionSource.scoped(normalPermission::get, essentialPermission::get,
                operation -> operation == EssentialOperation.POLICY_SNAPSHOT);
        var selected = new CentralOperationalGate(operationalAuthority(scoped), scoped, true,
                () -> CentralRepositoryHealth.AVAILABLE, (signal, reason) -> { });
        assertTrue(selected.completeStartup());
        assertTrue(selected.permitsEssentialOperation(EssentialOperation.POLICY_SNAPSHOT));
        assertFalse(selected.permitsEssentialOperation(EssentialOperation.PASSPORT_RENEWAL));
        selected.stop();
        assertFalse(selected.permitsEssentialOperation(EssentialOperation.POLICY_SNAPSHOT));
        assertFalse(gate.permitsNormalOperation(), "essential permission must not imply normal permission");

        essentialPermission.set(false);
        assertFalse(gate.permitsEssentialOperation(), "essential permission is independently revocable");
    }

    @Test
    @DisplayName("Repository member probes require two independent unreachable observations for pair-loss classification")
    void independentlyClassifiesMemberObservationsAndCommittedCorruption() {
        RepositoryAuthorityProbe oneMemberUnavailable = probe(dataSourceFailure("08006"),
                List.of(new PostgresMemberProbe(dataSourceFailure("08001",
                                new ConnectException("connection refused"))),
                        new PostgresMemberProbe(dataSourceSuccess(true))));
        assertEquals(CentralRepositoryHealth.UNAVAILABLE, oneMemberUnavailable.health());
        assertEquals(List.of(PostgresMemberProbe.Result.UNREACHABLE, PostgresMemberProbe.Result.REACHABLE),
                oneMemberUnavailable.lastMemberResults());
        List<ControlSignal> oneMemberSignals = new java.util.concurrent.CopyOnWriteArrayList<>();
        assertFalse(gate(oneMemberUnavailable, oneMemberSignals).completeStartup());
        assertTrue(oneMemberSignals.isEmpty(), "a reachable peer prevents pair-loss escalation");

        RepositoryAuthorityProbe bothMembersUnavailable = probe(dataSourceFailure("08006"),
                List.of(new PostgresMemberProbe(dataSourceFailure("08001",
                                new ConnectException("connection refused"))),
                        new PostgresMemberProbe(dataSourceFailure("08006",
                                new ConnectException("connection refused")))));
        assertEquals(CentralRepositoryHealth.HA_PAIR_LOST, bothMembersUnavailable.health());
        assertEquals(List.of(PostgresMemberProbe.Result.UNREACHABLE, PostgresMemberProbe.Result.UNREACHABLE),
                bothMembersUnavailable.lastMemberResults());
        List<ControlSignal> pairLossSignals = new java.util.concurrent.CopyOnWriteArrayList<>();
        assertFalse(gate(bothMembersUnavailable, pairLossSignals).completeStartup());
        assertEquals(List.of(ControlSignal.SYSTEM_HALT), pairLossSignals);

        RepositoryAuthorityProbe uncertainMember = probe(dataSourceFailure("08006"),
                List.of(new PostgresMemberProbe(dataSourceFailure("28P01")),
                        new PostgresMemberProbe(dataSourceFailure("08006",
                                new ConnectException("connection refused")))));
        assertEquals(CentralRepositoryHealth.UNAVAILABLE, uncertainMember.health());
        assertEquals(List.of(PostgresMemberProbe.Result.AUTHENTICATION_FAILED,
                        PostgresMemberProbe.Result.UNREACHABLE),
                uncertainMember.lastMemberResults());

        RepositoryAuthorityProbe rejectedMembers = probe(dataSourceFailure("08006"),
                List.of(new PostgresMemberProbe(dataSourceFailure("08004")),
                        new PostgresMemberProbe(dataSourceFailure("57P03"))));
        assertEquals(CentralRepositoryHealth.UNAVAILABLE, rejectedMembers.health());
        assertEquals(List.of(PostgresMemberProbe.Result.CONNECTION_REJECTED,
                        PostgresMemberProbe.Result.CONNECTION_REJECTED), rejectedMembers.lastMemberResults());

        RepositoryAuthorityProbe tlsAndRejected = probe(dataSourceFailure("08006"),
                List.of(new PostgresMemberProbe(dataSourceFailure("08006",
                                new javax.net.ssl.SSLHandshakeException("certificate verification failed"))),
                        new PostgresMemberProbe(dataSourceFailure("08004"))));
        assertEquals(CentralRepositoryHealth.UNAVAILABLE, tlsAndRejected.health());
        assertEquals(List.of(PostgresMemberProbe.Result.TLS_FAILED,
                        PostgresMemberProbe.Result.CONNECTION_REJECTED), tlsAndRejected.lastMemberResults());

        RepositoryAuthorityProbe twoIndeterminateMembers = probe(dataSourceFailure("08006"),
                List.of(new PostgresMemberProbe(dataSourceFailure("08006")),
                        new PostgresMemberProbe(dataSourceFailure("08001",
                                new java.net.UnknownHostException("member host could not be resolved")))));
        assertEquals(CentralRepositoryHealth.UNAVAILABLE, twoIndeterminateMembers.health());
        assertEquals(List.of(PostgresMemberProbe.Result.INDETERMINATE,
                        PostgresMemberProbe.Result.INDETERMINATE), twoIndeterminateMembers.lastMemberResults());

        for (RepositoryAuthorityProbe untrustedObservation : List.of(uncertainMember, rejectedMembers,
                tlsAndRejected, twoIndeterminateMembers)) {
            List<ControlSignal> withheldSignals = new java.util.concurrent.CopyOnWriteArrayList<>();
            assertFalse(gate(untrustedObservation, withheldSignals).completeStartup());
            assertTrue(withheldSignals.isEmpty(), "rejected or uncertain connectivity must not request SYSTEM_HALT");
        }

        RepositoryAuthorityProbe timedOutMember = probe(dataSourceFailure("08006"),
                List.of(new PostgresMemberProbe(dataSourceFailure("08001", new SocketTimeoutException("probe timed out"))),
                        new PostgresMemberProbe(dataSourceFailure("08006",
                                new ConnectException("connection refused")))));
        assertEquals(CentralRepositoryHealth.UNAVAILABLE, timedOutMember.health());
        assertEquals(List.of(PostgresMemberProbe.Result.INDETERMINATE, PostgresMemberProbe.Result.UNREACHABLE),
                timedOutMember.lastMemberResults());

        RepositoryAuthorityProbe corruptRevision = probe(dataSourceRevisionRow(),
                List.of(new PostgresMemberProbe(dataSourceFailure("08006")),
                        new PostgresMemberProbe(dataSourceFailure("08006"))));
        assertEquals(CentralRepositoryHealth.INTEGRITY_FAILURE, corruptRevision.health());
        assertTrue(corruptRevision.lastMemberResults().isEmpty(),
                "content corruption must not be reinterpreted as endpoint loss");
        List<ControlSignal> corruptionSignals = new java.util.concurrent.CopyOnWriteArrayList<>();
        assertFalse(gate(corruptRevision, corruptionSignals).completeStartup());
        assertEquals(List.of(ControlSignal.HOLD_GLOBAL), corruptionSignals);
    }

    private RepositoryAuthorityProbe probe(DataSource storeDataSource, List<PostgresMemberProbe> members) {
        return new RepositoryAuthorityProbe(new JdbcPolicyRepositoryStore(storeDataSource), codec, validator, members);
    }

    private CentralOperationalGate gate(RepositoryAuthorityProbe probe, List<ControlSignal> signals) {
        AtomicBoolean permission = new AtomicBoolean(true);
        return new CentralOperationalGate(operationalAuthority(permission), permission::get, true, probe::health,
                (signal, reason) -> signals.add(signal));
    }

    private BootstrapAuthority operationalAuthority(AtomicBoolean permission) {
        return operationalAuthority(ProcessingPermissionSource.of(permission::get));
    }

    private BootstrapAuthority operationalAuthority(ProcessingPermissionSource permission) {
        PolicyRepositoryContent policy = bootstrapPolicy();
        StoredPolicyRevision stored = new StoredPolicyRevision(
                new RepositoryRevision(1, codec.sha256(policy)), UUID.randomUUID(), "bootstrap-test", NOW,
                codec.encode(policy));
        PolicyRepositoryStore store = new PolicyRepositoryStore() {
            /** Use the state supplied by this fixture without opening an external repository. */
            @Override
            public void initialize() {
            }

            /** Return the revision visible to ordinary consumers under this fixture’s eligibility state. */
            @Override
            public java.util.Optional<StoredPolicyRevision> current() {
                return java.util.Optional.of(stored);
            }

            /** Inspect committed state independently of the revision visible to consumers. */
            @Override
            public java.util.Optional<StoredPolicyRevision> latestCommitted() {
                return java.util.Optional.of(stored);
            }

            /** Keep confirmation distinct from the preceding policy commit in the test store. */
            @Override
            public EligibilityConfirmationResult confirmEligibility(UUID operationId, RepositoryRevision revision,
                                                                    UUID acknowledgedOccurrenceId) {
                return EligibilityConfirmationResult.ALREADY_CONFIRMED;
            }

            /** Exercise the fixture’s write boundary independently of subsequent eligibility confirmation. */
            @Override
            public RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                                             String actorIdentity, long expectedCurrentRevision) {
                throw new UnsupportedOperationException("gate fixture is read-only");
            }
        };
        TrustedInformationUnitFacts iuFacts = reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, IU, List.of());
        TrustedRequestContextFactsProvider requestFacts = (contextId, item) ->
                new RequestContextFacts(FactsStatus.VERIFIED, item.targetIUConcept(), item.requestedFunction(),
                        item.associatedInstant(), item.associatedLocation());
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                new RequestValidator(iuFacts, requestFacts), new CompleteItemAdjudicator(),
                Clock.fixed(NOW, ZoneOffset.UTC));
        BootstrapAuthority authority = new BootstrapAuthority(evidence ->
                new VerifiedIdentity("issuer", evidence, NOW), Set.of("oidc:" + "a".repeat(64)), policy,
                "bootstrap-role", adjudicator, store, codec, validator, new OccurrenceJournal() {
                    /** Exercise the local journal write boundary before the operation may claim recovery evidence. */
                    @Override
                    public void append(net.fhirfactory.harmonia.themis.central.journal.Occurrence occurrence) {
                    }

                    /** Expose only the entries recoverable from this fixture after the simulated interruption. */
                    @Override
                    public List<net.fhirfactory.harmonia.themis.central.journal.Occurrence> replay() {
                        return List.of();
                    }
                }, (signal, reason) -> { }, permission, Clock.fixed(NOW, ZoneOffset.UTC));
        authority.completeBootstrap();
        return authority;
    }

    private static PolicyRepositoryContent bootstrapPolicy() {
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()),
                List.of(TopicMask.fromCanonicalExpression("Function=BOOTSTRAP", false)),
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                List.of(TopicMask.fromCanonicalExpression("Function=BOOTSTRAP", false)),
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("bootstrap.item", "Restricted bootstrap",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0", Map.of("bootstrap-policy",
                new NamedPolicy("bootstrap-policy", "Bootstrap")), Map.of(item.id(), item),
                Map.of("ordinary-profile", new AuthorisationProfile("ordinary-profile", "Ordinary", List.of(), List.of())),
                Map.of("bootstrap-role", new Role("bootstrap-role", "Bootstrap Role", List.of(item.id()), List.of())));
    }

    private static DataSource dataSourceFailure(String sqlState) {
        return dataSourceFailure(sqlState, null);
    }

    private static DataSource dataSourceFailure(String sqlState, Throwable cause) {
        return dataSource((proxy, method, arguments) -> {
            if (method.getName().equals("getConnection")) {
                throw new SQLException("controlled connection observation", sqlState, cause);
            }
            return defaultValue(method.getReturnType());
        });
    }

    private static DataSource dataSourceSuccess(boolean revisionRow) {
        return dataSource((proxy, method, arguments) -> method.getName().equals("getConnection")
                ? connection(revisionRow) : defaultValue(method.getReturnType()));
    }

    private static DataSource dataSourceRevisionRow() {
        return dataSourceSuccess(true);
    }

    private static DataSource dataSource(java.lang.reflect.InvocationHandler handler) {
        return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
                new Class<?>[]{DataSource.class}, handler);
    }

    private static Connection connection(boolean revisionRow) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "createStatement" -> statement(revisionRow);
                    case "prepareStatement" -> preparedStatement(revisionRow);
                    default -> defaultValue(method.getReturnType());
                });
    }

    private static Statement statement(boolean revisionRow) {
        return (Statement) Proxy.newProxyInstance(Statement.class.getClassLoader(), new Class<?>[]{Statement.class},
                (proxy, method, arguments) -> method.getName().equals("executeQuery")
                        ? resultSet(revisionRow) : defaultValue(method.getReturnType()));
    }

    private static PreparedStatement preparedStatement(boolean revisionRow) {
        return (PreparedStatement) Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class}, (proxy, method, arguments) -> method.getName().equals("executeQuery")
                        ? resultSet(revisionRow) : defaultValue(method.getReturnType()));
    }

    private static ResultSet resultSet(boolean revisionRow) {
        AtomicBoolean first = new AtomicBoolean(true);
        return (ResultSet) Proxy.newProxyInstance(ResultSet.class.getClassLoader(), new Class<?>[]{ResultSet.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "next" -> revisionRow && first.getAndSet(false);
                    case "getInt" -> 1;
                    case "getLong" -> 1L;
                    case "getString" -> "0".repeat(64);
                    case "getBytes" -> new byte[]{(byte) 0xff};
                    case "getObject" -> UUID.fromString("c9d1e048-9246-4b90-b0ab-c6ed64164c20");
                    case "getTimestamp" -> Timestamp.from(NOW);
                    default -> defaultValue(method.getReturnType());
                });
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive() || type == void.class) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == float.class) {
            return 0F;
        }
        return 0D;
    }
}
