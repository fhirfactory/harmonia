/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.core.adjudication.datatypes.ItemEvaluation;
import net.fhirfactory.harmonia.themis.core.adjudication.datatypes.RequestValidationResult;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationIssue;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Deterministic local policy decision point shared by Central and Satellite. It validates complete repository
 * content, resolves exactly one selected Role, binds every request item to trusted context and IU facts, and
 * aggregates item results with all-items-required semantics. The injected clock makes decision timestamps
 * reproducible in tests; no remote authority lookup is performed by this class.
 */
public final class PolicyAdjudicator {
    private final PolicyValidator policyValidator;
    private final RoleCompositionResolver roleCompositionResolver;
    private final RequestValidator requestValidator;
    private final CompleteItemAdjudicator itemAdjudicator;
    private final Clock clock;

    /**
     * Composes the validation, Role-resolution, fact-verification and item-evaluation collaborators used by all
     * decisions. Dependencies are fixed at construction so one invocation cannot switch adjudication rules.
     *
     * @param policyValidator whole-repository contract validator
     * @param roleCompositionResolver selected Role graph resolver
     * @param requestValidator trusted request-context and exact-revision IU validator
     * @param itemAdjudicator complete policy-item evaluator
     * @param clock source of decision timestamps
     * @throws NullPointerException if any collaborator is {@code null}
     */
    public PolicyAdjudicator(PolicyValidator policyValidator,
                             RoleCompositionResolver roleCompositionResolver,
                             RequestValidator requestValidator,
                             CompleteItemAdjudicator itemAdjudicator,
                             Clock clock) {
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.roleCompositionResolver = Objects.requireNonNull(roleCompositionResolver, "roleCompositionResolver");
        this.requestValidator = Objects.requireNonNull(requestValidator, "requestValidator");
        this.itemAdjudicator = Objects.requireNonNull(itemAdjudicator, "itemAdjudicator");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Evaluates every request item against the supplied repository snapshot and retains item-level outcomes.
     * Validation or missing authority produces a fail-closed result for each requested item; only a non-empty
     * request whose every item permits can produce aggregate {@code PERMIT}.
     *
     * @param content complete policy repository snapshot to validate and evaluate
     * @param revision established revision that binds the candidate content, or {@code null} if unavailable
     * @param selectedRoleId one selected Role identifier from the caller's verified Passport
     * @param request grouped request to validate and adjudicate
     * @return aggregate decision with individual outcomes and authority provenance
     */
    public GroupedAuthorisationDecision adjudicate(
            PolicyRepositoryContent content,
            RepositoryRevision revision,
            String selectedRoleId,
            AuthorisationRequest request) {
        Instant now = clock.instant();
        UUID requestId = request == null ? UUID.randomUUID() : request.requestId();
        if (request == null || request.items().isEmpty()) {
            return group(requestId, DecisionOutcome.INVALID_REQUEST, ReasonCode.INVALID_REQUEST,
                    List.of(), revision, selectedRoleId, now);
        }
        if (revision == null) {
            return uniform(request, DecisionOutcome.INDETERMINATE, ReasonCode.AUTHORITY_UNAVAILABLE,
                    null, selectedRoleId, now);
        }
        PolicyValidationResult validation = policyValidator.validate(content);
        if (!validation.valid()) {
            ReasonCode reason = mapPolicyIssue(validation);
            return uniform(request, DecisionOutcome.UNSUPPORTED_POLICY, reason, revision, selectedRoleId, now);
        }
        if (selectedRoleId == null || !content.roles().containsKey(selectedRoleId)) {
            return uniform(request, DecisionOutcome.INDETERMINATE, ReasonCode.INVALID_PASSPORT,
                    revision, selectedRoleId, now);
        }
        List<AuthorisationProfileItem> items = roleCompositionResolver.resolve(content, selectedRoleId);
        List<AuthorisationDecision> decisions = new ArrayList<>(request.items().size());
        for (AuthorisationRequestItem requestItem : request.items()) {
            decisions.add(adjudicateItem(items, request.authorisationContextId(), requestItem,
                    revision, selectedRoleId, now));
        }
        DecisionOutcome outcome = aggregate(decisions);
        ReasonCode reason = outcome == DecisionOutcome.PERMIT
                ? ReasonCode.PERMITTED
                : decisions.stream().filter(decision -> decision.outcome() == outcome)
                        .findFirst().orElseThrow().reason();
        return group(requestId, outcome, reason, decisions, revision, selectedRoleId, now);
    }

    private AuthorisationDecision adjudicateItem(List<AuthorisationProfileItem> policyItems,
                                                  String registeredContextId,
                                                  AuthorisationRequestItem request,
                                                  RepositoryRevision revision,
                                                  String roleId,
                                                  Instant now) {
        RequestValidationResult facts = requestValidator.validate(registeredContextId, request);
        if (!facts.valid()) {
            DecisionOutcome outcome = switch (facts.reason()) {
                case INVALID_REQUEST -> DecisionOutcome.INVALID_REQUEST;
                case UNREGISTERED_CONTEXT -> DecisionOutcome.NOT_REGISTERED;
                default -> DecisionOutcome.INDETERMINATE;
            };
            return new AuthorisationDecision(outcome, facts.reason(), revision, roleId, now);
        }
        ReasonCode firstDeny = ReasonCode.NO_COMPLETE_GRANT;
        for (AuthorisationProfileItem item : policyItems) {
            ItemEvaluation evaluation = itemAdjudicator.evaluate(item, request, facts.invocationContext());
            if (evaluation.outcome() == DecisionOutcome.PERMIT) {
                return new AuthorisationDecision(DecisionOutcome.PERMIT, ReasonCode.PERMITTED,
                        revision, roleId, now);
            }
            if (evaluation.outcome() == DecisionOutcome.UNSUPPORTED_POLICY) {
                return new AuthorisationDecision(evaluation.outcome(), evaluation.reason(), revision, roleId, now);
            }
            if (evaluation.outcome() != DecisionOutcome.DENY) {
                return new AuthorisationDecision(evaluation.outcome(), evaluation.reason(), revision, roleId, now);
            }
            firstDeny = evaluation.reason();
        }
        return new AuthorisationDecision(DecisionOutcome.DENY, firstDeny, revision, roleId, now);
    }

    private static DecisionOutcome aggregate(List<AuthorisationDecision> decisions) {
        if (decisions.stream().allMatch(AuthorisationDecision::permits)) {
            return DecisionOutcome.PERMIT;
        }
        if (decisions.stream().anyMatch(decision -> decision.outcome() == DecisionOutcome.INVALID_REQUEST)) {
            return DecisionOutcome.INVALID_REQUEST;
        }
        if (decisions.stream().anyMatch(decision -> decision.outcome() == DecisionOutcome.UNSUPPORTED_POLICY)) {
            return DecisionOutcome.UNSUPPORTED_POLICY;
        }
        if (decisions.stream().anyMatch(decision -> decision.outcome() == DecisionOutcome.NOT_REGISTERED)) {
            return DecisionOutcome.NOT_REGISTERED;
        }
        if (decisions.stream().anyMatch(decision -> decision.outcome() == DecisionOutcome.INDETERMINATE)) {
            return DecisionOutcome.INDETERMINATE;
        }
        return DecisionOutcome.DENY;
    }

    private GroupedAuthorisationDecision uniform(AuthorisationRequest request,
                                                  DecisionOutcome outcome,
                                                  ReasonCode reason,
                                                  RepositoryRevision revision,
                                                  String roleId,
                                                  Instant now) {
        List<AuthorisationDecision> decisions = request.items().stream()
                .map(item -> new AuthorisationDecision(outcome, reason, revision, roleId, now)).toList();
        return group(request.requestId(), outcome, reason, decisions, revision, roleId, now);
    }

    private static GroupedAuthorisationDecision group(UUID requestId,
                                                       DecisionOutcome outcome,
                                                       ReasonCode reason,
                                                       List<AuthorisationDecision> decisions,
                                                       RepositoryRevision revision,
                                                       String roleId,
                                                       Instant now) {
        return new GroupedAuthorisationDecision(requestId, outcome, reason, decisions, revision, roleId, now);
    }

    private static ReasonCode mapPolicyIssue(PolicyValidationResult validation) {
        return validation.issues().stream().anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.UNSUPPORTED_STRATEGY)
                ? ReasonCode.UNSUPPORTED_BLOCKING_STRATEGY
                : validation.issues().stream().anyMatch(issue -> issue.code() == PolicyValidationIssue.Code.UNSUPPORTED_BOUNDARY)
                ? ReasonCode.UNSUPPORTED_BOUNDARY
                : ReasonCode.AUTHORITY_UNAVAILABLE;
    }
}