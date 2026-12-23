/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.vocabulary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/** Proves generated and direct request paths retain explicit missing, invalid and unsupported outcomes. */
class DictionaryRequestPlanTest {
    private static final Instant AT = Instant.parse("2026-12-07T10:00:00Z");
    private static final String LOCATION = "dictionary-host";

    @TestFactory
    Stream<DynamicTest> generatedAndDirectFactFailureVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-VOCAB-0003.04 Generated and direct requests use missing facts",
                        () -> assertSameNonPermit(FactsStatus.UNAVAILABLE, DecisionOutcome.INDETERMINATE)),
                DynamicTest.dynamicTest("THEMIS-VOCAB-0003.05 Generated and direct requests use invalid facts",
                        () -> assertSameNonPermit(FactsStatus.INVALID, DecisionOutcome.INDETERMINATE)),
                DynamicTest.dynamicTest("THEMIS-VOCAB-0003.06 Direct request is outside supported Foundation scope",
                        DictionaryRequestPlanTest::directUnsupportedRequestIsNotRegistered));
    }

    @TestFactory
    Stream<DynamicTest> actualReleaseDictionaryVectors() {
        PolicyRepositoryContent releaseContent = content();
        PolicyRepositoryContent splitContent = splitConcernContent(releaseContent);
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-VOCAB-0004.01 A different eligible Role is unselected", () -> {
                    assertEquals(DecisionOutcome.PERMIT, releaseDecision(releaseContent, "role.patient-reader",
                            AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT, FactsStatus.VERIFIED));
                    assertEquals(DecisionOutcome.DENY, releaseDecision(releaseContent, "role.themis-operator",
                            AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT, FactsStatus.VERIFIED));
                }),
                DynamicTest.dynamicTest("THEMIS-VOCAB-0004.02 Only a split match exists", () ->
                        assertEquals(DecisionOutcome.DENY, releaseDecision(splitContent, "role.patient-reader",
                                AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT, FactsStatus.VERIFIED))),
                DynamicTest.dynamicTest("THEMIS-VOCAB-0004.03 Requirement label has the wrong version", () -> {
                    Topic wrongVersion = Topic.fromCanonicalNameWithVersion("Security:1=Confidential");
                    assertEquals(DecisionOutcome.DENY, releaseDecision(releaseContent, "role.patient-reader",
                            wrongVersion, FactsStatus.VERIFIED));
                }),
                DynamicTest.dynamicTest("THEMIS-VOCAB-0004.04 Required facts are unavailable", () ->
                        assertEquals(DecisionOutcome.INDETERMINATE,
                                releaseDecision(releaseContent, "role.patient-reader",
                                        AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT, FactsStatus.UNAVAILABLE))));
    }

    private static void assertSameNonPermit(FactsStatus sourceStatus, DecisionOutcome expectedOutcome) {
        PolicyRepositoryContent content = content();
        Topic concept = AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic function = AuthorisationDictionary.ACCESS_FUNCTION;
        Topic requirement = AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT;
        InformationUnitReference reference = new InformationUnitReference(concept,
                UUID.fromString("f27f9c9b-e6f6-4d3e-83df-42c160f0b2d8"), 5);
        UUID requestId = UUID.fromString("c27f9c9b-e6f6-4d3e-83df-42c160f0b2d8");
        List<Topic> labels = List.of(requirement);
        AuthorisationRequest generated = AuthorisationDictionary.patientInformationAccess(
                requestId, reference, labels, AT, LOCATION);
        AuthorisationRequest direct = new AuthorisationRequest(requestId, "patient.access.check", List.of(
                new AuthorisationRequestItem(concept, labels, reference, function, AT, LOCATION)));
        var validator = validator(sourceStatus, concept, function, AT, LOCATION, reference, labels);
        var adjudicator = adjudicator(validator, content, AT);
        RepositoryRevision revision = revision(content);

        GroupedAuthorisationDecision generatedDecision = adjudicator.adjudicate(content, revision,
                "role.patient-reader", generated);
        GroupedAuthorisationDecision directDecision = adjudicator.adjudicate(content, revision,
                "role.patient-reader", direct);
        assertEquals(expectedOutcome, generatedDecision.outcome());
        assertEquals(generatedDecision.outcome(), directDecision.outcome());
        assertEquals(generatedDecision.reason(), directDecision.reason());
        assertFalse(generatedDecision.permits());
    }

    private static void directUnsupportedRequestIsNotRegistered() {
        PolicyRepositoryContent content = content();
        Topic concept = AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic function = AuthorisationDictionary.ACCESS_FUNCTION;
        Topic requirement = AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT;
        InformationUnitReference reference = new InformationUnitReference(concept, UUID.randomUUID(), 5);
        AuthorisationRequest unsupported = new AuthorisationRequest(UUID.randomUUID(), "caller.invented.operation",
                List.of(new AuthorisationRequestItem(concept, List.of(requirement), reference,
                        function, AT, LOCATION)));
        var validator = validator(FactsStatus.VERIFIED, concept, function, AT, LOCATION, reference, List.of(requirement));
        GroupedAuthorisationDecision decision = adjudicator(validator, content, AT).adjudicate(content,
                revision(content), "role.patient-reader", unsupported);

        assertEquals(DecisionOutcome.NOT_REGISTERED, decision.outcome());
        assertFalse(decision.permits());
    }

    private static RequestValidator validator(FactsStatus sourceStatus, Topic expectedConcept, Topic expectedFunction,
                                               Instant expectedAt, String expectedLocation,
                                               InformationUnitReference expectedReference,
                                               List<Topic> expectedLabels) {
        var contexts = new InMemoryAuthorisationContextRegistry();
        contexts.register(new AuthorisationContext("patient.access.check", expectedConcept, expectedFunction));
        var requestFacts = new RegisteredRequestContextFactsProvider(contexts,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED,
                        expectedConcept, expectedFunction, expectedAt, expectedLocation));
        return new RequestValidator(reference -> sourceStatus == FactsStatus.VERIFIED
                ? new InformationUnitFacts(FactsStatus.VERIFIED, expectedReference, expectedLabels)
                : new InformationUnitFacts(sourceStatus, null, List.of()), requestFacts);
    }

    private static PolicyAdjudicator adjudicator(RequestValidator requestValidator,
                                                 PolicyRepositoryContent content, Instant at) {
        PolicyValidator policies = new PolicyValidator();
        return new PolicyAdjudicator(policies, new RoleCompositionResolver(policies), requestValidator,
                new CompleteItemAdjudicator(), Clock.fixed(at, ZoneOffset.UTC));
    }

    private static PolicyRepositoryContent content() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        return new AuthorisationDictionaryGenerator(json, new PolicyRepositoryCodec(json), new PolicyValidator())
                .loadDefaultPolicyRepository();
    }

    private static RepositoryRevision revision(PolicyRepositoryContent content) {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyRepositoryCodec codec = new PolicyRepositoryCodec(json);
        return new RepositoryRevision(1, codec.sha256(content));
    }

    private static DecisionOutcome releaseDecision(PolicyRepositoryContent content, String roleId,
                                                   Topic trustedRequirement, FactsStatus sourceStatus) {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyRepositoryCodec codec = new PolicyRepositoryCodec(json);
        Topic concept = AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic function = AuthorisationDictionary.ACCESS_FUNCTION;
        InformationUnitReference reference = new InformationUnitReference(concept,
                UUID.fromString("d162b1e6-0153-4f66-9e03-e9f6b223fe2a"), 9);
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext(AuthorisationDictionary.PATIENT_ACCESS_CONTEXT_ID,
                concept, function));
        var hostFacts = new RegisteredRequestContextFactsProvider(registry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED,
                        concept, function, AT, LOCATION));
        RequestValidator facts = new RequestValidator(iu -> sourceStatus == FactsStatus.VERIFIED
                ? new InformationUnitFacts(FactsStatus.VERIFIED, reference, List.of(trustedRequirement))
                : new InformationUnitFacts(sourceStatus, null, List.of()), hostFacts);
        PolicyValidator policies = new PolicyValidator();
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(policies, new RoleCompositionResolver(policies), facts,
                new CompleteItemAdjudicator(), Clock.fixed(AT, ZoneOffset.UTC));
        AuthorisationRequest request = AuthorisationDictionary.patientInformationAccess(UUID.randomUUID(), reference,
                List.of(trustedRequirement), AT, LOCATION);
        return adjudicator.adjudicate(content, new RepositoryRevision(1, codec.sha256(content)), roleId,
                request).outcome();
    }

    private static PolicyRepositoryContent splitConcernContent(PolicyRepositoryContent source) {
        AuthorisationProfileItem original = source.profileItems().get("item.patient-access");
        List<TopicMask> confidential = List.of(TopicMask.fromCanonicalExpression(
                AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT.getCanonicalNameWithVersion(), false));
        AuthorisationConcern informationOnly = new AuthorisationConcern(List.of(TopicMask.fromCanonicalExpression(
                AuthorisationDictionary.PATIENT_RECORD_CONCEPT.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression("Function=CHANGE", false)),
                TemporalBoundary.universal(), LocationBoundary.universal(), confidential);
        AuthorisationConcern functionOnly = new AuthorisationConcern(List.of(TopicMask.fromCanonicalExpression(
                "System:1=Harmonia.Resource:1=Observation", false)),
                List.of(TopicMask.fromCanonicalExpression(AuthorisationDictionary.ACCESS_FUNCTION
                        .getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal(), confidential);
        AuthorisationProfileItem splitItem = new AuthorisationProfileItem(original.id(), original.name(),
                List.of(informationOnly, functionOnly), original.grantedPrivileges(),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        Map<String, AuthorisationProfileItem> items = new java.util.HashMap<>(source.profileItems());
        items.put(splitItem.id(), splitItem);
        return new PolicyRepositoryContent(source.softwareRelease(), source.policies(), items,
                source.profiles(), source.roles());
    }
}