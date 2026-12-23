/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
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
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.bootstrap.datatypes.BootstrapAuthorizationResult;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;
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

    @TestFactory
    Stream<DynamicTest> restrictedBootstrapIdentityVectors(@TempDir java.nio.file.Path directory) {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-BOOT-0001.03 Wrong deployment identity is denied", () -> {
                    BootstrapAuthority authority = authority(new FileOccurrenceJournal(
                            directory.resolve("wrong-deployment-identity.jsonl"), new byte[32], new CanonicalJsonCodec()),
                            new AtomicBoolean(false), (signal, reason) -> { });
                    assertFalse(authority.authorizeBootstrap("wrong-deployment-identity", request()).permits());
                }),
                DynamicTest.dynamicTest("THEMIS-BOOT-0001.04 Ordinary operational identity is denied", () -> {
                    BootstrapAuthority authority = authority(new FileOccurrenceJournal(
                            directory.resolve("ordinary-identity.jsonl"), new byte[32], new CanonicalJsonCodec()),
                            new AtomicBoolean(false), (signal, reason) -> { });
                    assertFalse(authority.authorizeBootstrap("ordinary-identity", request()).permits());
                }),
                DynamicTest.dynamicTest("THEMIS-BOOT-0001.05 Scope outside the restricted privilege is denied", () -> {
                    BootstrapAuthority authority = authority(new FileOccurrenceJournal(
                            directory.resolve("out-of-scope.jsonl"), new byte[32], new CanonicalJsonCodec()),
                            new AtomicBoolean(false), (signal, reason) -> { });
                    AuthorisationRequest outOfScope = new AuthorisationRequest(UUID.randomUUID(),
                            "restricted.bootstrap.load", List.of(new AuthorisationRequestItem(CONCEPT, List.of(), IU,
                            Topic.fromCanonicalName("Function=CHANGE"), NOW, "bootstrap-mount")));
                    assertFalse(authority.authorizeBootstrap("bootstrap-subject", outOfScope).permits());
                }));
    }

    @Test
    @DisplayName("THEMIS-BOOT-0001.02 Unverifiable deployment identity is denied")
    void unverifiableDeploymentIdentityIsDenied(@TempDir java.nio.file.Path directory) {
        IdentityEvidenceVerifier unavailable = evidence -> {
            throw new IdentityVerificationException("controlled verification failure");
        };
        BootstrapAuthority authority = authority(new FileOccurrenceJournal(directory.resolve("unverifiable.jsonl"),
                new byte[32], new CanonicalJsonCodec()), new AtomicBoolean(false), (signal, reason) -> { },
                new BootstrapStore(bootstrapPolicy, codec), unavailable);

        assertFalse(authority.authorizeBootstrap("bootstrap-subject", request()).permits());
    }

    @Test
    @DisplayName("THEMIS-BOOT-0001.01, THEMIS-BOOT-0003 and THEMIS-RECOV-0003 essential-only recovery")
    void bootstrapAndRecoveryRequireEssentialPermission(@TempDir java.nio.file.Path directory)
            throws Exception {
        AtomicBoolean processingAllowed = new AtomicBoolean(false);
        AtomicBoolean essentialAllowed = new AtomicBoolean(true);
        FileOccurrenceJournal journal = new FileOccurrenceJournal(directory.resolve("protected/journal.jsonl"),
                new byte[32], new CanonicalJsonCodec());
        BootstrapAuthority authority = authority(journal, ProcessingPermissionSource.of(processingAllowed::get,
                essentialAllowed::get), (signal, reason) -> { });

        BootstrapAuthorizationResult initial = authority.authorizeBootstrap("bootstrap-subject", request());
        assertTrue(initial.permits());
        authority.completeBootstrap();
        assertEquals(BootstrapState.OPERATIONAL, authority.state());
        assertFalse(authority.authorizeBootstrap("bootstrap-subject", request()).permits());

        essentialAllowed.set(false);
        assertFalse(authority.beginRecovery("bootstrap-subject", request()).permits(),
                "recovery is denied when the independently scoped essential permission is absent");
        essentialAllowed.set(true);
        assertTrue(authority.beginRecovery("bootstrap-subject", request()).permits());
        assertEquals(BootstrapState.RECOVERY, authority.state());
        essentialAllowed.set(false);
        assertFalse(authority.authorizeRecovery("bootstrap-subject", request()).permits());
        essentialAllowed.set(true);
        assertTrue(authority.authorizeRecovery("bootstrap-subject", request()).permits());
        authority.completeRecovery();

        assertEquals(BootstrapState.OPERATIONAL, authority.state());
        assertEquals(3, journal.replay().size());
    }

    /** Losing the first receipt must never cause protected replay under an ordinary grant. */
    @Test
    void bootstrapCompletionReplayRequiresIndependentImport(@TempDir java.nio.file.Path directory) throws Exception {
        var journal = new FileOccurrenceJournal(directory.resolve("protected/replay.jsonl"),
                new byte[32], new CanonicalJsonCodec());
        var store = new PostCommitBootstrapStore();
        var authority = authority(journal, new AtomicBoolean(false), (signal, reason) -> { }, store);
        var id = UUID.randomUUID();
        var first = new AtomicReference<Occurrence>();
        var loader = new ThemisBootstrapRepositoryLoader(authority, store, codec, policyValidator,
                journal, occurrence -> !first.compareAndSet(null, occurrence), (signal, reason) -> { },
                Clock.fixed(NOW, ZoneOffset.UTC));
        for (int attempt = 0; attempt < 2; attempt++) {
            assertThrows(BootstrapOutcomeUncertainException.class,
                    () -> loader.loadInitial(bootstrapPolicy, id, "bootstrap-subject", request()));
            assertTrue(store.current().isEmpty());
        }
        var provider = new net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture() {
            /** Fail the test if recovery silently falls back to ordinary submission. */
            @Override public boolean captureConfirmed(Occurrence occurrence) {
                throw new AssertionError("Ordinary submission cannot import journal evidence");
            }

            /** Allow only the original protected completion selected before the simulated interruption. */
            @Override public boolean importConfirmed(Occurrence occurrence) {
                return first.get().equals(occurrence);
            }
        };
        var recovery = new ThemisBootstrapRepositoryLoader(authority, store, codec, policyValidator,
                journal, provider, (signal, reason) -> { }, Clock.fixed(NOW, ZoneOffset.UTC));
        var revision = recovery.loadInitial(bootstrapPolicy, id, "bootstrap-subject", request());
        assertEquals(revision, store.current().orElseThrow().revision());
        assertEquals(1, store.commitCount.get());
    }

    @Test
    @DisplayName("THEMIS-JOURNAL-0001.05 and THEMIS-JOURNAL-0002.01 Throwing append withholds and requests SYSTEM_HALT")
    void missingOccurrenceJournalWithholdsBootstrapAndRequestsSystemHalt() {
        AtomicBoolean processingAllowed = new AtomicBoolean(false);
        AtomicInteger haltRequests = new AtomicInteger();
        OccurrenceJournal brokenJournal = new OccurrenceJournal() {
            /** Exercise the local journal write boundary before the operation may claim recovery evidence. */
            @Override
            public void append(Occurrence occurrence) throws JournalException {
                throw new JournalException("test journal failure");
            }

            /** Expose only the entries recoverable from this fixture after the simulated interruption. */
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

    @Test
    @DisplayName("THEMIS-JOURNAL-0001.05, THEMIS-JOURNAL-0002.02 and THEMIS-BOOT-0004 Post-commit append failure")
    void postCommitOccurrenceFailurePreservesCommitAndOperationCorrelation(@TempDir java.nio.file.Path directory)
            throws Exception {
        AtomicBoolean processingAllowed = new AtomicBoolean(false);
        AtomicInteger appendCount = new AtomicInteger();
        AtomicInteger haltRequests = new AtomicInteger();
        AtomicReference<String> haltReason = new AtomicReference<>();
        FileOccurrenceJournal durable = new FileOccurrenceJournal(directory.resolve("protected/post-commit.jsonl"),
                new byte[32], new CanonicalJsonCodec());
        OccurrenceJournal failSecondAppend = new OccurrenceJournal() {
            /** Exercise the local journal write boundary before the operation may claim recovery evidence. */
            @Override
            public void append(Occurrence occurrence) throws JournalException {
                if (appendCount.incrementAndGet() == 2) {
                    throw new JournalException("controlled post-commit evidence failure");
                }
                durable.append(occurrence);
            }

            /** Expose only the entries recoverable from this fixture after the simulated interruption. */
            @Override
            public List<Occurrence> replay() throws JournalException {
                return durable.replay();
            }
        };
        PostCommitBootstrapStore store = new PostCommitBootstrapStore();
        BootstrapAuthority authority = authority(failSecondAppend, processingAllowed, (signal, reason) -> {
            assertEquals(net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal.SYSTEM_HALT, signal);
            haltReason.set(reason);
            haltRequests.incrementAndGet();
        }, store);
        UUID operationId = UUID.randomUUID();
        ThemisBootstrapRepositoryLoader loader = new ThemisBootstrapRepositoryLoader(authority, store, codec,
                policyValidator, failSecondAppend, occurrence -> true, (signal, reason) -> {
                    assertEquals(net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal.SYSTEM_HALT, signal);
                    haltReason.set(reason);
                    haltRequests.incrementAndGet();
                }, Clock.fixed(NOW, ZoneOffset.UTC));

        BootstrapOutcomeUncertainException unresolved = assertThrows(BootstrapOutcomeUncertainException.class,
                () -> loader.loadInitial(bootstrapPolicy, operationId, "bootstrap-subject", request()));

        assertEquals(operationId, unresolved.operationId());
        assertEquals(1, unresolved.committedRevision().number());
        assertTrue(store.current().isEmpty());
        assertEquals(1, store.latestCommitted().orElseThrow().revision().number());
        assertEquals(2, appendCount.get());
        assertEquals(1, durable.replay().size());
        assertEquals(1, haltRequests.get());
        assertEquals("THEMIS_BOOTSTRAP_COMPLETION_JOURNAL_UNAVAILABLE", haltReason.get());
        assertEquals(BootstrapState.BOOTSTRAP, authority.state());

        RepositoryRevision retryResult = loader.loadInitial(bootstrapPolicy, operationId,
                "bootstrap-subject", request());
        assertEquals(unresolved.committedRevision(), retryResult);
        assertEquals(retryResult, store.current().orElseThrow().revision());
        assertEquals(1, store.commitCount.get(), "retry must not create another repository revision");
        assertEquals(4, appendCount.get());
        assertEquals(3, durable.replay().size());
        assertEquals(1, durable.replay().stream().filter(occurrence -> occurrence.occurrenceId().equals(operationId)
                && occurrence.outcomeCode().equals("INITIAL_REPOSITORY_LOAD_RECONCILED_1")).count());
        assertEquals(1, haltRequests.get(), "successfully reconciled retry must not repeat the halt request");
        processingAllowed.set(true);
        authority.completeBootstrap();
        assertEquals(BootstrapState.OPERATIONAL, authority.state());
    }

    private BootstrapAuthority authority(OccurrenceJournal journal, AtomicBoolean processingAllowed,
                                         net.fhirfactory.harmonia.themis.central.control.ControlSignalSink signalSink) {
        return authority(journal, processingAllowed, signalSink, new BootstrapStore(bootstrapPolicy, codec));
    }

    private BootstrapAuthority authority(OccurrenceJournal journal, AtomicBoolean processingAllowed,
                                         net.fhirfactory.harmonia.themis.central.control.ControlSignalSink signalSink,
                                         PolicyRepositoryStore store) {
        return authority(journal, processingAllowed, signalSink, store,
                evidence -> new VerifiedIdentity("issuer", evidence, NOW));
    }

    private BootstrapAuthority authority(OccurrenceJournal journal, AtomicBoolean processingAllowed,
                                         net.fhirfactory.harmonia.themis.central.control.ControlSignalSink signalSink,
                                         PolicyRepositoryStore store,
                                         IdentityEvidenceVerifier identityVerifier) {
        return authority(journal, processingAllowed, signalSink, store, identityVerifier, bootstrapPolicy);
    }

    private BootstrapAuthority authority(OccurrenceJournal journal, AtomicBoolean processingAllowed,
                                         net.fhirfactory.harmonia.themis.central.control.ControlSignalSink signalSink,
                                         PolicyRepositoryStore store,
                                         IdentityEvidenceVerifier identityVerifier,
                                         PolicyRepositoryContent policy) {
        return authority(journal, ProcessingPermissionSource.of(processingAllowed::get), signalSink, store,
                identityVerifier, policy);
    }

    private BootstrapAuthority authority(OccurrenceJournal journal, ProcessingPermissionSource processingPermission,
                                         net.fhirfactory.harmonia.themis.central.control.ControlSignalSink signalSink) {
        return authority(journal, processingPermission, signalSink, new BootstrapStore(bootstrapPolicy, codec),
                evidence -> new VerifiedIdentity("issuer", evidence, NOW), bootstrapPolicy);
    }

    private BootstrapAuthority authority(OccurrenceJournal journal, ProcessingPermissionSource processingPermission,
                                         net.fhirfactory.harmonia.themis.central.control.ControlSignalSink signalSink,
                                         PolicyRepositoryStore store, IdentityEvidenceVerifier identityVerifier,
                                         PolicyRepositoryContent policy) {
        TrustedInformationUnitFacts iuFacts = reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, IU, List.of());
        TrustedRequestContextFactsProvider requestFacts = (contextId, item) ->
                new RequestContextFacts(FactsStatus.VERIFIED, item.targetIUConcept(), item.requestedFunction(),
                        item.associatedInstant(), item.associatedLocation());
        RequestValidator requestValidator = new RequestValidator(iuFacts, requestFacts);
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(policyValidator,
                new RoleCompositionResolver(policyValidator), requestValidator,
                new CompleteItemAdjudicator(), Clock.fixed(NOW, ZoneOffset.UTC));
        return new BootstrapAuthority(identityVerifier, Set.of(eligibleIdentity.identityId()), policy,
                "bootstrap-role", adjudicator, store, codec, policyValidator, journal, signalSink,
                processingPermission, Clock.fixed(NOW, ZoneOffset.UTC));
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

    @Test
    void bootstrapPolicyCannotCarryEchoRetrievalScope(@TempDir java.nio.file.Path directory) {
        PolicyRepositoryContent base = bootstrapPolicy;
        PolicyRepositoryContent invalid = new PolicyRepositoryContent(base.softwareRelease(), base.policies(),
                base.profileItems(), base.profiles(), base.roles(), Map.of("bootstrap-role",
                        new RoleRetrievalScope(Set.of(UUID.fromString("123e4567-e89b-42d3-a456-426614174001")),
                                NOW.minusSeconds(60), NOW.plusSeconds(60))));

        assertThrows(IllegalArgumentException.class, () -> authority(
                new FileOccurrenceJournal(directory.resolve("bootstrap-scope.jsonl"), new byte[32],
                        new CanonicalJsonCodec()), new AtomicBoolean(false), (signal, reason) -> { },
                new BootstrapStore(invalid, codec), evidence -> new VerifiedIdentity("issuer", evidence, NOW), invalid));
    }

    /** Expose the controlled repository state used to exercise Bootstrap authorisation. */
    private static final class BootstrapStore implements PolicyRepositoryStore {
        private final StoredPolicyRevision stored;

        private BootstrapStore(PolicyRepositoryContent content, PolicyRepositoryCodec codec) {
            stored = new StoredPolicyRevision(new RepositoryRevision(1, codec.sha256(content)), UUID.randomUUID(),
                    "bootstrap-test", NOW, codec.encode(content));
        }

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
        public net.fhirfactory.harmonia.themis.central.repository.EligibilityConfirmationResult confirmEligibility(
                UUID operationId, RepositoryRevision revision, UUID acknowledgedOccurrenceId) {
            return net.fhirfactory.harmonia.themis.central.repository.EligibilityConfirmationResult.ALREADY_CONFIRMED;
        }

        /** Exercise the fixture’s write boundary independently of subsequent eligibility confirmation. */
        @Override
        public RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                                         String actorIdentity, long expectedCurrentRevision) {
            throw new UnsupportedOperationException("bootstrap test store is read-only");
        }
    }

    /** Distinguish a recorded commit from eligibility when completion is interrupted. */
    private final class PostCommitBootstrapStore implements PolicyRepositoryStore {
        private final AtomicInteger commitCount = new AtomicInteger();
        private StoredPolicyRevision stored;
        private boolean eligible;

        /** Use the state supplied by this fixture without opening an external repository. */
        @Override
        public void initialize() {
        }

        /** Return the revision visible to ordinary consumers under this fixture’s eligibility state. */
        @Override
        public java.util.Optional<StoredPolicyRevision> current() {
            return eligible ? java.util.Optional.ofNullable(stored) : java.util.Optional.empty();
        }

        /** Inspect committed state independently of the revision visible to consumers. */
        @Override
        public java.util.Optional<StoredPolicyRevision> latestCommitted() {
            return java.util.Optional.ofNullable(stored);
        }

        /** Keep confirmation distinct from the preceding policy commit in the test store. */
        @Override
        public net.fhirfactory.harmonia.themis.central.repository.EligibilityConfirmationResult confirmEligibility(
                UUID operationId, RepositoryRevision revision, UUID acknowledgedOccurrenceId) {
            if (stored == null || !stored.operationId().equals(operationId) || !stored.revision().equals(revision)) {
                throw new net.fhirfactory.harmonia.themis.central.repository.EligibilityCorrelationException(
                        operationId, revision);
            }
            if (eligible) {
                return net.fhirfactory.harmonia.themis.central.repository.EligibilityConfirmationResult.ALREADY_CONFIRMED;
            }
            eligible = true;
            return net.fhirfactory.harmonia.themis.central.repository.EligibilityConfirmationResult.CONFIRMED;
        }

        /** Exercise the fixture’s write boundary independently of subsequent eligibility confirmation. */
        @Override
        public RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                                         String actorIdentity, long expectedCurrentRevision) {
            commitCount.incrementAndGet();
            if (stored != null) {
                if (stored.operationId().equals(operationId) && stored.actorIdentity().equals(actorIdentity)
                        && stored.revision().contentSha256().equals(contentSha256)) {
                    return stored.revision();
                }
                throw new IllegalStateException("test Bootstrap operation does not match the committed revision");
            }
            if (expectedCurrentRevision != 0) {
                throw new IllegalStateException("test bootstrap repository head changed unexpectedly");
            }
            RepositoryRevision revision = new RepositoryRevision(1, contentSha256);
            stored = new StoredPolicyRevision(revision, operationId, actorIdentity, NOW, canonicalContent);
            return revision;
        }
    }
}
