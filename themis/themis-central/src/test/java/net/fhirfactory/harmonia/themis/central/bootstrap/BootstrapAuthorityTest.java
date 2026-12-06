/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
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
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import net.fhirfactory.harmonia.themis.central.bootstrap.datatypes.BootstrapAuthorizationResult;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
/** Proves bootstrap/recovery confinement and that journal failure prevents permission. */
class BootstrapAuthorityTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Topic CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Repository");
    private static final Topic FUNCTION = Topic.fromCanonicalName("Function=BOOTSTRAP");
    private static final InformationUnitReference IU = new InformationUnitReference(CONCEPT,
            UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e"), 1);
    private final PolicyValidator policyValidator = new PolicyValidator();
    private final PolicyRepositoryCodec codec = new PolicyRepositoryCodec(new CanonicalJsonCodec());
    private final PolicyRepositoryContent bootstrapPolicy = bootstrapPolicy();
    private final VerifiedIdentity eligibleIdentity = new VerifiedIdentity("issuer", "bootstrap-subject", NOW);

    @Test
    void bootstrapDisablesInOperationalModeAndRecoveryRequiresWithheldProcessing(@TempDir java.nio.file.Path directory)
            throws Exception {
        AtomicBoolean processingAllowed = new AtomicBoolean(false);
        FileOccurrenceJournal journal = new FileOccurrenceJournal(directory.resolve("protected/journal.jsonl"),
                new byte[32], new CanonicalJsonCodec());
        BootstrapAuthority authority = authority(journal, processingAllowed, (signal, reason) -> { });

        BootstrapAuthorizationResult initial = authority.authorizeBootstrap("bootstrap-subject", request());
        assertTrue(initial.permits());
        processingAllowed.set(true);
        authority.completeBootstrap();
        assertEquals(BootstrapState.OPERATIONAL, authority.state());
        assertFalse(authority.authorizeBootstrap("bootstrap-subject", request()).permits());

        processingAllowed.set(false);
        assertTrue(authority.beginRecovery("bootstrap-subject", request()).permits());
        assertEquals(BootstrapState.RECOVERY, authority.state());
        assertTrue(authority.authorizeRecovery("bootstrap-subject", request()).permits());
        processingAllowed.set(true);
        authority.completeRecovery();

        assertEquals(BootstrapState.OPERATIONAL, authority.state());
        assertEquals(3, journal.replay().size());
    }

    @Test
    void missingOccurrenceJournalWithholdsBootstrapAndRequestsSystemHalt() {
        AtomicBoolean processingAllowed = new AtomicBoolean(false);
        AtomicInteger haltRequests = new AtomicInteger();
        OccurrenceJournal brokenJournal = new OccurrenceJournal() {
            @Override
            public void append(Occurrence occurrence) throws JournalException {
                throw new JournalException("test journal failure");
            }

            @Override
            public List<Occurrence> replay() {
                return List.of();
            }
        };
        BootstrapAuthority authority = authority(brokenJournal, processingAllowed,
                (signal, reason) -> haltRequests.incrementAndGet());

        BootstrapAuthorizationResult result = authority.authorizeBootstrap("bootstrap-subject", request());

        assertFalse(result.permits());
        assertEquals("JOURNAL_UNAVAILABLE", result.failureCode());
        assertEquals(BootstrapState.WITHHELD, authority.state());
        assertEquals(1, haltRequests.get());
    }

    private BootstrapAuthority authority(OccurrenceJournal journal, AtomicBoolean processingAllowed,
                                         net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignalSink signalSink) {
        PolicyRepositoryStore store = new BootstrapStore(bootstrapPolicy, codec);
        TrustedInformationUnitFacts iuFacts = reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, IU, List.of());
        TrustedRequestContextFactsProvider requestFacts = (contextId, item) ->
                new RequestContextFacts(FactsStatus.VERIFIED, item.targetIUConcept(), item.requestedFunction(),
                        item.associatedInstant(), item.associatedLocation());
        RequestValidator requestValidator = new RequestValidator(iuFacts, requestFacts);
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(policyValidator,
                new RoleCompositionResolver(policyValidator), requestValidator,
                new CompleteItemAdjudicator(), Clock.fixed(NOW, ZoneOffset.UTC));
        IdentityEvidenceVerifier identityVerifier = evidence -> new VerifiedIdentity("issuer", evidence, NOW);
        return new BootstrapAuthority(identityVerifier, Set.of(eligibleIdentity.identityId()), bootstrapPolicy,
                "bootstrap-role", adjudicator, store, codec, policyValidator, journal, signalSink,
                processingAllowed::get, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static AuthorisationRequest request() {
        AuthorisationRequestItem item = new AuthorisationRequestItem(CONCEPT, List.of(), IU, FUNCTION,
                NOW, "bootstrap-mount");
        return new AuthorisationRequest(UUID.randomUUID(), "restricted.bootstrap.load", List.of(item));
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

    private static final class BootstrapStore implements PolicyRepositoryStore {
        private final StoredPolicyRevision stored;

        private BootstrapStore(PolicyRepositoryContent content, PolicyRepositoryCodec codec) {
            stored = new StoredPolicyRevision(new RepositoryRevision(1, codec.sha256(content)), UUID.randomUUID(),
                    "bootstrap-test", NOW, codec.encode(content));
        }

        @Override
        public void initialize() {
        }

        @Override
        public java.util.Optional<StoredPolicyRevision> current() {
            return java.util.Optional.of(stored);
        }

        @Override
        public RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                                         String actorIdentity, long expectedCurrentRevision) {
            throw new UnsupportedOperationException("bootstrap test store is read-only");
        }
    }
}