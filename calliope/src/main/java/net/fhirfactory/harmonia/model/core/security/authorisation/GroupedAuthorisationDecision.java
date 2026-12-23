/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Aggregate result for a grouped request that retains each item decision alongside the overall outcome.
 * The Core authoriser can therefore report which checks failed without weakening the all-items-required
 * rule: a group permit requires a non-empty set of permitting item results and one established revision
 * and Role. Callers must use the aggregate outcome for progression, not infer permission from a subset.
 */
public record GroupedAuthorisationDecision(
        UUID requestId,
        DecisionOutcome outcome,
        ReasonCode reason,
        List<AuthorisationDecision> itemDecisions,
        RepositoryRevision repositoryRevision,
        String selectedRoleId,
        Instant decidedAt) {
    /**
     * Freezes item results and prevents an incomplete or mixed-authority group from claiming permission.
     *
     * @param requestId identifier of the grouped request being answered
     * @param outcome aggregate result; only {@link DecisionOutcome#PERMIT} allows progression
     * @param reason safe reason code for the aggregate result
     * @param itemDecisions individual result for each submitted item
     * @param repositoryRevision common revision supporting a permit, or {@code null} otherwise
     * @param selectedRoleId common selected Role identifier, or {@code null} otherwise
     * @param decidedAt time at which the aggregate decision was made
     * @throws NullPointerException if a required field or the item list is absent
     * @throws IllegalArgumentException if a permit has no items, any item does not permit, or authority is absent
     */
    public GroupedAuthorisationDecision {
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(reason, "reason");
        itemDecisions = List.copyOf(Objects.requireNonNull(itemDecisions, "itemDecisions"));
        Objects.requireNonNull(decidedAt, "decidedAt");
        if (outcome == DecisionOutcome.PERMIT
                && (itemDecisions.isEmpty()
                || itemDecisions.stream().anyMatch(decision -> !decision.permits())
                || repositoryRevision == null || selectedRoleId == null)) {
            throw new IllegalArgumentException("PERMIT requires every item to permit under one established authority");
        }
    }

    /**
     * Reports whether the complete grouped operation may proceed under its aggregate decision.
     *
     * @return {@code true} only when the aggregate outcome is {@link DecisionOutcome#PERMIT}
     */
    public boolean permits() {
        return outcome == DecisionOutcome.PERMIT;
    }
}