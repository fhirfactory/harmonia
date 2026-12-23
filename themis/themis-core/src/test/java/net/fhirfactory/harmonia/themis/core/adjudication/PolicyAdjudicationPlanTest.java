/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication;

import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.ACCESS;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.CHANGE;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.DECISION_TIME;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.IU_CONCEPT;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.IU_REQUIREMENT;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.ACCESS_MASK;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.concern;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.mask;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.reference;
import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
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
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationIssue;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** Executes independently identified Themis policy, composition and grouped-adjudication vectors. */
class PolicyAdjudicationPlanTest {
    private static final Topic OTHER_CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Observation");
    private static final Topic RESTRICTED = Topic.fromCanonicalNameWithVersion("Security:2=Restricted");
    private static final TopicMask CHANGE_MASK = TopicMask.fromCanonicalExpression("Function=CHANGE", false);
    private static final InformationUnitReference REFERENCE_A = new InformationUnitReference(IU_CONCEPT,
            UUID.fromString("aaaaaaa1-aaaa-4aaa-8aaa-aaaaaaaaaaa1"), 1);
    private static final InformationUnitReference REFERENCE_B = new InformationUnitReference(OTHER_CONCEPT,
            UUID.fromString("bbbbbbb2-bbbb-4bbb-8bbb-bbbbbbbbbbb2"), 1);
    private static final InformationUnitReference REFERENCE_RESTRICTED = new InformationUnitReference(IU_CONCEPT,
            UUID.fromString("ccccccc3-cccc-4ccc-8ccc-ccccccccccc3"), 1);
    private static final InformationUnitReference REFERENCE_INVALID = new InformationUnitReference(IU_CONCEPT,
            UUID.fromString("ddddddd4-dddd-4ddd-8ddd-ddddddddddd4"), 1);
    private static final InformationUnitReference REFERENCE_UNAVAILABLE = new InformationUnitReference(IU_CONCEPT,
            UUID.fromString("eeeeeee5-eeee-4eee-8eee-eeeeeeeeeee5"), 1);

    /** Selected Role provenance is resolved without borrowing another eligible Role's grant. */
    @Test
    @DisplayName("THEMIS-AUTHZ-0001 Selected Role and composition")
    void selectedRoleCompositionIsAuthoritative() {
        new ThemisPolicyCoreTest().selectedRoleCannotBorrowAnotherAvailableRolesGrant();
    }

    /** Cycle, missing profile/item and illegal nested Role defects are reported independently. */
    @TestFactory
    Stream<DynamicTest> policyGraphValidationVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0002.01 Profile composition contains a cycle",
                        () -> assertIssue(cyclicGraph(), PolicyValidationIssue.Code.PROFILE_CYCLE)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0002.02 Referenced ordinary profile is missing",
                        () -> assertIssue(missingProfile(), PolicyValidationIssue.Code.MISSING_REFERENCE)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0002.03 Referenced item is missing",
                        () -> assertIssue(missingItem(), PolicyValidationIssue.Code.MISSING_REFERENCE)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0002.04 A Role contains another Role",
                        () -> assertIssue(roleContainsRole(), PolicyValidationIssue.Code.ROLE_CONTAINMENT)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0002.05 An ordinary profile contains a Role",
                        () -> assertIssue(profileContainsRole(), PolicyValidationIssue.Code.ROLE_CONTAINMENT)));
    }

    /** Complete concern and privilege matching uses each independently varied selector dimension. */
    @TestFactory
    Stream<DynamicTest> completeConcernAndPrivilegeVectors() {
        AuthorisationRequestItem twoLabels = request(ACCESS, List.of(IU_REQUIREMENT, RESTRICTED));
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0003.01 A later information alternative matches",
                        () -> assertPermit(item(List.of(completeConcern(
                                List.of(mask(OTHER_CONCEPT.getCanonicalNameWithVersion()), mask(IU_CONCEPT.getCanonicalNameWithVersion())),
                                List.of(ACCESS_MASK), List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion()),
                                        mask(RESTRICTED.getCanonicalNameWithVersion())))),
                                List.of(privilege(List.of(TopicMask.all()), List.of(ACCESS_MASK)))), twoLabels)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0003.02 A later function alternative matches",
                        () -> assertPermit(item(List.of(completeConcern(List.of(TopicMask.all()),
                                List.of(CHANGE_MASK, ACCESS_MASK), List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))),
                                List.of(privilege(List.of(TopicMask.all()), List.of(ACCESS_MASK)))),
                                request(ACCESS, List.of(IU_REQUIREMENT)))),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0003.03 One of several concerns matches",
                        () -> assertPermit(item(List.of(
                                completeConcern(List.of(TopicMask.all()), List.of(ACCESS_MASK),
                                        List.of(mask(RESTRICTED.getCanonicalNameWithVersion()))),
                                completeConcern(List.of(TopicMask.all()), List.of(ACCESS_MASK),
                                        List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))),
                                List.of(privilege(List.of(TopicMask.all()), List.of(ACCESS_MASK)))),
                                request(ACCESS, List.of(IU_REQUIREMENT)))),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0003.04 One of several privileges matches",
                        () -> assertPermit(item(List.of(completeConcern(List.of(TopicMask.all()),
                                List.of(ACCESS_MASK), List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))),
                                List.of(privilege(List.of(TopicMask.all()), List.of(CHANGE_MASK)),
                                        privilege(List.of(TopicMask.all()), List.of(ACCESS_MASK)))),
                                request(ACCESS, List.of(IU_REQUIREMENT)))),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0003.05 Neither concern nor privilege matches",
                        () -> assertOutcome(item(List.of(completeConcern(List.of(TopicMask.all()),
                                List.of(CHANGE_MASK), List.of(mask(RESTRICTED.getCanonicalNameWithVersion())))),
                                List.of(privilege(List.of(TopicMask.all()), List.of(CHANGE_MASK)))),
                                request(ACCESS, List.of(IU_REQUIREMENT)), DecisionOutcome.DENY)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0003.06 Only the concern matches",
                        () -> assertOutcome(item(List.of(completeConcern(List.of(TopicMask.all()),
                                List.of(ACCESS_MASK), List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))),
                                List.of(privilege(List.of(TopicMask.all()), List.of(CHANGE_MASK)))),
                                request(ACCESS, List.of(IU_REQUIREMENT)), DecisionOutcome.DENY)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0003.07 Only the privilege matches",
                        () -> assertOutcome(item(List.of(completeConcern(List.of(TopicMask.all()),
                                List.of(CHANGE_MASK), List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))),
                                List.of(privilege(List.of(TopicMask.all()), List.of(ACCESS_MASK)))),
                                request(ACCESS, List.of(IU_REQUIREMENT)), DecisionOutcome.DENY)));
    }

    /** The same complete-item concern rule rejects a split label set and accepts one concern covering both labels. */
    @Test
    @DisplayName("THEMIS-AUTHZ-0004 Label coverage within one concern")
    void concernCannotBorrowLabelsFromAnotherConcern() {
        new ThemisPolicyCoreTest().completeConcernMustCoverEveryRequirementWithinThatConcern();
    }

    /** Explicit universal envelopes are valid; opaque constrained envelopes remain unsupported without new semantics. */
    @Test
    @DisplayName("THEMIS-AUTHZ-0007 Authored boundary envelopes are explicit and fail closed")
    void authoredEnvelopesRequireExplicitSupportedBoundaries() {
        AuthorisationConcern constrained = new AuthorisationConcern(List.of(TopicMask.all()), List.of(TopicMask.all()),
                TemporalBoundary.constrained("after=2026-01-01"), LocationBoundary.universal(),
                List.of(TopicMask.all()));
        AuthorisationPrivilege grant = privilege(List.of(TopicMask.all()), List.of(TopicMask.all()));
        PolicyRepositoryContent unsupported = new PolicyRepositoryContent("software-0.0.0",
                Map.of("policy", new NamedPolicy("policy", "Policy")),
                Map.of("item", item(List.of(constrained), List.of(grant))), Map.of(),
                Map.of("role", new Role("role", "Role", List.of("item"), List.of())));
        var result = new PolicyValidator().validate(unsupported);

        assertFalse(result.valid());
        assertTrue(result.issues().stream().anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.UNSUPPORTED_BOUNDARY));
        assertThrows(IllegalArgumentException.class,
                () -> new AuthorisationConcern(List.of(), List.of(TopicMask.all()), TemporalBoundary.universal(),
                        LocationBoundary.universal(), List.of(TopicMask.all())));
    }

    /** Per-item AND matching remains order-independent for one selected Role. */
    @TestFactory
    Stream<DynamicTest> additiveRoleVectors() {
        PolicyRepositoryContent firstOrder = additiveRepository(List.of("a-access", "b-change"));
        PolicyRepositoryContent reverseOrder = additiveRepository(List.of("b-change", "a-access"));
        PolicyAdjudicator adjudicator = additiveAdjudicator();
        RepositoryRevision revision = new RepositoryRevision(1, "a".repeat(64));
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0005.01 A/ACCESS", () -> assertBothOrders(adjudicator,
                        firstOrder, reverseOrder, revision, requestFor("a-access", IU_CONCEPT, ACCESS),
                        DecisionOutcome.PERMIT)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0005.02 B/CHANGE", () -> assertBothOrders(adjudicator,
                        firstOrder, reverseOrder, revision, requestFor("b-change", OTHER_CONCEPT, CHANGE),
                        DecisionOutcome.PERMIT)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0005.03 A/CHANGE", () -> assertBothOrders(adjudicator,
                        firstOrder, reverseOrder, revision, requestFor("a-change", IU_CONCEPT, CHANGE),
                        DecisionOutcome.DENY)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0005.04 B/ACCESS", () -> assertBothOrders(adjudicator,
                        firstOrder, reverseOrder, revision, requestFor("b-access", OTHER_CONCEPT, ACCESS),
                        DecisionOutcome.DENY)));
    }

    /** A nested unsupported blocker and an invalid envelope each fail before a granting result can be established. */
    @TestFactory
    Stream<DynamicTest> unsupportedCompositionVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0006.01 Reachable nested blocking item accompanies grant", () -> {
                    PolicyRepositoryContent content = unsupportedBlockingRepository();
                    assertFalse(new PolicyValidator().validate(content).valid());
                    PolicyValidator validator = new PolicyValidator();
                    PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator,
                            new RoleCompositionResolver(validator), ThemisPolicyCoreTest.requestValidator(reference ->
                            new net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts(
                                    net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus.VERIFIED,
                                    reference, List.of(IU_REQUIREMENT))), new CompleteItemAdjudicator(),
                            Clock.fixed(DECISION_TIME, ZoneOffset.UTC));
                    AuthorisationRequest request = new AuthorisationRequest(UUID.randomUUID(), "test.context",
                            List.of(request(ACCESS, List.of(IU_REQUIREMENT))));
                    assertEquals(DecisionOutcome.UNSUPPORTED_POLICY, adjudicator.adjudicate(content,
                            new RepositoryRevision(1, "c".repeat(64)), "role", request).outcome());
                }),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0006.02 Authored policy has an invalid envelope", () ->
                        assertThrows(IllegalArgumentException.class,
                                () -> completeConcern(List.of(), List.of(ACCESS_MASK),
                                        List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion()))))));
    }

    /** Empty, all-permit, order variants, invalid facts and unavailable facts keep group decisions distinct. */
    @TestFactory
    Stream<DynamicTest> groupedPdpVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0008.01 Every member permits", () -> {
                    PolicyAdjudicator adjudicator = groupedAdjudicator(Map.of());
                    var decision = adjudicator.adjudicate(groupedRepository(), revision(), "group-role",
                            groupedRequest(List.of(groupedItem("allowed"), groupedItem("allowed"))));
                    assertEquals(DecisionOutcome.PERMIT, decision.outcome());
                }),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0008.02 Group is empty", () -> {
                    var result = groupedAdjudicator(Map.of()).adjudicate(groupedRepository(), revision(), "group-role",
                            new AuthorisationRequest(UUID.randomUUID(), "empty", List.of()));
                    assertEquals(DecisionOutcome.INVALID_REQUEST, result.outcome());
                }),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0008.03 First member denies", () ->
                        assertGroupDenies(List.of(groupedItem("restricted"), groupedItem("allowed")))),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0008.04 Last member denies", () ->
                        assertGroupDenies(List.of(groupedItem("allowed"), groupedItem("restricted")))),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0008.05 One member has invalid facts", () ->
                        assertGroupNonPermit(List.of(groupedItem("allowed"), groupedItem("invalid")),
                                FactsStatus.INVALID)),
                DynamicTest.dynamicTest("THEMIS-AUTHZ-0008.06 One member has unavailable facts", () ->
                        assertGroupNonPermit(List.of(groupedItem("allowed"), groupedItem("unavailable")),
                                FactsStatus.UNAVAILABLE)));
    }

    private static PolicyRepositoryContent cyclicGraph() {
        AuthorisationProfile first = new AuthorisationProfile("first", "First", List.of(), List.of("second"));
        AuthorisationProfile second = new AuthorisationProfile("second", "Second", List.of(), List.of("first"));
        return graph(Map.of("first", first, "second", second), Map.of("role", new Role("role", "Role",
                List.of(), List.of("first"))));
    }

    private static PolicyRepositoryContent missingProfile() {
        return graph(Map.of("root", new AuthorisationProfile("root", "Root", List.of(), List.of("missing"))),
                Map.of("role", new Role("role", "Role", List.of(), List.of("root"))));
    }

    private static PolicyRepositoryContent missingItem() {
        return graph(Map.of("root", new AuthorisationProfile("root", "Root", List.of("missing"), List.of())),
                Map.of("role", new Role("role", "Role", List.of(), List.of("root"))));
    }

    private static PolicyRepositoryContent roleContainsRole() {
        return graph(Map.of("inner", new AuthorisationProfile("inner", "Inner", List.of(), List.of())),
                Map.of("outer", new Role("outer", "Outer", List.of(), List.of("inner")),
                "inner", new Role("inner", "Inner", List.of(), List.of())));
    }

    private static PolicyRepositoryContent profileContainsRole() {
        return graph(Map.of("ordinary", new AuthorisationProfile("ordinary", "Ordinary", List.of(),
                List.of("nested-role"))), Map.of("nested-role", new Role("nested-role", "Nested", List.of(), List.of()),
                "role", new Role("role", "Role", List.of(), List.of("ordinary"))));
    }

    private static PolicyRepositoryContent graph(Map<String, AuthorisationProfile> profiles, Map<String, Role> roles) {
        return new PolicyRepositoryContent("software-0.0.0", Map.of("policy", new NamedPolicy("policy", "Policy")),
                Map.of("grant", ThemisPolicyCoreTest.validItem(List.of(concern(List.of(TopicMask.all()))))),
                profiles, roles);
    }

    private static void assertIssue(PolicyRepositoryContent content, PolicyValidationIssue.Code expected) {
        var result = new PolicyValidator().validate(content);
        assertFalse(result.valid());
        assertTrue(result.issues().stream().anyMatch(issue -> issue.code() == expected));
    }

    private static AuthorisationConcern completeConcern(List<TopicMask> information, List<TopicMask> functions,
                                                        List<TopicMask> requirements) {
        return new AuthorisationConcern(information, functions, TemporalBoundary.universal(),
                LocationBoundary.universal(), requirements);
    }

    private static AuthorisationPrivilege privilege(List<TopicMask> information, List<TopicMask> functions) {
        return new AuthorisationPrivilege(information, functions, TemporalBoundary.universal(),
                LocationBoundary.universal());
    }

    private static AuthorisationProfileItem item(List<AuthorisationConcern> concerns,
                                                 List<AuthorisationPrivilege> privileges) {
        return item("item", concerns, privileges, AuthorisationProfileItemAdjudicationStrategy
                .ADDITIVE_PRIVILEGE_GRANTING);
    }

    private static AuthorisationProfileItem item(String id, List<AuthorisationConcern> concerns,
                                                 List<AuthorisationPrivilege> privileges,
                                                 AuthorisationProfileItemAdjudicationStrategy strategy) {
        return new AuthorisationProfileItem(id, id, concerns, privileges, strategy);
    }

    private static AuthorisationProfileItem item(String id, List<AuthorisationConcern> concerns,
                                                 List<AuthorisationPrivilege> privileges) {
        return new AuthorisationProfileItem(id, id, concerns, privileges,
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    private static void assertPermit(AuthorisationProfileItem item, AuthorisationRequestItem request) {
        assertOutcome(item, request, DecisionOutcome.PERMIT);
    }

    private static void assertOutcome(AuthorisationProfileItem item, AuthorisationRequestItem request,
                                      DecisionOutcome expected) {
        assertEquals(expected, new CompleteItemAdjudicator().evaluate(item, request).outcome());
    }

    private static PolicyRepositoryContent additiveRepository(List<String> itemOrder) {
        AuthorisationProfileItem accessItem = item("a-access", List.of(completeConcern(
                List.of(mask(IU_CONCEPT.getCanonicalNameWithVersion())), List.of(ACCESS_MASK),
                List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))),
                List.of(privilege(List.of(mask(IU_CONCEPT.getCanonicalNameWithVersion())), List.of(ACCESS_MASK))));
        AuthorisationProfileItem changeItem = new AuthorisationProfileItem("b-change", "B Change",
                List.of(completeConcern(List.of(mask(OTHER_CONCEPT.getCanonicalNameWithVersion())),
                        List.of(mask("Function=CHANGE")), List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))),
                List.of(privilege(List.of(mask(OTHER_CONCEPT.getCanonicalNameWithVersion())),
                        List.of(mask("Function=CHANGE")))), AuthorisationProfileItemAdjudicationStrategy
                .ADDITIVE_PRIVILEGE_GRANTING);
        Map<String, AuthorisationProfileItem> items = Map.of("a-access", accessItem, "b-change", changeItem);
        AuthorisationProfile profile = new AuthorisationProfile("profile", "Profile", itemOrder, List.of());
        return new PolicyRepositoryContent("software-0.0.0", Map.of("policy", new NamedPolicy("policy", "Policy")),
                items, Map.of("profile", profile), Map.of("additive-role", new Role("additive-role", "Additive",
                        List.of(), List.of("profile"))));
    }

    private static PolicyAdjudicator additiveAdjudicator() {
        return new PolicyAdjudicator(new PolicyValidator(), new RoleCompositionResolver(new PolicyValidator()),
                new RequestValidator(PolicyAdjudicationPlanTest::trustedAdditiveFacts, (contextId, request) -> {
                    Topic concept = contextId.startsWith("a-") ? IU_CONCEPT : OTHER_CONCEPT;
                    Topic function = contextId.endsWith("access") ? ACCESS : CHANGE;
                    return new RequestContextFacts(FactsStatus.VERIFIED, concept, function,
                            DECISION_TIME, "fixture-location");
                }), new CompleteItemAdjudicator(), Clock.fixed(DECISION_TIME, ZoneOffset.UTC));
    }

    private static AuthorisationRequest requestFor(String contextId, Topic concept, Topic function) {
        return new AuthorisationRequest(UUID.randomUUID(), contextId, List.of(new AuthorisationRequestItem(
                concept, List.of(IU_REQUIREMENT), referenceFor(concept), function, DECISION_TIME, "fixture-location")));
    }

    private static InformationUnitFacts trustedAdditiveFacts(InformationUnitReference reference) {
        if (REFERENCE_A.equals(reference)) {
            return new InformationUnitFacts(FactsStatus.VERIFIED, REFERENCE_A, List.of(IU_REQUIREMENT));
        }
        if (REFERENCE_B.equals(reference)) {
            return new InformationUnitFacts(FactsStatus.VERIFIED, REFERENCE_B, List.of(IU_REQUIREMENT));
        }
        return new InformationUnitFacts(FactsStatus.INVALID, null, null);
    }

    private static InformationUnitReference referenceFor(Topic concept) {
        return concept.getCanonicalNameWithVersion().equals(IU_CONCEPT.getCanonicalNameWithVersion())
                ? REFERENCE_A : REFERENCE_B;
    }

    private static void assertBothOrders(PolicyAdjudicator adjudicator, PolicyRepositoryContent first,
                                         PolicyRepositoryContent reversed, RepositoryRevision revision,
                                         AuthorisationRequest request, DecisionOutcome expected) {
        assertEquals(expected, adjudicator.adjudicate(first, revision, "additive-role", request).outcome());
        assertEquals(expected, adjudicator.adjudicate(reversed, revision, "additive-role", request).outcome());
    }

    private static PolicyRepositoryContent unsupportedBlockingRepository() {
        AuthorisationProfileItem grant = ThemisPolicyCoreTest.validItem("grant",
                List.of(concern(List.of(TopicMask.all()))), ACCESS_MASK);
        AuthorisationProfileItem blocker = item("blocker", List.of(concern(List.of(TopicMask.all()))),
                List.of(privilege(List.of(TopicMask.all()), List.of(ACCESS_MASK))),
                AuthorisationProfileItemAdjudicationStrategy.SCOPED_PRIVILEGE_BLOCKING);
        return new PolicyRepositoryContent("software-0.0.0", Map.of("policy", new NamedPolicy("policy", "Policy")),
                Map.of("grant", grant, "blocker", blocker),
                Map.of("leaf", new AuthorisationProfile("leaf", "Leaf", List.of("blocker"), List.of()),
                        "root", new AuthorisationProfile("root", "Root", List.of("grant"), List.of("leaf"))),
                Map.of("role", new Role("role", "Role", List.of(), List.of("root"))));
    }

    private static PolicyRepositoryContent groupedRepository() {
        AuthorisationProfileItem grant = ThemisPolicyCoreTest.validItem(List.of(concern(
                List.of(mask(IU_REQUIREMENT.getCanonicalNameWithVersion())))));
        return new PolicyRepositoryContent("software-0.0.0", Map.of("policy", new NamedPolicy("policy", "Policy")),
                Map.of("grant", grant), Map.of("profile", new AuthorisationProfile("profile", "Profile",
                        List.of("grant"), List.of())), Map.of("group-role", new Role("group-role", "Group",
                        List.of(), List.of("profile"))));
    }

    private static PolicyAdjudicator groupedAdjudicator(Map<String, FactsStatus> statuses) {
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext("group", IU_CONCEPT, ACCESS));
        var contexts = new RegisteredRequestContextFactsProvider(registry, (contextId, item) -> {
            FactsStatus status = FactsStatus.VERIFIED;
            Topic function = ACCESS;
            return new RequestContextFacts(status, IU_CONCEPT, function, DECISION_TIME, "fixture-location");
        });
        RequestValidator facts = new RequestValidator(reference -> trustedGroupedFacts(reference, statuses), contexts);
        return new PolicyAdjudicator(new PolicyValidator(), new RoleCompositionResolver(new PolicyValidator()), facts,
                new CompleteItemAdjudicator(), Clock.fixed(DECISION_TIME, ZoneOffset.UTC));
    }

    private static AuthorisationRequest groupedRequest(List<AuthorisationRequestItem> items) {
        return new AuthorisationRequest(UUID.randomUUID(), "group", items);
    }

    private static void assertGroupDenies(List<AuthorisationRequestItem> items) {
        var result = groupedAdjudicator(Map.of()).adjudicate(groupedRepository(), revision(), "group-role",
                groupedRequest(items));
        assertEquals(DecisionOutcome.DENY, result.outcome());
        assertFalse(result.permits());
    }

    private static void assertGroupNonPermit(List<AuthorisationRequestItem> items, FactsStatus status) {
        Map<String, FactsStatus> statuses = Map.of(status == FactsStatus.INVALID ? "invalid" : "unavailable", status);
        var result = groupedAdjudicator(statuses).adjudicate(groupedRepository(), revision(), "group-role",
                groupedRequest(items));
        assertFalse(result.permits());
        assertEquals(1, result.itemDecisions().stream().filter(decision -> !decision.permits()).count());
    }

    private static InformationUnitFacts trustedGroupedFacts(InformationUnitReference reference,
                                                              Map<String, FactsStatus> statuses) {
        if (REFERENCE_A.equals(reference)) {
            return new InformationUnitFacts(FactsStatus.VERIFIED, REFERENCE_A, List.of(IU_REQUIREMENT));
        }
        if (REFERENCE_RESTRICTED.equals(reference)) {
            return new InformationUnitFacts(FactsStatus.VERIFIED, REFERENCE_RESTRICTED, List.of(RESTRICTED));
        }
        if (REFERENCE_INVALID.equals(reference)) {
            return new InformationUnitFacts(statuses.getOrDefault("invalid", FactsStatus.INVALID), null, List.of());
        }
        if (REFERENCE_UNAVAILABLE.equals(reference)) {
            return new InformationUnitFacts(statuses.getOrDefault("unavailable", FactsStatus.UNAVAILABLE), null,
                    List.of());
        }
        return new InformationUnitFacts(FactsStatus.INVALID, null, List.of());
    }

    private static AuthorisationRequestItem groupedItem(String condition) {
        InformationUnitReference reference = switch (condition) {
            case "restricted" -> REFERENCE_RESTRICTED;
            case "invalid" -> REFERENCE_INVALID;
            case "unavailable" -> REFERENCE_UNAVAILABLE;
            default -> REFERENCE_A;
        };
        List<Topic> requirements = reference.equals(REFERENCE_RESTRICTED)
                ? List.of(RESTRICTED) : reference.equals(REFERENCE_A) ? List.of(IU_REQUIREMENT) : List.of();
        return new AuthorisationRequestItem(IU_CONCEPT, requirements, reference, ACCESS,
                DECISION_TIME, "fixture-location");
    }

    private static RepositoryRevision revision() {
        return new RepositoryRevision(1, "a".repeat(64));
    }
}