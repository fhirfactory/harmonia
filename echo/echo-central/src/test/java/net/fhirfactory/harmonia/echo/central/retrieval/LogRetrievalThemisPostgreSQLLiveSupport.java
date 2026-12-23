/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;

/** Test-only joined Themis, Keycloak, and Logging data services used by the live Retrieval proof. */
final class LogRetrievalThemisPostgreSQLLiveSupport {
    static final String ROLE_ID = "role.echo-operator";
    static final String UNSCOPED_ROLE_ID = "role.echo-unscoped";
    static final String DB_PASSWORD = "echo-retrieval-live-password";

    private LogRetrievalThemisPostgreSQLLiveSupport() {
    }

    static AuthorisationMaterial authorisationMaterial(DataSource dataSource, KeycloakProviderFixture keycloak,
                                                         Clock clock, Set<UUID> nodeIds) throws Exception {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyValidator validator = new PolicyValidator();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
        PassportCodec passportCodec = new PassportCodec(json);
        CentralHeartbeatCodec heartbeatCodec = new CentralHeartbeatCodec(json);
        Ed25519SignatureService signatures = new Ed25519SignatureService();
        var keys = java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        TrustAnchors trustAnchors = new TrustAnchors(Map.of("central-test-key", keys.getPublic()));
        PolicyRepositoryContent content = content(nodeIds, clock.instant());
        JdbcPolicyRepositoryStore repositoryStore = new JdbcPolicyRepositoryStore(dataSource);
        JdbcPassportLedger passportLedger = new JdbcPassportLedger(dataSource);
        JdbcIdentityRoleEligibility roleEligibility = new JdbcIdentityRoleEligibility(dataSource);
        repositoryStore.initialize();
        passportLedger.initialize();
        roleEligibility.initialize();
        UUID repositoryOperationId = UUID.randomUUID();
        var storedRevision = repositoryStore.commit(repositoryCodec.encode(content), repositoryCodec.sha256(content),
                repositoryOperationId, "echo-live-bootstrap", 0);
        repositoryStore.confirmEligibility(repositoryOperationId, storedRevision, UUID.randomUUID());
        assignRole(dataSource, keycloak.user.identityId(), ROLE_ID);
        assignRole(dataSource, keycloak.administrator.identityId(), ROLE_ID);
        assignRole(dataSource, keycloak.bootstrap.identityId(), UNSCOPED_ROLE_ID);

        SnapshotSigner snapshotSigner = new SnapshotSigner(keys.getPrivate(), "central-test-key",
                repositoryCodec, validator, signatures);
        SignedSnapshot snapshot = snapshotSigner.sign(content, 1);
        CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(
                () -> trustAnchors, repositoryCodec, validator, signatures);
        CentralHeartbeatSigner heartbeatSigner = new CentralHeartbeatSigner(keys.getPrivate(),
                "central-test-key", heartbeatCodec, signatures);
        CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(
                () -> trustAnchors, heartbeatCodec, signatures, clock, Duration.ofMinutes(1), Duration.ofSeconds(5));
        SatelliteAuthorityState state = new SatelliteAuthorityState(Set.of("central-test"), Duration.ofMinutes(1), clock);
        state.markRegistered();
        var currency = passportLedger.currentCurrencySnapshot();
        CentralAuthorityHeartbeat initialHeartbeat = new CentralAuthorityHeartbeat("central-test", snapshot.revision(),
                currency.authorityEpoch(), currency.revocationSequence(), currency.revokedPassportIds(), clock.instant());
        if (!state.applyHeartbeat(heartbeatSigner.sign(initialHeartbeat), heartbeatVerifier)
                || !state.activateSnapshot(snapshot, snapshotVerifier)) {
            throw new IllegalStateException("signed Themis authority did not activate");
        }
        PassportSigner passportSigner = new PassportSigner(keys.getPrivate(), "central-test-key",
                passportCodec, signatures);
        PassportVerifier centralPassportVerifier = new PassportVerifier(() -> trustAnchors,
                passportCodec, signatures, passportLedger, clock);
        PassportService passportService = new PassportService(keycloak.verifier, roleEligibility, repositoryStore,
                repositoryCodec, validator, passportLedger, passportSigner, centralPassportVerifier,
                occurrence -> true, (signal, reason) -> { }, clock, Duration.ofHours(2));
        InfrastructureOperationCatalogue operations = new InfrastructureOperationCatalogue(
                new AuthorisationDictionaryGenerator(json, repositoryCodec, validator));
        var contextRegistry = new InMemoryAuthorisationContextRegistry();
        operations.registerContexts(contextRegistry);
        var contextFacts = new RegisteredRequestContextFactsProvider(contextRegistry,
                (contextId, request) -> new net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts(
                        net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus.VERIFIED,
                        request.targetIUConcept(), request.requestedFunction(), clock.instant(),
                        "Harmonia.Echo", false));
        RequestValidator requestValidator = new RequestValidator(reference ->
                new net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts(
                        net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus.VERIFIED, reference, List.of()),
                contextFacts);
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                requestValidator, new CompleteItemAdjudicator(), clock);
        PassportVerifier passportVerifier = new PassportVerifier(() -> trustAnchors,
                passportCodec, signatures, state, clock);
        SatelliteLocalAuthoriser localAuthoriser = new SatelliteLocalAuthoriser(
                state, passportVerifier, adjudicator, clock);
        return new AuthorisationMaterial(passportService, localAuthoriser, operations, state, passportLedger,
                heartbeatSigner, heartbeatVerifier, snapshot, snapshotVerifier);
    }

    private static void assignRole(DataSource dataSource, String identityId, String roleId) throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(
                "INSERT INTO themis_identity_role_assignment "
                        + "(assignment_id, identity_id, role_id, granted_by) VALUES (?, ?, ?, ?)")) {
            statement.setObject(1, UUID.randomUUID());
            statement.setString(2, identityId);
            statement.setString(3, roleId);
            statement.setString(4, "echo-live-bootstrap");
            statement.executeUpdate();
        }
    }

    private static PolicyRepositoryContent content(Set<UUID> nodeIds, Instant now) {
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), List.of(TopicMask.all()),
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                List.of(TopicMask.all()), TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("echo-retrieval", "Echo retrieval",
                List.of(concern), List.of(privilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        AuthorisationProfile profile = new AuthorisationProfile("echo-operator-profile", "Echo operator profile",
                List.of(item.id()), List.of());
        return new PolicyRepositoryContent("software-0.0.1", Map.of("echo-policy",
                new NamedPolicy("echo-policy", "Echo retrieval policy")), Map.of(item.id(), item),
                Map.of(profile.id(), profile), Map.of(
                        ROLE_ID, new Role(ROLE_ID, "Echo operator", List.of(), List.of(profile.id())),
                        UNSCOPED_ROLE_ID, new Role(UNSCOPED_ROLE_ID, "Echo unscoped operator", List.of(),
                                List.of(profile.id()))),
                Map.of(ROLE_ID, new RoleRetrievalScope(nodeIds, now.minus(Duration.ofHours(1)), now.plusSeconds(1))));
    }

    static DataSource guardedReader(DataSource delegate, AtomicBoolean unavailable, AtomicInteger connections) {
        return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
                new Class<?>[] {DataSource.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("getConnection")) {
                        connections.incrementAndGet();
                        if (unavailable.get()) {
                            throw new java.sql.SQLException("controlled reader outage");
                        }
                    }
                    try {
                        return method.invoke(delegate, arguments);
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    record AuthorisationMaterial(PassportService passportService, SatelliteLocalAuthoriser localAuthoriser,
                                 InfrastructureOperationCatalogue operations, SatelliteAuthorityState authorityState,
                                 JdbcPassportLedger passportLedger, CentralHeartbeatSigner heartbeatSigner,
                                 CentralHeartbeatVerifier heartbeatVerifier, SignedSnapshot snapshot,
                                 CryptographicSnapshotVerifier snapshotVerifier) {
        boolean refreshHeartbeat(Instant receivedAt) {
            var currency = passportLedger.currentCurrencySnapshot();
            boolean accepted = authorityState.applyHeartbeat(heartbeatSigner.sign(new CentralAuthorityHeartbeat(
                    "central-test", snapshot.revision(), currency.authorityEpoch(), currency.revocationSequence(),
                    currency.revokedPassportIds(), receivedAt)), heartbeatVerifier);
            return accepted && authorityState.activateSnapshot(snapshot, snapshotVerifier);
        }
    }

    static record SeededLogEvent(UUID eventId, UUID originatingNodeId, Instant occurredAt, String classification) {
        SeededLogEvent {
            Objects.requireNonNull(eventId, "eventId");
            Objects.requireNonNull(originatingNodeId, "originatingNodeId");
            Objects.requireNonNull(occurredAt, "occurredAt");
            Objects.requireNonNull(classification, "classification");
        }
    }

    static final class MutableClock extends Clock {
        private final AtomicReference<Instant> current;

        MutableClock(Instant initial) {
            current = new AtomicReference<>(Objects.requireNonNull(initial, "initial"));
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            if (!ZoneOffset.UTC.equals(zone)) {
                throw new IllegalArgumentException("live fixture clock only supports UTC");
            }
            return this;
        }

        @Override
        public Instant instant() {
            return current.get();
        }

        void advance(Duration duration) {
            current.updateAndGet(now -> now.plus(duration));
        }
    }
}