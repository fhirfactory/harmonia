/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication;

import java.util.List;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.SecurityContext;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.themis.core.adjudication.datatypes.ItemEvaluation;
/**
 * Evaluates one policy item as a complete concern-and-privilege unit under the accepted additive R1/R2
 * semantics. Alternatives within each selector set use OR, while each context dimension and the trusted
 * requirement checks must all hold; unsupported boundaries and blocking strategies remain explicit
 * non-permit results rather than being ignored or approximated.
 */
public final class CompleteItemAdjudicator {
    /**
     * Evaluates the item's complete concern and privilege collections against one validated request item.
     * A permit requires both a matching concern and a matching privilege; malformed empty policy is not a grant.
     *
     * @param item complete policy decision unit to evaluate
     * @param request request facts already checked by the trusted-fact validator
     * @return explicit permit, deny, invalid-request or unsupported-policy result with a safe reason
     */
    public ItemEvaluation evaluate(AuthorisationProfileItem item, AuthorisationRequestItem request) {
        return evaluate(item, request, null);
    }

    /** Called only after validating host facts. No part of a second item can supply a missing restriction. */
    ItemEvaluation evaluate(AuthorisationProfileItem item, AuthorisationRequestItem request, String invocation) {
        if (item == null || request == null || item.securityConcerns().isEmpty() || item.grantedPrivileges().isEmpty()) {
            return new ItemEvaluation(DecisionOutcome.INVALID_REQUEST, ReasonCode.INVALID_REQUEST);
        }
        if (item.strategy() != AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING) {
            return new ItemEvaluation(DecisionOutcome.UNSUPPORTED_POLICY, ReasonCode.UNSUPPORTED_BLOCKING_STRATEGY);
        }
        if (hasUnsupportedBoundary(item)) {
            return new ItemEvaluation(DecisionOutcome.UNSUPPORTED_POLICY, ReasonCode.UNSUPPORTED_BOUNDARY);
        }
        // An old unrestricted item is valid only within its original scope.
        if (item.interactionContexts().isEmpty() ? requiresPurpose(invocation)
                : invocation == null || !item.interactionContexts().contains(invocation)) {
            return new ItemEvaluation(DecisionOutcome.DENY, ReasonCode.NO_COMPLETE_GRANT);
        }
        boolean concernMatches = item.securityConcerns().stream().anyMatch(concern -> concernMatches(concern, request));
        boolean privilegeMatches = item.grantedPrivileges().stream()
                .anyMatch(privilege -> contextMatches(privilege, request));
        if (concernMatches && privilegeMatches) {
            return new ItemEvaluation(DecisionOutcome.PERMIT, ReasonCode.PERMITTED);
        }
        return new ItemEvaluation(DecisionOutcome.DENY, ReasonCode.NO_COMPLETE_GRANT);
    }

    /** Legacy unrestricted items cannot acquire newly differentiated purposes. */
    static boolean requiresPurpose(String invocation) {
        return invocation != null && (invocation.startsWith("kleio.")
                || invocation.equals("kybernetes.themis-integrity.report"));
    }

    private static boolean concernMatches(AuthorisationConcern concern, AuthorisationRequestItem request) {
        if (!contextMatches(concern, request)) {
            return false;
        }
        List<Topic> requirements = request.dataSecurityRequirements();
        for (Topic requirement : requirements) {
            if (!matchesAny(concern.supportedSecurityRequirements(), requirement)) {
                return false;
            }
        }
        return true;
    }

    private static boolean contextMatches(SecurityContext context, AuthorisationRequestItem request) {
        return context.hasSupportedR1R2Boundaries()
                && context.matchesInformation(request.targetIUConcept())
                && context.matchesFunction(request.requestedFunction());
    }

    private static boolean matchesAny(List<TopicMask> masks, Topic topic) {
        return masks.stream().anyMatch(mask -> mask.matches(topic));
    }

    private static boolean hasUnsupportedBoundary(AuthorisationProfileItem item) {
        return item.securityConcerns().stream().anyMatch(context -> !context.hasSupportedR1R2Boundaries())
                || item.grantedPrivileges().stream().anyMatch(context -> !context.hasSupportedR1R2Boundaries());
    }
}