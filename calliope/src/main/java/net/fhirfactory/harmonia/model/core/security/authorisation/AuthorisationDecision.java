/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Immutable result of one local authorisation evaluation, including its non-sensitive reason and the
 * repository revision and selected Role that support a permit. The Core adjudicator creates these
 * values after request-fact and policy checks; an absent revision or Role is retained for non-permit
 * outcomes rather than replaced with inferred authority. A permit is valid only when both authority
 * references are present, while every other outcome remains non-permitting.
 */
public record AuthorisationDecision(
        DecisionOutcome outcome,
        ReasonCode reason,
        RepositoryRevision repositoryRevision,
        String selectedRoleId,
        Instant decidedAt) {
    /**
     * Validates the decision invariants without manufacturing authority for an incomplete result.
     *
     * @param outcome explicit permit or non-permit classification
     * @param reason safe reason code associated with the outcome
     * @param repositoryRevision revision used for the decision, or {@code null} if none was established
     * @param selectedRoleId selected Role identifier, or {@code null} if none was established
     * @param decidedAt time at which the decision was made
     * @throws NullPointerException if outcome, reason, or decision time is absent
     * @throws IllegalArgumentException if a permit lacks its repository revision or selected Role
     */
    public AuthorisationDecision {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(decidedAt, "decidedAt");
        if (outcome == DecisionOutcome.PERMIT && (repositoryRevision == null || selectedRoleId == null)) {
            throw new IllegalArgumentException("PERMIT requires repository revision and selected Role");
        }
    }

    /**
     * Returns the repository revision that grounded the decision when authority was established.
     * Non-permit outcomes may have no revision, so callers must handle an empty result explicitly.
     *
     * @return the effective revision, or empty when no revision was established
     */
    public Optional<RepositoryRevision> effectiveRevision() {
        return Optional.ofNullable(repositoryRevision);
    }

    /**
     * Returns the identifier of the single Role selected for this decision, if one was established.
     * This provenance value does not itself establish that the decision permits the operation.
     *
     * @return the selected Role identifier, or empty when no Role was established
     */
    public Optional<String> selectedRole() {
        return Optional.ofNullable(selectedRoleId);
    }

    /**
     * Reports whether this result is the sole permitting outcome; every other outcome must be treated
     * as a stop by the governed caller.
     *
     * @return {@code true} only when the outcome is {@link DecisionOutcome#PERMIT}
     */
    public boolean permits() {
        return outcome == DecisionOutcome.PERMIT;
    }
}