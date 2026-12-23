/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite.authority;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import net.fhirfactory.harmonia.themis.api.authorisation.OperationNotPermittedException;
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
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** Exercises host checkpoints against the real Satellite local authoriser, exact fact binding and effect guard. */
class RepresentativeGovernedHostTest {
    @Test
    @DisplayName("THEMIS-HOST-0002.01 The registered real host path permits once")
    void permittedHostEffectRunsExactlyOnce() throws Exception {
        SatelliteAuthorityStateTest.TestContext context = operationalContext(FactsStatus.VERIFIED);
        RepresentativeGovernedHost host = new RepresentativeGovernedHost(hostAuthoriser(context, FactsStatus.VERIFIED));

        GroupedAuthorisationDecision result = host.execute(context.passport(), request("patient.read", TestTopics.READ));

        assertEquals(DecisionOutcome.PERMIT, result.outcome());
        assertEquals(1, host.sideEffectCount());
    }

    @Test
    @DisplayName("THEMIS-AUTHZ-0006.01 Unsupported nested blocking policy cannot reach a host effect")
    void unsupportedNestedCompositionBlocksTheRealHostGuard() throws Exception {
        PolicyRepositoryContent unsupported = unsupportedBlockingContent();
        PolicyValidator validator = new PolicyValidator();
        InMemoryAuthorisationContextRegistry contexts = new InMemoryAuthorisationContextRegistry();
        contexts.register(new AuthorisationContext("patient.read", TestTopics.CONCEPT, TestTopics.READ));
        var contextFacts = new RegisteredRequestContextFactsProvider(contexts,
                (contextId, item) -> new RequestContextFacts(FactsStatus.VERIFIED, TestTopics.CONCEPT,
                        TestTopics.READ, SatelliteAuthorityStateTest.START, "satellite-location"));
        InformationUnitReference reference = new InformationUnitReference(TestTopics.CONCEPT,
                UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 4);
        RequestValidator facts = new RequestValidator(target -> new InformationUnitFacts(FactsStatus.VERIFIED,
                reference, List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT)), contextFacts);
        PolicyAdjudicator pdp = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator), facts,
                new CompleteItemAdjudicator(), java.time.Clock.fixed(SatelliteAuthorityStateTest.START,
                        java.time.ZoneOffset.UTC));
        AuthorisationRequest request = request("patient.read", TestTopics.READ);
        GroupedAuthorisationDecision decision = pdp.adjudicate(unsupported,
                new RepositoryRevision(1, "f".repeat(64)), "patient-role", request);
        RepresentativeGovernedHost host = new RepresentativeGovernedHost(
                operationalContext(FactsStatus.VERIFIED).localAuthoriser());

        assertEquals(DecisionOutcome.UNSUPPORTED_POLICY, decision.outcome());
        assertEquals(ReasonCode.UNSUPPORTED_BLOCKING_STRATEGY, decision.reason());
        assertThrows(OperationNotPermittedException.class, () -> host.executeDecision(decision));
        assertEquals(0, host.sideEffectCount());
    }

    @TestFactory
    Stream<DynamicTest> deniedHostPathsStopBeforeEffect() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-HOST-0002.02 The registered check denies", () ->
                        assertDenied(request("patient.read", TestTopics.CHANGE),
                                FactsStatus.VERIFIED)),
                DynamicTest.dynamicTest("THEMIS-HOST-0002.03 The check is unregistered", () ->
                        assertDenied(request("unregistered.check", TestTopics.READ),
                                FactsStatus.VERIFIED)),
                DynamicTest.dynamicTest("THEMIS-HOST-0002.04 A mixed group fails", () -> {
                    SatelliteAuthorityStateTest.TestContext context = operationalContext(FactsStatus.VERIFIED);
                    AuthorisationRequest mixed = new AuthorisationRequest(UUID.randomUUID(), "patient.read",
                            List.of(request("patient.read", TestTopics.READ).items().getFirst(),
                                    request("patient.read", TestTopics.CHANGE).items().getFirst()));
                    assertDenied(context, mixed, FactsStatus.VERIFIED);
                }),
                DynamicTest.dynamicTest("THEMIS-HOST-0002.05 Required facts are unsupported", () ->
                        assertDenied(request("patient.read", TestTopics.READ),
                                FactsStatus.UNAVAILABLE)),
                DynamicTest.dynamicTest("THEMIS-HOST-0002.06 Required facts are invalid", () ->
                        assertDenied(request("patient.read", TestTopics.READ),
                                FactsStatus.INVALID)),
                DynamicTest.dynamicTest("THEMIS-HOST-0002.07 Local authority is lost", () -> {
                    SatelliteAuthorityStateTest.TestContext context = operationalContext(FactsStatus.VERIFIED);
                    RepresentativeGovernedHost host = new RepresentativeGovernedHost(
                            hostAuthoriser(context, FactsStatus.VERIFIED));
                    context.state.block();
                    AuthorisationRequest request = request("patient.read", TestTopics.READ);
                    GroupedAuthorisationDecision decision = hostAuthoriser(context, FactsStatus.VERIFIED)
                            .authorise(context.passport(), request);
                    assertFalse(decision.permits());
                    assertThrows(OperationNotPermittedException.class, () -> host.execute(context.passport(), request));
                    assertEquals(0, host.sideEffectCount());
                }));
    }

    private static void assertDenied(AuthorisationRequest request, FactsStatus factStatus) {
        SatelliteAuthorityStateTest.TestContext context = operationalContext(factStatus);
        assertDenied(context, request, factStatus);
    }

    private static void assertDenied(SatelliteAuthorityStateTest.TestContext context,
                                     AuthorisationRequest request, FactsStatus factStatus) {
        RepresentativeGovernedHost host = new RepresentativeGovernedHost(hostAuthoriser(context, factStatus));
        GroupedAuthorisationDecision decision = hostAuthoriser(context, factStatus)
                .authorise(context.passport(), request);
        assertFalse(decision.permits());
        assertThrows(OperationNotPermittedException.class, () -> host.execute(context.passport(), request));
        assertEquals(0, host.sideEffectCount());
    }

    private static SatelliteAuthorityStateTest.TestContext operationalContext(FactsStatus factStatus) {
        SatelliteAuthorityStateTest.TestContext context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        if (factStatus != FactsStatus.VERIFIED) {
            return context;
        }
        return context;
    }

    private static PolicyRepositoryContent unsupportedBlockingContent() {
        AuthorisationConcern broadConcern = new AuthorisationConcern(List.of(TopicMask.all()),
                List.of(TopicMask.all()), TemporalBoundary.universal(), LocationBoundary.universal(),
                List.of(TopicMask.all()));
        AuthorisationPrivilege broadPrivilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                List.of(TopicMask.all()), TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem grant = new AuthorisationProfileItem("grant", "Additive grant",
                List.of(broadConcern), List.of(broadPrivilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        AuthorisationProfileItem blocker = new AuthorisationProfileItem("blocker", "Unsupported nested blocker",
                List.of(broadConcern), List.of(broadPrivilege),
                AuthorisationProfileItemAdjudicationStrategy.SCOPED_PRIVILEGE_BLOCKING);
        return new PolicyRepositoryContent("software-0.0.0", Map.of("policy",
                new NamedPolicy("policy", "Policy")), Map.of("grant", grant, "blocker", blocker),
                Map.of("root", new AuthorisationProfile("root", "Root", List.of("grant"), List.of("nested")),
                        "nested", new AuthorisationProfile("nested", "Nested", List.of("blocker"), List.of())),
                Map.of("patient-role", new Role("patient-role", "Patient Role", List.of(), List.of("root"))));
    }

    private static SatelliteLocalAuthoriser hostAuthoriser(SatelliteAuthorityStateTest.TestContext context,
                                                           FactsStatus factStatus) {
        InformationUnitReference exactReference = new InformationUnitReference(TestTopics.CONCEPT,
                UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 4);
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext("patient.read", TestTopics.CONCEPT, TestTopics.READ));
        RegisteredRequestContextFactsProvider contexts = new RegisteredRequestContextFactsProvider(registry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, TestTopics.CONCEPT,
                        TestTopics.READ, SatelliteAuthorityStateTest.START, "satellite-location"));
        RequestValidator facts = new RequestValidator(reference -> factStatus == FactsStatus.VERIFIED
                && reference.equals(exactReference)
                ? new InformationUnitFacts(FactsStatus.VERIFIED, exactReference,
                        List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT))
                : new InformationUnitFacts(factStatus, null, List.of()), contexts);
        PolicyValidator validator = new PolicyValidator();
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                facts, new CompleteItemAdjudicator(), context.clock);
        var passportVerifier = new net.fhirfactory.harmonia.themis.core.passport.PassportVerifier(
                () -> context.trustAnchors, context.passportCodec, context.signatures, context.state, context.clock);
        return new SatelliteLocalAuthoriser(context.state, passportVerifier, adjudicator, context.clock);
    }

    private static AuthorisationRequest request(String contextId, Topic function) {
        InformationUnitReference reference = new InformationUnitReference(TestTopics.CONCEPT,
                UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 4);
        return new AuthorisationRequest(UUID.randomUUID(), contextId, List.of(new AuthorisationRequestItem(
                TestTopics.CONCEPT, List.of(AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT), reference,
                function, SatelliteAuthorityStateTest.START, "satellite-location")));
    }

    private static final class TestTopics {
        private static final Topic CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Patient");
        private static final Topic READ = Topic.fromCanonicalName("Function=READ");
        private static final Topic CHANGE = Topic.fromCanonicalName("Function=CHANGE");
    }
}