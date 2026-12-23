/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication;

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
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.policy.SecurityContext;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationIssue;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.Test;
/** Tests complete-item rules, Role composition, trusted facts and fail-closed grouped decisions. */
class ThemisPolicyCoreTest {
    static final Instant DECISION_TIME = Instant.parse("2026-01-01T00:00:00Z");
    static final Topic IU_CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Patient");
    static final Topic IU_REQUIREMENT = Topic.fromCanonicalNameWithVersion("Security:2=Confidential");
    static final Topic ACCESS = Topic.fromCanonicalName("Function=ACCESS");
    static final Topic CHANGE = Topic.fromCanonicalName("Function=CHANGE");
    static final TopicMask ACCESS_MASK = TopicMask.fromCanonicalExpression("Function=ACCESS", false);

    @Test
    void validatorRejectsProfileCyclesAndMissingReferences() {
        AuthorisationProfile first = new AuthorisationProfile("first", "First", List.of("missing"), List.of("second"));
        AuthorisationProfile second = new AuthorisationProfile("second", "Second", List.of(), List.of("first"));
        PolicyRepositoryContent content = content(validItem(List.of(concern(List.of(TopicMask.all())))),
                Map.of("first", first, "second", second),
                new Role("role", "Role", List.of(), List.of("first")));

        PolicyValidationResult result = new PolicyValidator().validate(content);

        assertFalse(result.valid());
        assertTrue(result.issues().stream().anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.PROFILE_CYCLE));
        assertTrue(result.issues().stream().anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.MISSING_REFERENCE));
    }

    @Test
    void validatorRejectsRoleAsContainedProfileAndBlockingStrategy() {
        Role nested = new Role("nested", "Nested", List.of("grant"), List.of());
        AuthorisationProfile invalidOrdinary = new AuthorisationProfile("nested", "Nested", List.of("grant"), List.of());
        AuthorisationProfile parent = new AuthorisationProfile("parent", "Parent", List.of(), List.of("nested"));
        AuthorisationProfileItem blocking = validItem(List.of(concern(List.of(TopicMask.all()))),
                AuthorisationProfileItemAdjudicationStrategy.SCOPED_PRIVILEGE_BLOCKING);
        PolicyRepositoryContent content = new PolicyRepositoryContent("software-0.0.0",
                Map.of("policy", new NamedPolicy("policy", "Policy")), Map.of("grant", blocking),
                Map.of("nested", invalidOrdinary, "parent", parent), Map.of("nested", nested,
                        "role", new Role("role", "Role", List.of(), List.of("parent"))));

        PolicyValidationResult result = new PolicyValidator().validate(content);

        assertTrue(result.issues().stream().anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.ROLE_CONTAINMENT));
        assertTrue(result.issues().stream().anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.UNSUPPORTED_STRATEGY));
    }

    @Test
    void validatorRejectsRetrievalScopeWithoutRoleRoot() {
        PolicyRepositoryContent base = content(validItem(List.of(concern(List.of(TopicMask.all())))),
                Map.of(), new Role("role", "Role", List.of(), List.of()));
        PolicyRepositoryContent invalid = new PolicyRepositoryContent(base.softwareRelease(), base.policies(),
                base.profileItems(), base.profiles(), base.roles(), Map.of("missing-role",
                        new RoleRetrievalScope(Set.of(UUID.fromString("123e4567-e89b-42d3-a456-426614174001")),
                                DECISION_TIME.minusSeconds(1), DECISION_TIME.plusSeconds(60))));

        var result = new PolicyValidator().validate(invalid);

        assertFalse(result.valid());
        assertTrue(result.issues().stream()
                .anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.INVALID_RETRIEVAL_SCOPE));
    }

    @Test
    void validatorRejectsRetrievalScopeAssignedToRestrictedBootstrapRole() {
        Role bootstrapRole = new Role("bootstrap-role", "Bootstrap", List.of(), List.of("profile"));
        PolicyRepositoryContent base = content(validItem(List.of(concern(List.of(TopicMask.all())))),
                Map.of("profile", new AuthorisationProfile("profile", "Profile", List.of("grant"), List.of())),
                bootstrapRole);
        PolicyRepositoryContent scoped = withRetrievalScope(base, bootstrapRole.id());

        var result = new PolicyValidator(Set.of(bootstrapRole.id())).validate(scoped);

        assertFalse(result.valid());
        assertTrue(result.issues().stream()
                .anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.INVALID_RETRIEVAL_SCOPE));
    }

    @Test
    void validatorAllowsRetrievalScopeForOrdinaryRoleWhenBootstrapRoleIsRestricted() {
        Role operatorRole = new Role("operator-role", "Operator", List.of(), List.of("profile"));
        PolicyRepositoryContent base = content(validItem(List.of(concern(List.of(TopicMask.all())))),
                Map.of("profile", new AuthorisationProfile("profile", "Profile", List.of("grant"), List.of())),
                operatorRole);
        PolicyRepositoryContent scoped = withRetrievalScope(base, operatorRole.id());

        var restrictedValidatorResult = new PolicyValidator(Set.of("bootstrap-role")).validate(scoped);
        var defaultValidatorResult = new PolicyValidator().validate(scoped);

        assertTrue(restrictedValidatorResult.valid(), restrictedValidatorResult.issues().toString());
        assertTrue(defaultValidatorResult.valid(), defaultValidatorResult.issues().toString());
    }

    @Test
    void resolverExpandsNestedOrdinaryProfilesWithoutLosingCompleteItems() {
        AuthorisationProfile leaf = new AuthorisationProfile("leaf", "Leaf", List.of("grant"), List.of());
        AuthorisationProfile middle = new AuthorisationProfile("middle", "Middle", List.of(), List.of("leaf"));
        PolicyRepositoryContent content = content(validItem(List.of(concern(List.of(TopicMask.all())))),
                Map.of("leaf", leaf, "middle", middle),
                new Role("role", "Role", List.of(), List.of("middle")));

        List<AuthorisationProfileItem> resolved = new RoleCompositionResolver(new PolicyValidator())
                .resolve(content, "role");

        assertEquals(List.of("grant"), resolved.stream().map(AuthorisationProfileItem::id).toList());
    }

    @Test
    void completeConcernMustCoverEveryRequirementWithinThatConcern() {
        AuthorisationConcern confidential = concern(List.of(mask("Security:2=Confidential")));
        AuthorisationConcern restricted = concern(List.of(mask("Security:2=Restricted")));
        AuthorisationProfileItem split = validItem(List.of(confidential, restricted));
        AuthorisationRequestItem request = request(ACCESS,
                List.of(IU_REQUIREMENT, Topic.fromCanonicalNameWithVersion("Security:2=Restricted")));
        CompleteItemAdjudicator adjudicator = new CompleteItemAdjudicator();

        assertEquals(DecisionOutcome.DENY, adjudicator.evaluate(split, request).outcome());
        assertEquals(DecisionOutcome.PERMIT,
                adjudicator.evaluate(validItem(List.of(concern(List.of(
                        mask("Security:2=Confidential"), mask("Security:2=Restricted"))))), request).outcome());
    }

    @Test
    void oneCompleteConcernAndOneCompletePrivilegeMustBothMatch() {
        AuthorisationProfileItem item = validItem("split-grant",
                List.of(concern(List.of(TopicMask.all()))), mask("Function=CHANGE"));

        assertEquals(DecisionOutcome.DENY,
                new CompleteItemAdjudicator().evaluate(item, request(ACCESS, List.of(IU_REQUIREMENT))).outcome());
    }

    @Test
    void selectedRoleCannotBorrowAnotherAvailableRolesGrant() {
        AuthorisationProfileItem readItem = validItem("read-item",
                List.of(concern(List.of(TopicMask.all()))), ACCESS_MASK);
        AuthorisationProfileItem changeItem = validItem("change-item",
                List.of(concern(List.of(TopicMask.all()))), mask("Function=CHANGE"));
        PolicyRepositoryContent content = new PolicyRepositoryContent("software-0.0.0",
                Map.of("policy", new NamedPolicy("policy", "Policy")),
                Map.of("read-item", readItem, "change-item", changeItem),
                Map.of("read-profile", new AuthorisationProfile("read-profile", "Read",
                                List.of("read-item"), List.of()),
                        "change-profile", new AuthorisationProfile("change-profile", "Change",
                                List.of("change-item"), List.of())),
                Map.of("read-role", new Role("read-role", "Read Role", List.of(), List.of("read-profile")),
                        "change-role", new Role("change-role", "Change Role", List.of(), List.of("change-profile"))));
        RequestValidator facts = requestValidator(reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, reference(1), List.of(IU_REQUIREMENT)));
        PolicyValidator validator = new PolicyValidator();
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator,
                new RoleCompositionResolver(validator), facts, new CompleteItemAdjudicator(),
                Clock.fixed(DECISION_TIME, ZoneOffset.UTC));
        AuthorisationRequest request = new AuthorisationRequest(UUID.randomUUID(), "test.context",
                List.of(request(ACCESS, List.of(IU_REQUIREMENT))));
        RepositoryRevision revision = new RepositoryRevision(1, "d".repeat(64));

        assertEquals(DecisionOutcome.PERMIT,
                adjudicator.adjudicate(content, revision, "read-role", request).outcome());
        assertEquals(DecisionOutcome.DENY,
                adjudicator.adjudicate(content, revision, "change-role", request).outcome());
    }

    @Test
    void unsupportedBlockingCannotBeIgnoredAlongsideAnAdditiveGrant() {
        CompleteItemAdjudicator adjudicator = new CompleteItemAdjudicator();
        AuthorisationProfileItem blocking = validItem(List.of(concern(List.of(TopicMask.all()))),
                AuthorisationProfileItemAdjudicationStrategy.SCOPED_PRIVILEGE_BLOCKING);

        assertEquals(DecisionOutcome.UNSUPPORTED_POLICY, adjudicator.evaluate(blocking, request(ACCESS,
                List.of(IU_REQUIREMENT))).outcome());
    }

    @Test
    void requestValidationDistinguishesVerifiedEmptyFactsFromUnavailableAndRejectsRevisionSubstitution() {
        InformationUnitReference exactReference = reference(1);
        AuthorisationRequestItem requestItem = request(ACCESS, List.of());
        AuthorisationRequest request = new AuthorisationRequest(UUID.randomUUID(), "test.context", List.of(requestItem));
        RequestValidator exactEmpty = requestValidator(reference ->
                        new InformationUnitFacts(FactsStatus.VERIFIED, exactReference, List.of()));
        RequestValidator unavailable = requestValidator(reference ->
                new InformationUnitFacts(FactsStatus.UNAVAILABLE, null, List.of()));
        RequestValidator wrongRevision = requestValidator(reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, reference(2), List.of()));
        RequestValidator changedRequirements = requestValidator(reference -> new InformationUnitFacts(
                FactsStatus.VERIFIED, reference, List.of(Topic.fromCanonicalNameWithVersion("Security:2=Restricted"))));

        assertTrue(exactEmpty.validate(request).valid());
        assertEquals(ReasonCode.IU_REVISION_UNAVAILABLE, unavailable.validate(request).reason());
        assertEquals(ReasonCode.UNTRUSTED_REQUEST_FACTS, wrongRevision.validate(request).reason());
        assertEquals(ReasonCode.IU_REQUIREMENT_MISMATCH, changedRequirements.validate(request).reason());
    }

    @Test
    void emptyGroupedRequestIsInvalidAndCannotProduceAPermit() {
        PolicyRepositoryContent content = content(validItem(List.of(concern(List.of(TopicMask.all())))),
                Map.of("profile", new AuthorisationProfile("profile", "Profile", List.of("grant"), List.of())),
                new Role("role", "Role", List.of(), List.of("profile")));
        AuthorisationRequest request = new AuthorisationRequest(UUID.randomUUID(), "test.context", List.of());
        RequestValidator facts = requestValidator(reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, reference, List.of()));
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(new PolicyValidator(),
                new RoleCompositionResolver(new PolicyValidator()), facts,
                new CompleteItemAdjudicator(), Clock.fixed(DECISION_TIME, ZoneOffset.UTC));

        assertEquals(ReasonCode.INVALID_REQUEST, facts.validate(request).reason());
        assertEquals(DecisionOutcome.INVALID_REQUEST,
                adjudicator.adjudicate(content, new RepositoryRevision(1, "c".repeat(64)), "role", request).outcome());
    }

    @Test
    void groupedRequestRetainsMemberResultsAndNeverPermitsWhenOneMemberDenies() {
        AuthorisationProfileItem grant = validItem(List.of(concern(List.of(mask("Security:2=Confidential")))));
        PolicyRepositoryContent content = content(grant, Map.of("profile", new AuthorisationProfile(
                "profile", "Profile", List.of("grant"), List.of())),
                new Role("role", "Role", List.of(), List.of("profile")));
        AuthorisationRequest request = new AuthorisationRequest(UUID.randomUUID(), "test.context",
                List.of(request(ACCESS, List.of(IU_REQUIREMENT)), request(CHANGE, List.of(IU_REQUIREMENT))));
        RequestValidator requestValidator = requestValidator(ref ->
                new InformationUnitFacts(FactsStatus.VERIFIED, ref, List.of(IU_REQUIREMENT)));
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(new PolicyValidator(),
                new RoleCompositionResolver(new PolicyValidator()), requestValidator,
                new CompleteItemAdjudicator(), Clock.fixed(DECISION_TIME, ZoneOffset.UTC));

        var result = adjudicator.adjudicate(content, new RepositoryRevision(1, "a".repeat(64)), "role", request);

        assertEquals(DecisionOutcome.DENY, result.outcome());
        assertFalse(result.permits());
        assertEquals(List.of(DecisionOutcome.PERMIT, DecisionOutcome.DENY),
                result.itemDecisions().stream().map(decision -> decision.outcome()).toList());
        assertEquals(DECISION_TIME, result.decidedAt());
    }

    static RequestValidator requestValidator(
            net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts iuFacts) {
        return new RequestValidator(iuFacts, (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED,
                request.targetIUConcept(), request.requestedFunction(), request.associatedInstant(),
                request.associatedLocation()));
    }

    static AuthorisationRequestItem request(Topic function, List<Topic> requirements) {
        return new AuthorisationRequestItem(IU_CONCEPT, requirements, reference(1), function,
                DECISION_TIME, "fixture-location");
    }

    static InformationUnitReference reference(long revision) {
        return new InformationUnitReference(IU_CONCEPT, UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e"),
                revision);
    }

    static AuthorisationConcern concern(List<TopicMask> requirements) {
        return new AuthorisationConcern(List.of(TopicMask.all()), List.of(TopicMask.all()),
                TemporalBoundary.universal(), LocationBoundary.universal(), requirements);
    }

    static AuthorisationProfileItem validItem(List<AuthorisationConcern> concerns) {
        return validItem("grant", concerns, ACCESS_MASK,
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    static AuthorisationProfileItem validItem(
            List<AuthorisationConcern> concerns, AuthorisationProfileItemAdjudicationStrategy strategy) {
        return validItem("grant", concerns, ACCESS_MASK, strategy);
    }

    static AuthorisationProfileItem validItem(String id, List<AuthorisationConcern> concerns,
                                                      TopicMask functionMask) {
        return validItem(id, concerns, functionMask,
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    static AuthorisationProfileItem validItem(String id, List<AuthorisationConcern> concerns,
                                                      TopicMask functionMask,
                                                      AuthorisationProfileItemAdjudicationStrategy strategy) {
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                List.of(functionMask), TemporalBoundary.universal(), LocationBoundary.universal());
        return new AuthorisationProfileItem(id, id, concerns, List.of(privilege), strategy);
    }

    static PolicyRepositoryContent content(AuthorisationProfileItem item,
                                                   Map<String, AuthorisationProfile> profiles,
                                                   Role role) {
        return new PolicyRepositoryContent("software-0.0.0", Map.of("policy", new NamedPolicy("policy", "Policy")),
                Map.of("grant", item), profiles, Map.of(role.id(), role));
    }

    private static PolicyRepositoryContent withRetrievalScope(PolicyRepositoryContent content, String roleId) {
        return new PolicyRepositoryContent(content.softwareRelease(), content.policies(), content.profileItems(),
                content.profiles(), content.roles(), Map.of(roleId, new RoleRetrievalScope(
                        Set.of(UUID.fromString("123e4567-e89b-42d3-a456-426614174001")),
                        DECISION_TIME.minusSeconds(1), DECISION_TIME.plusSeconds(60))));
    }

    static TopicMask mask(String expression) {
        return TopicMask.fromCanonicalExpression(expression, false);
    }
}