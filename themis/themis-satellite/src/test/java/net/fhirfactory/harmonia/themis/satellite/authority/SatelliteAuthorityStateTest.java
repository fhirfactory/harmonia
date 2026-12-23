/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite.authority;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.ScopedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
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
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
/** Tests signed heartbeat gating, exact snapshot activation, local decisions and bounded disconnection. */
class SatelliteAuthorityStateTest {
    static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Topic CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Patient");
    static final Topic FUNCTION = Topic.fromCanonicalName("Function=READ");
    private static final TopicMask FUNCTION_MASK = TopicMask.fromCanonicalExpression("Function=READ", false);

    /** A permitted future timestamp or duplicate cannot extend local disconnected use. */
    @Test void futureAndRepeatedSamplesCannotDonateAuthorityTime() throws Exception {
        var context = new TestContext();
        context.state.markRegistered();
        var signed = context.heartbeatSigner.sign(context.heartbeat(0, Set.of(), START.plusSeconds(2)));
        assertTrue(context.state.applyHeartbeat(signed, context.heartbeatVerifier));
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        assertEquals(AuthorityState.OPERATIONAL, context.state.state());
        context.clock.set(START.plusSeconds(20));
        assertTrue(context.state.applyHeartbeat(signed, context.heartbeatVerifier));
        context.clock.set(START.plusSeconds(30));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    @Test
    void localDecisionUsesSnapshotAndRevocationHeartbeatWithoutCentralRoundTrip() throws Exception {
        TestContext context = new TestContext(true);
        context.register();
        assertEquals(AuthorityState.BLOCKED, context.state.state());
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        assertEquals(AuthorityState.OPERATIONAL, context.state.state());

        SignedPassport passport = context.passport();
        SatelliteLocalAuthoriser authoriser = context.localAuthoriser();
        assertEquals(DecisionOutcome.PERMIT, authoriser.authorise(passport, context.request(FUNCTION)).outcome());
        var permittedScope = authoriser.authoriseWithRetrievalScope(passport, context.request(FUNCTION));
        assertEquals(DecisionOutcome.PERMIT, permittedScope.decision().outcome());
        assertTrue(permittedScope.retrievalScope().isPresent());
        assertEquals(permittedScope.retrievalScope(), authoriser.authoriseWithRetrievalScope(
                context.passport("another-identity"), context.request(FUNCTION)).retrievalScope());

        SignedPassport expired = context.passport("oidc:test-identity", START.minusSeconds(600), START.minusSeconds(1));
        var expiredDecision = authoriser.authoriseWithRetrievalScope(expired, context.request(FUNCTION));
        assertEquals(DecisionOutcome.DENY, expiredDecision.decision().outcome());
        assertEquals(ReasonCode.EXPIRED_PASSPORT, expiredDecision.decision().reason());
        assertTrue(expiredDecision.retrievalScope().isEmpty());

        CentralAuthorityHeartbeat revoked = context.heartbeat(1, Set.of(passport.passport().passportId()), START.plusSeconds(1));
        assertTrue(context.state.applyHeartbeat(context.heartbeatSigner.sign(revoked), context.heartbeatVerifier));
        var revokedDecision = authoriser.authorise(passport, context.request(FUNCTION));
        assertEquals(DecisionOutcome.DENY, revokedDecision.outcome());
        assertEquals(ReasonCode.REVOKED_PASSPORT, revokedDecision.reason());
        var revokedScope = authoriser.authoriseWithRetrievalScope(passport, context.request(FUNCTION));
        assertEquals(DecisionOutcome.DENY, revokedScope.decision().outcome());
        assertEquals(ReasonCode.REVOKED_PASSPORT, revokedScope.decision().reason());
        assertTrue(revokedScope.retrievalScope().isEmpty());

        RepositoryRevisionLike revisionTwo = context.revisionTwo();
        CentralAuthorityHeartbeat newerRevision = context.heartbeat(1, Set.of(passport.passport().passportId()),
                START.plusSeconds(2), revisionTwo.number(), revisionTwo.digest());
        assertTrue(context.state.applyHeartbeat(context.heartbeatSigner.sign(newerRevision), context.heartbeatVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
        assertEquals(DecisionOutcome.INDETERMINATE,
                authoriser.authorise(passport, context.request(FUNCTION)).outcome());
        var staleScope = authoriser.authoriseWithRetrievalScope(passport, context.request(FUNCTION));
        assertEquals(DecisionOutcome.INDETERMINATE, staleScope.decision().outcome());
        assertTrue(staleScope.retrievalScope().isEmpty());
        assertFalse(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        SignedSnapshot revisionTwoSnapshot = context.snapshotSigner.sign(context.content, 2);
        assertTrue(context.state.activateSnapshot(revisionTwoSnapshot, context.snapshotVerifier));
        assertEquals(AuthorityState.OPERATIONAL, context.state.state());
        assertEquals(PassportCurrencyStatus.REVOKED, context.state.check(passport.passport()));
    }

    @Test
    void heartbeatExpiryBlocksLocalUseAndInvalidSnapshotCannotActivate() throws Exception {
        TestContext context = new TestContext(true);
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        SatelliteLocalAuthoriser authoriser = context.localAuthoriser();
        assertEquals(DecisionOutcome.PERMIT,
                authoriser.authorise(context.passport(), context.request(FUNCTION)).outcome());
        var scoped = authoriser.authoriseWithRetrievalScope(context.passport(), context.request(FUNCTION));
        assertEquals(DecisionOutcome.PERMIT, scoped.decision().outcome());

        context.clock.set(START.plusSeconds(31));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
        assertEquals(DecisionOutcome.INDETERMINATE,
                authoriser.authorise(context.passport(), context.request(FUNCTION)).outcome());
        var unavailableScope = authoriser.authoriseWithRetrievalScope(context.passport(), context.request(FUNCTION));
        assertEquals(DecisionOutcome.INDETERMINATE, unavailableScope.decision().outcome());
        assertTrue(unavailableScope.retrievalScope().isEmpty());
        assertEquals(PassportCurrencyStatus.UNAVAILABLE, context.state.check(context.passport().passport()));
    }

    @Test
    void scopedAuthorisationReturnsScopeFromThePermittingRoleAndDeniesMissingScope() throws Exception {
        TestContext scopedContext = new TestContext(true);
        scopedContext.register();
        assertTrue(scopedContext.state.activateSnapshot(scopedContext.snapshot, scopedContext.snapshotVerifier));
        var scoped = scopedContext.localAuthoriser().authoriseWithRetrievalScope(
                scopedContext.passport(), scopedContext.request(FUNCTION));

        assertEquals(DecisionOutcome.PERMIT, scoped.decision().outcome());
        assertEquals("reader", scoped.decision().selectedRoleId());
        assertTrue(scoped.retrievalScope().isPresent());
        assertEquals(scopedContext.state.activeAuthority().orElseThrow().revision(),
                scoped.decision().repositoryRevision());

        TestContext noScopeContext = new TestContext(false);
        noScopeContext.register();
        assertTrue(noScopeContext.state.activateSnapshot(noScopeContext.snapshot, noScopeContext.snapshotVerifier));
        ScopedAuthorisationDecision denied = noScopeContext.localAuthoriser().authoriseWithRetrievalScope(
                noScopeContext.passport(), noScopeContext.request(FUNCTION));

        assertEquals(DecisionOutcome.DENY, denied.decision().outcome());
        assertEquals(ReasonCode.NO_ROLE_RETRIEVAL_SCOPE, denied.decision().reason());
        assertTrue(denied.retrievalScope().isEmpty());
        assertEquals(DecisionOutcome.PERMIT,
                noScopeContext.localAuthoriser().authorise(noScopeContext.passport(),
                        noScopeContext.request(FUNCTION)).outcome());
    }

    @Test
    void decisionAndScopeRemainFromOneSnapshotWhenRevisionChangesDuringAdjudication() throws Exception {
        TestContext context = new TestContext(true);
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        CountDownLatch adjudicationEntered = new CountDownLatch(1);
        CountDownLatch continueAdjudication = new CountDownLatch(1);
        TrustedRequestContextFactsProvider blockingFacts = (contextId, request) -> {
            adjudicationEntered.countDown();
            try {
                if (!continueAdjudication.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("test did not release scoped adjudication");
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("scoped adjudication was interrupted", interrupted);
            }
            return new RequestContextFacts(FactsStatus.VERIFIED, request.targetIUConcept(),
                    request.requestedFunction(), request.associatedInstant(), request.associatedLocation());
        };
        SatelliteLocalAuthoriser authoriser = context.localAuthoriser(blockingFacts);
        AtomicReference<ScopedAuthorisationDecision> result = new AtomicReference<>();
        Thread decisionThread = new Thread(() -> result.set(authoriser.authoriseWithRetrievalScope(
                context.passport(), context.request(FUNCTION))));
        decisionThread.start();
        assertTrue(adjudicationEntered.await(5, TimeUnit.SECONDS));

        UUID replacementNode = UUID.fromString("223e4567-e89b-42d3-a456-426614174000");
        PolicyRepositoryContent replacementContent = context.contentWithScope(replacementNode);
        SignedSnapshot replacementSnapshot = context.snapshotSigner.sign(replacementContent, 2);
        CentralAuthorityHeartbeat newerRevision = new CentralAuthorityHeartbeat("central-node-1",
                replacementSnapshot.revision(), 0, 1, Set.of(), START.plusSeconds(1));
        assertTrue(context.state.applyHeartbeat(context.heartbeatSigner.sign(newerRevision), context.heartbeatVerifier));
        assertTrue(context.state.activateSnapshot(replacementSnapshot, context.snapshotVerifier));
        continueAdjudication.countDown();
        decisionThread.join(TimeUnit.SECONDS.toMillis(5));

        assertFalse(decisionThread.isAlive());
        assertTrue(result.get() != null);
        assertEquals(DecisionOutcome.PERMIT, result.get().decision().outcome());
        assertEquals(1, result.get().decision().repositoryRevision().number());
        assertEquals(Set.of(UUID.fromString("123e4567-e89b-42d3-a456-426614174000")),
                result.get().retrievalScope().orElseThrow().originatingNodeIds());
        assertEquals(2, context.state.activeRevision().number());
    }

    /** Reusable signing, repository and clock fixture for maintained Satellite authority plan tests. */
    static final class TestContext {
        final MutableClock clock = new MutableClock(START);
        final PolicyValidator validator = new PolicyValidator();
        final CanonicalJsonCodec json = new CanonicalJsonCodec();
        final PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
        final CentralHeartbeatCodec heartbeatCodec = new CentralHeartbeatCodec(json);
        final PassportCodec passportCodec = new PassportCodec(json);
        final Ed25519SignatureService signatures = new Ed25519SignatureService();
        final KeyPair keys = keyPair();
        final TrustAnchors trustAnchors = new TrustAnchors(Map.of("central-key", keys.getPublic()));
        final PolicyRepositoryContent content;
        final SnapshotSigner snapshotSigner = new SnapshotSigner(keys.getPrivate(), "central-key",
                repositoryCodec, validator, signatures);
        final CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(
                () -> trustAnchors, repositoryCodec, validator, signatures);
        final CentralHeartbeatSigner heartbeatSigner = new CentralHeartbeatSigner(keys.getPrivate(),
                "central-key", heartbeatCodec, signatures);
        final CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(
                () -> trustAnchors, heartbeatCodec, signatures, clock, Duration.ofMinutes(1), Duration.ofSeconds(2));
        final SatelliteAuthorityState state = new SatelliteAuthorityState(Set.of("central-node-1"),
                Duration.ofSeconds(30), clock);
        final SignedSnapshot snapshot;

        TestContext() {
            this(false);
        }

        TestContext(boolean withScope) {
            content = content(withScope);
            snapshot = snapshotSigner.sign(content, 1);
        }

        void register() {
            state.markRegistered();
            assertTrue(state.applyHeartbeat(heartbeatSigner.sign(heartbeat(0, Set.of(), START)), heartbeatVerifier));
        }

        /** Proves the required full snapshot and heartbeat gates independently after a failed verification. */
        void verifyInvalidRequiredSnapshotCannotBeClearedByHeartbeatAlone() {
            register();
            assertTrue(state.activateSnapshot(snapshot, snapshotVerifier));
            assertEquals(AuthorityState.OPERATIONAL, state.state());

            byte[] invalidSignature = snapshot.signature();
            invalidSignature[0] ^= 0x01;
            SignedSnapshot invalidSnapshot = new SignedSnapshot(snapshot.revision(), snapshot.keyId(),
                    snapshot.canonicalContent(), invalidSignature);
            assertFalse(state.activateSnapshot(invalidSnapshot, snapshotVerifier));
            assertEquals(AuthorityState.BLOCKED, state.state());

            var heartbeatOnly = heartbeatSigner.sign(heartbeat(0, Set.of(), START.plusSeconds(1)));

            assertTrue(state.applyHeartbeat(heartbeatOnly, heartbeatVerifier));
            assertEquals(AuthorityState.BLOCKED, state.state());
            assertTrue(state.activeAuthority().isEmpty());

            assertTrue(state.activateSnapshot(snapshot, snapshotVerifier));
            assertEquals(AuthorityState.OPERATIONAL, state.state());
        }

        CentralAuthorityHeartbeat heartbeat(long sequence, Set<UUID> revoked, Instant issuedAt) {
            return heartbeat(sequence, revoked, issuedAt, 1, snapshot.revision().contentSha256());
        }

        CentralAuthorityHeartbeat heartbeat(long sequence, Set<UUID> revoked, Instant issuedAt,
                                            long revisionNumber, String digest) {
            return new CentralAuthorityHeartbeat("central-node-1",
                    new net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision(revisionNumber, digest),
                    0, sequence, revoked, issuedAt);
        }

        private RepositoryRevisionLike revisionTwo() {
            return new RepositoryRevisionLike(2, snapshot.revision().contentSha256());
        }

        SignedPassport passport() {
            return passport("oidc:test-identity", START.minusSeconds(1), START.plusSeconds(300));
        }

        SignedPassport passport(String identity) {
            return passport(identity, START.minusSeconds(1), START.plusSeconds(300));
        }

        SignedPassport passport(String identity, Instant issuedAt, Instant expiresAt) {
            Passport claims = new Passport(UUID.randomUUID(), identity, "reader", issuedAt, expiresAt, 0);
            return new PassportSigner(keys.getPrivate(), "central-key", passportCodec, signatures).sign(claims);
        }

        SatelliteLocalAuthoriser localAuthoriser() {
            return localAuthoriser((contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED,
                    request.targetIUConcept(), request.requestedFunction(), request.associatedInstant(),
                    request.associatedLocation()));
        }

        SatelliteLocalAuthoriser localAuthoriser(TrustedRequestContextFactsProvider contextFacts) {
            RequestValidator requestValidator = new RequestValidator(reference ->
                    new InformationUnitFacts(FactsStatus.VERIFIED, reference, List.of()), contextFacts);
            PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator,
                    new RoleCompositionResolver(validator), requestValidator,
                    new CompleteItemAdjudicator(), clock);
            PassportVerifier passportVerifier = new PassportVerifier(() -> trustAnchors,
                    passportCodec, signatures, state, clock);
            return new SatelliteLocalAuthoriser(state, passportVerifier, adjudicator, clock);
        }

        AuthorisationRequest request(Topic function) {
            InformationUnitReference reference = new InformationUnitReference(CONCEPT,
                    UUID.fromString("1f8fad5b-d9cb-469f-a165-70867728950e"), 4);
            AuthorisationRequestItem item = new AuthorisationRequestItem(CONCEPT, List.of(), reference,
                    function, clock.instant(), "satellite-location");
            return new AuthorisationRequest(UUID.randomUUID(), "patient.read", List.of(item));
        }

        private static PolicyRepositoryContent content(boolean withScope) {
            AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()),
                    List.of(TopicMask.all()), TemporalBoundary.universal(), LocationBoundary.universal(),
                    List.of(TopicMask.all()));
            AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                    List.of(FUNCTION_MASK), TemporalBoundary.universal(), LocationBoundary.universal());
            AuthorisationProfileItem item = new AuthorisationProfileItem("read-item", "Read", List.of(concern),
                    List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
            Map<String, RoleRetrievalScope> scopes = withScope
                    ? Map.of("reader", new RoleRetrievalScope(Set.of(UUID.fromString(
                            "123e4567-e89b-42d3-a456-426614174000")), START.minusSeconds(10), START.plusSeconds(600)))
                    : Map.of();
            return new PolicyRepositoryContent("software-0.0.0",
                    Map.of("policy", new NamedPolicy("policy", "Policy")), Map.of(item.id(), item),
                    Map.of("reader-profile", new AuthorisationProfile("reader-profile", "Reader",
                            List.of(item.id()), List.of())),
                    Map.of("reader", new Role("reader", "Reader Role", List.of(), List.of("reader-profile"))),
                    scopes);
        }

        PolicyRepositoryContent contentWithScope(UUID nodeId) {
            return new PolicyRepositoryContent(content.softwareRelease(), content.policies(), content.profileItems(),
                    content.profiles(), content.roles(), Map.of("reader", new RoleRetrievalScope(Set.of(nodeId),
                            START.plusSeconds(10), START.plusSeconds(700))));
        }

        private static KeyPair keyPair() {
            try {
                return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            } catch (Exception failure) {
                throw new IllegalStateException(failure);
            }
        }
    }

    /** Separate synthetic revision fields for rollback and substitution scenarios. */
    private record RepositoryRevisionLike(long number, String digest) {
    }

    /** Advance trusted test time independently of heartbeat issue and receipt. */
    static final class MutableClock extends Clock {
        private final AtomicReference<Instant> instant;

        MutableClock(Instant initial) {
            instant = new AtomicReference<>(initial);
        }

        void set(Instant value) {
            instant.set(value);
        }

        /** Identify the zone used for deterministic evidence timestamps. */
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        /** Keep the fixture clock’s time source independent of presentation zone. */
        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        /** Sample the current test time at this enforcement boundary. */
        @Override
        public Instant instant() {
            return instant.get();
        }
    }
}
