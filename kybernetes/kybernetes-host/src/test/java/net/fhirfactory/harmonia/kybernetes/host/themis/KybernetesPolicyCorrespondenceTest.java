/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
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
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Demonstrates the correspondence between the four Kybernetes information types, the 14 accepted operation
 * contexts, the governed Themis function vocabulary and the existing Themis policy model (Solution Architect
 * condition on the information-type separation).
 *
 * <p>The policy below is the reference Kybernetes policy fragment documented in {@code kybernetes/README.md}. Every
 * privilege names exactly one Kybernetes information concept and exactly the governed Themis function(s) its
 * contexts require; there are no wildcard concept or function masks. The real Themis {@link PolicyValidator},
 * {@link RoleCompositionResolver}, {@link RequestValidator} and {@link PolicyAdjudicator} then decide all 14 contexts
 * for each Role, in the same manner as Themis's own {@code VocabularyPlanTest}.</p>
 */
class KybernetesPolicyCorrespondenceTest {
    private static final Instant AT = Instant.parse("2026-12-14T08:00:00Z");
    private static final Clock CLOCK = Clock.fixed(AT, ZoneOffset.UTC);
    static final String ROLE_AGENT = "role.kybernetes-agent";
    static final String ROLE_CONTROL = "role.kybernetes-control-operator";
    static final String ROLE_TARGET = "role.kybernetes-target-administrator";
    static final String ROLE_OBSERVER = "role.kybernetes-observer";

    private final InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
    private final KybernetesOperationCatalogue catalogue = new KybernetesOperationCatalogue(registry);

    @Test
    @DisplayName("14 contexts map to four Kybernetes concepts and only the governed Themis ACCESS/CHANGE/FORWARD functions")
    void contextsCorrespondToConceptsAndGovernedFunctions() {
        Map<KybernetesOperation, String> expected = new EnumMap<>(KybernetesOperation.class);
        expected.put(KybernetesOperation.TARGET_READ, "KybernetesOperationalTarget/ACCESS");
        expected.put(KybernetesOperation.TARGET_ACTIVATE, "KybernetesOperationalTarget/CHANGE");
        expected.put(KybernetesOperation.TARGET_ROLLBACK, "KybernetesOperationalTarget/CHANGE");
        expected.put(KybernetesOperation.AGENT_REGISTER, "KybernetesAgentParticipation/CHANGE");
        expected.put(KybernetesOperation.AGENT_DEREGISTER, "KybernetesAgentParticipation/CHANGE");
        expected.put(KybernetesOperation.AGENT_HEARTBEAT, "KybernetesAgentParticipation/CHANGE");
        expected.put(KybernetesOperation.AGENT_OBSERVATION, "KybernetesAgentParticipation/CHANGE");
        expected.put(KybernetesOperation.AGENT_STATE_READ, "KybernetesAgentParticipation/ACCESS");
        expected.put(KybernetesOperation.THEMIS_INTEGRITY_REPORT, "KybernetesOperationalState/FORWARD");
        expected.put(KybernetesOperation.SYSTEM_HALT_REPORT, "KybernetesOperationalState/CHANGE");
        expected.put(KybernetesOperation.GLOBAL_HOLD, "KybernetesGlobalControl/CHANGE");
        expected.put(KybernetesOperation.GLOBAL_RECOVERY, "KybernetesGlobalControl/CHANGE");
        expected.put(KybernetesOperation.SYSTEM_STATE_READ, "KybernetesOperationalState/ACCESS");
        expected.put(KybernetesOperation.METRICS_READ, "KybernetesOperationalState/ACCESS");
        assertEquals(14, expected.size());
        assertEquals(EnumSet.allOf(KybernetesOperation.class), expected.keySet());

        for (KybernetesOperation operation : KybernetesOperation.values()) {
            AuthorisationRequest request = catalogue.request(operation, AT);
            AuthorisationContext context = registry.find(request.authorisationContextId()).orElseThrow();
            assertFalse(context.informationUnitRequired(), "Kybernetes contexts are IU-less: " + operation);
            String function = context.expectedFunction().equals(AuthorisationDictionary.ACCESS_FUNCTION) ? "ACCESS"
                    : context.expectedFunction().equals(AuthorisationDictionary.CHANGE_FUNCTION) ? "CHANGE"
                    : context.expectedFunction().equals(AuthorisationDictionary.FORWARD_FUNCTION) ? "FORWARD" : "OTHER";
            String concept = context.expectedConcept().getCanonicalNameWithVersion();
            assertEquals(expected.get(operation), concept.substring(concept.lastIndexOf('=') + 1) + "/" + function,
                    "context correspondence for " + operation);
        }
    }

    @Test
    @DisplayName("Reference policy is valid, wildcard-free, and each privilege class is independently authorisable")
    void referencePolicyAuthorisesExactlyTheIntendedPrivilegeClasses() {
        PolicyRepositoryContent content = referencePolicy(catalogue);
        PolicyValidator validator = new PolicyValidator();
        assertTrue(validator.validate(content).valid(), "reference Kybernetes policy validates under Themis rules");
        for (AuthorisationProfileItem item : content.profileItems().values()) {
            for (AuthorisationPrivilege privilege : item.grantedPrivileges()) {
                assertEquals(1, privilege.informationEnvelope().size(), "one concept per privilege: " + item.id());
                assertFalse(privilege.informationEnvelope().contains(TopicMask.all()), "no concept wildcard");
                assertFalse(privilege.functionEnvelope().contains(TopicMask.all()), "no function wildcard");
            }
        }

        RegisteredRequestContextFactsProvider facts = new RegisteredRequestContextFactsProvider(registry,
                new KybernetesHostRequestFacts(CLOCK, Duration.ofSeconds(30)));
        RequestValidator requests = new RequestValidator(
                reference -> new InformationUnitFacts(FactsStatus.UNAVAILABLE, reference, List.of()), facts);
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                requests, new CompleteItemAdjudicator(), CLOCK);
        RepositoryRevision revision = new RepositoryRevision(1,
                new PolicyRepositoryCodec(new CanonicalJsonCodec()).sha256(content));

        Map<KybernetesOperation, Set<String>> authorised = new EnumMap<>(KybernetesOperation.class);
        authorised.put(KybernetesOperation.TARGET_READ, Set.of(ROLE_TARGET));
        authorised.put(KybernetesOperation.TARGET_ACTIVATE, Set.of(ROLE_TARGET));
        authorised.put(KybernetesOperation.TARGET_ROLLBACK, Set.of(ROLE_TARGET));
        authorised.put(KybernetesOperation.AGENT_REGISTER, Set.of(ROLE_AGENT));
        authorised.put(KybernetesOperation.AGENT_DEREGISTER, Set.of(ROLE_AGENT));
        authorised.put(KybernetesOperation.AGENT_HEARTBEAT, Set.of(ROLE_AGENT));
        authorised.put(KybernetesOperation.AGENT_OBSERVATION, Set.of(ROLE_AGENT));
        authorised.put(KybernetesOperation.AGENT_STATE_READ, Set.of(ROLE_AGENT));
        authorised.put(KybernetesOperation.SYSTEM_HALT_REPORT, Set.of());
        authorised.put(KybernetesOperation.GLOBAL_HOLD, Set.of(ROLE_CONTROL));
        authorised.put(KybernetesOperation.GLOBAL_RECOVERY, Set.of(ROLE_CONTROL));
        authorised.put(KybernetesOperation.SYSTEM_STATE_READ, Set.of(ROLE_CONTROL, ROLE_TARGET, ROLE_OBSERVER));
        authorised.put(KybernetesOperation.METRICS_READ, Set.of(ROLE_CONTROL, ROLE_TARGET, ROLE_OBSERVER));

        for (KybernetesOperation operation : KybernetesOperation.values()) {
            AuthorisationRequest request = catalogue.request(operation, AT);
            if (operation == KybernetesOperation.THEMIS_INTEGRITY_REPORT) {
                // A constructed request has no trusted invocation, even with an otherwise valid role.
                assertFalse(requests.validate(request).valid());
                continue;
            }
            assertTrue(requests.validate(request).valid(), "registered context validates: " + operation);
            for (String role : List.of(ROLE_AGENT, ROLE_CONTROL, ROLE_TARGET, ROLE_OBSERVER)) {
                DecisionOutcome expected = authorised.get(operation).contains(role)
                        ? DecisionOutcome.PERMIT : DecisionOutcome.DENY;
                assertEquals(expected, adjudicator.adjudicate(content, revision, role, request).outcome(),
                        role + " decision for " + operation);
            }
        }
    }

    /**
     * Reference Kybernetes policy fragment: four profile items, one per information type, each granting exactly the
     * governed functions that type's contexts use. Roles compose items; no item spans two information types.
     */
    static PolicyRepositoryContent referencePolicy(KybernetesOperationCatalogue catalogue) {
        TopicMask access = mask(AuthorisationDictionary.ACCESS_FUNCTION);
        TopicMask change = mask(AuthorisationDictionary.CHANGE_FUNCTION);
        Map<String, AuthorisationProfileItem> items = new LinkedHashMap<>();
        put(items, item("item.kybernetes-agent-participation",
                catalogue.concept(KybernetesOperation.AGENT_HEARTBEAT), List.of(access, change)));
        put(items, item("item.kybernetes-global-control",
                catalogue.concept(KybernetesOperation.GLOBAL_HOLD), List.of(change)));
        put(items, item("item.kybernetes-target-administration",
                catalogue.concept(KybernetesOperation.TARGET_ACTIVATE), List.of(access, change)));
        put(items, item("item.kybernetes-state-read",
                catalogue.concept(KybernetesOperation.SYSTEM_STATE_READ), List.of(access)));
        Map<String, AuthorisationProfile> profiles = new LinkedHashMap<>();
        profiles.put("profile.kybernetes-agent", new AuthorisationProfile("profile.kybernetes-agent",
                "Kybernetes Agent participation", List.of("item.kybernetes-agent-participation"), List.of()));
        profiles.put("profile.kybernetes-control", new AuthorisationProfile("profile.kybernetes-control",
                "Kybernetes global control", List.of("item.kybernetes-global-control", "item.kybernetes-state-read"),
                List.of()));
        profiles.put("profile.kybernetes-target", new AuthorisationProfile("profile.kybernetes-target",
                "Kybernetes target administration",
                List.of("item.kybernetes-target-administration", "item.kybernetes-state-read"), List.of()));
        profiles.put("profile.kybernetes-observer", new AuthorisationProfile("profile.kybernetes-observer",
                "Kybernetes operational state read", List.of("item.kybernetes-state-read"), List.of()));
        Map<String, Role> roles = new LinkedHashMap<>();
        roles.put(ROLE_AGENT, new Role(ROLE_AGENT, "Kybernetes Agent", List.of(), List.of("profile.kybernetes-agent")));
        roles.put(ROLE_CONTROL, new Role(ROLE_CONTROL, "Kybernetes control operator", List.of(),
                List.of("profile.kybernetes-control")));
        roles.put(ROLE_TARGET, new Role(ROLE_TARGET, "Kybernetes target administrator", List.of(),
                List.of("profile.kybernetes-target")));
        roles.put(ROLE_OBSERVER, new Role(ROLE_OBSERVER, "Kybernetes observer", List.of(),
                List.of("profile.kybernetes-observer")));
        return new PolicyRepositoryContent("software-0.0.3", Map.of("policy.kybernetes-control-plane",
                new NamedPolicy("policy.kybernetes-control-plane", "Kybernetes control plane operations")),
                items, profiles, roles, Map.of());
    }

    @Test
    @DisplayName("DR-8.1 Registered contexts are identical to the release-governed Themis vocabulary and divergence fails closed")
    void registeredContextsCorrespondExactlyToTheGovernedVocabulary() {
        InfrastructureOperationCatalogue governed = GovernedKybernetesVocabulary.governedCatalogue();
        GovernedKybernetesVocabulary.verify(catalogue, governed);
        assertEquals(AuthorisationDictionary.SOFTWARE_RELEASE, "software-0.0.3");
        Map<String, String> expectedConceptCodes = Map.of(
                "kybernetesAgentParticipation", "KybernetesAgentParticipation",
                "kybernetesGlobalControl", "KybernetesGlobalControl",
                "kybernetesOperationalTarget", "KybernetesOperationalTarget",
                "kybernetesOperationalState", "KybernetesOperationalState");
        long governedKybernetes = governed.definitions().values().stream()
                .filter(definition -> definition.contextId().startsWith("kybernetes.")).count();
        assertEquals(14, governedKybernetes);
        for (KybernetesOperation operation : KybernetesOperation.values()) {
            InfrastructureOperationCatalogue.Definition definition =
                    governed.findByContextId(catalogue.context(operation).id()).orElseThrow();
            assertTrue(expectedConceptCodes.values().stream().anyMatch(code ->
                    definition.concept().getCanonicalNameWithVersion().endsWith("=" + code)));
            assertTrue(definition.function().equals(AuthorisationDictionary.ACCESS_FUNCTION)
                    || definition.function().equals(AuthorisationDictionary.CHANGE_FUNCTION)
                    || definition.function().equals(AuthorisationDictionary.FORWARD_FUNCTION));
            assertFalse(definition.informationUnitRequired());
        }
        // Inert SYSTEM_HALT_REPORT keeps OperationalState + CHANGE, which the reference policy never grants.
        InfrastructureOperationCatalogue.Definition inert = governed.findByContextId(
                catalogue.context(KybernetesOperation.SYSTEM_HALT_REPORT).id()).orElseThrow();
        assertEquals(catalogue.concept(KybernetesOperation.SYSTEM_STATE_READ), inert.concept());
        assertEquals(AuthorisationDictionary.CHANGE_FUNCTION, inert.function());

        // A governed definition whose function differs is rejected.
        Map<String, InfrastructureOperationCatalogue.Definition> changedFunction =
                new java.util.HashMap<>(governed.definitions());
        InfrastructureOperationCatalogue.Definition read = changedFunction.get("kybernetesSystemStateRead");
        changedFunction.put(read.id(), new InfrastructureOperationCatalogue.Definition(read.id(), read.contextId(),
                read.concept(), AuthorisationDictionary.CHANGE_FUNCTION, false, read.source()));
        assertThrows(IllegalStateException.class,
                () -> GovernedKybernetesVocabulary.verify(catalogue, changedFunction));
        // A governed definition bound to another Kybernetes concept is rejected.
        Map<String, InfrastructureOperationCatalogue.Definition> changedConcept =
                new java.util.HashMap<>(governed.definitions());
        InfrastructureOperationCatalogue.Definition hold = changedConcept.get("kybernetesGlobalHold");
        changedConcept.put(hold.id(), new InfrastructureOperationCatalogue.Definition(hold.id(), hold.contextId(),
                catalogue.concept(KybernetesOperation.AGENT_HEARTBEAT), hold.function(), false, hold.source()));
        assertThrows(IllegalStateException.class,
                () -> GovernedKybernetesVocabulary.verify(catalogue, changedConcept));
        // A missing governed context and an extra ungoverned Kybernetes context are both rejected.
        Map<String, InfrastructureOperationCatalogue.Definition> missing =
                new java.util.HashMap<>(governed.definitions());
        missing.remove("kybernetesMetricsRead");
        assertThrows(IllegalStateException.class, () -> GovernedKybernetesVocabulary.verify(catalogue, missing));
        Map<String, InfrastructureOperationCatalogue.Definition> extra =
                new java.util.HashMap<>(governed.definitions());
        extra.put("kybernetesUnreviewed", new InfrastructureOperationCatalogue.Definition("kybernetesUnreviewed",
                "kybernetes.unreviewed", read.concept(), read.function(), false, "test"));
        assertThrows(IllegalStateException.class, () -> GovernedKybernetesVocabulary.verify(catalogue, extra));
    }

    private static void put(Map<String, AuthorisationProfileItem> items, AuthorisationProfileItem item) {
        items.put(item.id(), item);
    }

    private static AuthorisationProfileItem item(String id, Topic concept, List<TopicMask> functions) {
        List<TopicMask> concepts = List.of(mask(concept));
        AuthorisationConcern concern = new AuthorisationConcern(concepts, functions, TemporalBoundary.universal(),
                LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(concepts, functions,
                TemporalBoundary.universal(), LocationBoundary.universal());
        return new AuthorisationProfileItem(id, id, List.of(concern), List.of(privilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    private static TopicMask mask(Topic topic) {
        return TopicMask.fromCanonicalExpression(topic.getCanonicalNameWithVersion(), false);
    }
}
