/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
/**
 * Policy decision boundary for Central management operations under a supplied current repository snapshot.
 * Operation kinds are a closed internal value set rather than caller-provided strings; the returned grouped result
 * preserves the same per-item and all-items-required semantics used by local application authorization.
 */
@FunctionalInterface
public interface RepositoryOperationAuthorizer {
    /**
     * Evaluates the requested fixed management operation using the actor's selected Role and exact current revision.
     *
     * @param passport verified actor claims whose selected Role is evaluated
     * @param operation fixed repository operation kind
     * @param currentContent complete current repository policy
     * @param currentRevision established revision bound to that content
     * @return complete grouped decision, or null when current authority inputs are unavailable
     */
    GroupedAuthorisationDecision authorize(Passport passport, RepositoryOperation operation,
                                           PolicyRepositoryContent currentContent,
                                           RepositoryRevision currentRevision);
}