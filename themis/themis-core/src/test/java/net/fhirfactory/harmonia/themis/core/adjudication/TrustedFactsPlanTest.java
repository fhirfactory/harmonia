/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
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
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/** Executes independently identified exact-revision, trusted-context and label-fact validation vectors. */
class TrustedFactsPlanTest {
    private static final String CONTEXT_ID = "facts.patient.access";
    private static final Topic CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Patient");
    private static final Topic OTHER_CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Observation");
    private static final Topic FUNCTION = Topic.fromCanonicalName("Function=ACCESS");
    private static final Topic CHANGE = Topic.fromCanonicalName("Function=CHANGE");
    private static final Topic CONFIDENTIAL = Topic.fromCanonicalNameWithVersion("Security:2=Confidential");
    private static final Topic RESTRICTED = Topic.fromCanonicalNameWithVersion("Security:2=Restricted");
    private static final Topic WRONG_VERSION = Topic.fromCanonicalNameWithVersion("Security:1=Confidential");
    private static final UUID IU_ID = UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e");
    private static final Instant EVENT_TIME = Instant.parse("2026-12-07T10:00:00Z");
    private static final String LOCATION = "facts-host-a";
    private static final InformationUnitReference EXACT = new InformationUnitReference(CONCEPT, IU_ID, 7);

    /** Verified empty metadata is accepted, but unavailable, substituted and omitted facts remain distinct. */
    @TestFactory
    Stream<DynamicTest> requestValidatorVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-FACT-0001.01 The referenced IU has verified empty metadata",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(), EVENT_TIME, LOCATION),
                                reference -> new InformationUnitFacts(FactsStatus.VERIFIED, EXACT, List.of()), null)),
                DynamicTest.dynamicTest("THEMIS-FACT-0001.02 Metadata is unavailable",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(), EVENT_TIME, LOCATION),
                                reference -> new InformationUnitFacts(FactsStatus.UNAVAILABLE, null, null),
                                ReasonCode.IU_REVISION_UNAVAILABLE)),
                DynamicTest.dynamicTest("THEMIS-FACT-0001.03 A newer IU revision is substituted",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(), EVENT_TIME, LOCATION),
                                reference -> new InformationUnitFacts(FactsStatus.VERIFIED,
                                        new InformationUnitReference(CONCEPT, IU_ID, 8), List.of()),
                                ReasonCode.UNTRUSTED_REQUEST_FACTS)),
                DynamicTest.dynamicTest("THEMIS-FACT-0001.04 A confirmed label is omitted",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(), EVENT_TIME, LOCATION),
                                reference -> new InformationUnitFacts(FactsStatus.VERIFIED, EXACT,
                                        List.of(CONFIDENTIAL)), ReasonCode.IU_REQUIREMENT_MISMATCH)));
    }

    /** Every caller-controlled fact and metadata label is varied independently against fixed trusted facts. */
    @TestFactory
    Stream<DynamicTest> requestIntegrityVectors() {
        InformationUnitFacts trusted = new InformationUnitFacts(FactsStatus.VERIFIED, EXACT,
                List.of(CONFIDENTIAL));
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-FACT-0002.01 Concept version differs from the trusted fact",
                        () -> assertReason(item(OTHER_CONCEPT, FUNCTION,
                                new InformationUnitReference(OTHER_CONCEPT, IU_ID, 7), List.of(CONFIDENTIAL),
                                EVENT_TIME, LOCATION), reference -> trusted,
                                ReasonCode.UNTRUSTED_REQUEST_FACTS)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.02 Function differs from the trusted fact",
                        () -> assertReason(item(CONCEPT, CHANGE, EXACT, List.of(CONFIDENTIAL), EVENT_TIME, LOCATION),
                                reference -> trusted, ReasonCode.UNTRUSTED_REQUEST_FACTS)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.03 IU identifier differs from the trusted fact",
                        () -> assertReason(item(CONCEPT, FUNCTION,
                                new InformationUnitReference(CONCEPT, UUID.randomUUID(), 7),
                                List.of(CONFIDENTIAL), EVENT_TIME, LOCATION), reference -> trusted,
                                ReasonCode.UNTRUSTED_REQUEST_FACTS)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.04 IU revision differs from the trusted fact",
                        () -> assertReason(item(CONCEPT, FUNCTION,
                                new InformationUnitReference(CONCEPT, IU_ID, 8), List.of(CONFIDENTIAL),
                                EVENT_TIME, LOCATION), reference -> trusted, ReasonCode.UNTRUSTED_REQUEST_FACTS)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.05 Event instant differs from the trusted fact",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(CONFIDENTIAL),
                                EVENT_TIME.plusSeconds(1), LOCATION), reference -> trusted,
                                ReasonCode.UNTRUSTED_REQUEST_FACTS)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.06 Location differs from the trusted fact",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(CONFIDENTIAL), EVENT_TIME,
                                "facts-host-b"), reference -> trusted, ReasonCode.UNTRUSTED_REQUEST_FACTS)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.07 Label version differs from the trusted fact",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(WRONG_VERSION), EVENT_TIME, LOCATION),
                                reference -> trusted, ReasonCode.IU_REQUIREMENT_MISMATCH)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.08 Label data is forged",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(RESTRICTED), EVENT_TIME, LOCATION),
                                reference -> trusted, ReasonCode.IU_REQUIREMENT_MISMATCH)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.09 Label data is duplicated",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(CONFIDENTIAL, CONFIDENTIAL),
                                EVENT_TIME, LOCATION), reference -> trusted, ReasonCode.INVALID_REQUEST)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.10 Label data is missing",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(), EVENT_TIME, LOCATION),
                                reference -> trusted, ReasonCode.IU_REQUIREMENT_MISMATCH)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.11 Label data is unavailable",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(CONFIDENTIAL), EVENT_TIME, LOCATION),
                                reference -> new InformationUnitFacts(FactsStatus.UNAVAILABLE, null, null),
                                ReasonCode.IU_REVISION_UNAVAILABLE)),
                DynamicTest.dynamicTest("THEMIS-FACT-0002.12 The fact provider raises an error",
                        () -> assertReason(item(CONCEPT, FUNCTION, EXACT, List.of(CONFIDENTIAL), EVENT_TIME, LOCATION),
                                reference -> { throw new IllegalStateException("controlled fixture failure"); },
                                ReasonCode.IU_REVISION_UNAVAILABLE)));
    }

    /** Exact-revision source authority preserves old permissions and prevents stricter metadata from broadening them. */
    @TestFactory
    Stream<DynamicTest> exactTopicMatchingVectors() {
        InformationUnitReference oldReference = new InformationUnitReference(CONCEPT, IU_ID, 7);
        InformationUnitReference newReference = new InformationUnitReference(CONCEPT, IU_ID, 8);
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-FACT-0003.01 Old facts match the old reference", () -> {
                    Map<InformationUnitReference, InformationUnitFacts> facts = Map.of(oldReference,
                            new InformationUnitFacts(FactsStatus.VERIFIED, oldReference, List.of(CONFIDENTIAL)));
                    assertPdpOutcome(facts, oldReference, List.of(CONFIDENTIAL), List.of(CONFIDENTIAL),
                            DecisionOutcome.PERMIT);
                }),
                DynamicTest.dynamicTest("THEMIS-FACT-0003.02 Old facts are submitted for the new reference", () -> {
                    Map<InformationUnitReference, InformationUnitFacts> facts = Map.of(newReference,
                            new InformationUnitFacts(FactsStatus.VERIFIED, oldReference, List.of(CONFIDENTIAL)));
                    var result = evaluate(facts, newReference, List.of(CONFIDENTIAL), List.of(CONFIDENTIAL));
                    assertEquals(ReasonCode.UNTRUSTED_REQUEST_FACTS, result.validationReason());
                }),
                DynamicTest.dynamicTest("THEMIS-FACT-0003.03 Honest new facts add an unmatched label", () -> {
                    List<Topic> labels = List.of(CONFIDENTIAL, RESTRICTED);
                    Map<InformationUnitReference, InformationUnitFacts> facts = Map.of(newReference,
                            new InformationUnitFacts(FactsStatus.VERIFIED, newReference, labels));
                    assertPdpOutcome(facts, newReference, labels, List.of(CONFIDENTIAL), DecisionOutcome.DENY);
                }),
                DynamicTest.dynamicTest("THEMIS-FACT-0003.04 Honest new facts supply a wrong supported label version", () -> {
                    List<Topic> labels = List.of(WRONG_VERSION);
                    Map<InformationUnitReference, InformationUnitFacts> facts = Map.of(newReference,
                            new InformationUnitFacts(FactsStatus.VERIFIED, newReference, labels));
                    assertPdpOutcome(facts, newReference, labels, List.of(CONFIDENTIAL), DecisionOutcome.DENY);
                }),
                DynamicTest.dynamicTest("THEMIS-FACT-0003.05 The policy control covers exact requirements", () -> {
                    List<Topic> labels = List.of(CONFIDENTIAL, RESTRICTED);
                    Map<InformationUnitReference, InformationUnitFacts> facts = Map.of(newReference,
                            new InformationUnitFacts(FactsStatus.VERIFIED, newReference, labels));
                    assertPdpOutcome(facts, newReference, labels, labels, DecisionOutcome.PERMIT);
                }));
    }

    private static void assertReason(AuthorisationRequestItem requestItem,
                                     net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts iuFacts,
                                     ReasonCode expected) {
        var registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext(CONTEXT_ID, CONCEPT, FUNCTION));
        RegisteredRequestContextFactsProvider contextFacts = new RegisteredRequestContextFactsProvider(registry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, CONCEPT, FUNCTION,
                        EVENT_TIME, LOCATION));
        RequestValidator validator = new RequestValidator(iuFacts, contextFacts);
        var request = new AuthorisationRequest(UUID.randomUUID(), CONTEXT_ID, List.of(requestItem));
        var result = validator.validate(request);
        if (expected == null) {
            assertTrue(result.valid());
        } else {
            assertEquals(expected, result.reason());
        }
    }

    private static void assertPdpOutcome(Map<InformationUnitReference, InformationUnitFacts> facts,
                                         InformationUnitReference reference, List<Topic> requestedLabels,
                                         List<Topic> supportedLabels, DecisionOutcome expected) {
        var result = evaluate(facts, reference, requestedLabels, supportedLabels);
        assertTrue(result.validationReason() == null,
                "valid trusted facts are required before PDP evaluation; got " + result.validationReason());
        assertEquals(expected, result.decision().outcome());
    }

    private static FactPdpResult evaluate(Map<InformationUnitReference, InformationUnitFacts> facts,
                                          InformationUnitReference reference, List<Topic> requestedLabels,
                                          List<Topic> supportedLabels) {
        var registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext(CONTEXT_ID, CONCEPT, FUNCTION));
        var contextFacts = new RegisteredRequestContextFactsProvider(registry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, CONCEPT, FUNCTION,
                        EVENT_TIME, LOCATION));
        RequestValidator requestValidator = new RequestValidator(candidate -> {
            InformationUnitFacts resolved = facts.get(candidate);
            return resolved == null
                    ? new InformationUnitFacts(FactsStatus.UNAVAILABLE, null, List.of()) : resolved;
        }, contextFacts);
        var request = new AuthorisationRequest(UUID.randomUUID(), CONTEXT_ID, List.of(item(CONCEPT, FUNCTION,
                reference, requestedLabels, EVENT_TIME, LOCATION)));
        var validation = requestValidator.validate(request);
        if (!validation.valid()) {
            return new FactPdpResult(validation.reason(), null);
        }
        PolicyRepositoryContent content = policy(supportedLabels);
        RepositoryRevision revision = new RepositoryRevision(1, "f".repeat(64));
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(new PolicyValidator(),
                new RoleCompositionResolver(new PolicyValidator()), requestValidator,
                new CompleteItemAdjudicator(), java.time.Clock.fixed(EVENT_TIME, java.time.ZoneOffset.UTC));
        return new FactPdpResult(null, adjudicator.adjudicate(content, revision, "facts-role", request));
    }

    private static PolicyRepositoryContent policy(List<Topic> supportedLabels) {
        List<TopicMask> labelMasks = supportedLabels.stream().map(topic ->
                TopicMask.fromCanonicalExpression(topic.getCanonicalNameWithVersion(), false)).toList();
        AuthorisationConcern concern = new AuthorisationConcern(
                List.of(TopicMask.fromCanonicalExpression(CONCEPT.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(FUNCTION.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal(), labelMasks);
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(
                List.of(TopicMask.fromCanonicalExpression(CONCEPT.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(FUNCTION.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("facts-item", "Facts item", List.of(concern),
                List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0", Map.of("facts-policy",
                new NamedPolicy("facts-policy", "Facts policy")), Map.of(item.id(), item),
                Map.of("facts-profile", new AuthorisationProfile("facts-profile", "Facts profile",
                        List.of(item.id()), List.of())), Map.of("facts-role", new Role("facts-role", "Facts Role",
                        List.of(), List.of("facts-profile"))));
    }

    private record FactPdpResult(ReasonCode validationReason,
                                 net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision decision) {
    }

    private static AuthorisationRequestItem item(Topic concept, Topic function, InformationUnitReference reference,
                                                 List<Topic> requirements, Instant at, String location) {
        return new AuthorisationRequestItem(concept, requirements, reference, function, at, location);
    }
}