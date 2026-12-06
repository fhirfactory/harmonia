/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/** A decision result with safe reason, effective revision and selected Role provenance. */
public record AuthorisationDecision(
        DecisionOutcome outcome,
        ReasonCode reason,
        RepositoryRevision repositoryRevision,
        String selectedRoleId,
        Instant decidedAt) {
    /** Validates a complete decision envelope; absent repository authority stays explicit. */
    public AuthorisationDecision {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(decidedAt, "decidedAt");
        if (outcome == DecisionOutcome.PERMIT && (repositoryRevision == null || selectedRoleId == null)) {
            throw new IllegalArgumentException("PERMIT requires repository revision and selected Role");
        }
    }

    /** Returns the effective repository revision when established. */
    public Optional<RepositoryRevision> effectiveRevision() {
        return Optional.ofNullable(repositoryRevision);
    }

    /** Returns the selected Role identifier when established. */
    public Optional<String> selectedRole() {
        return Optional.ofNullable(selectedRoleId);
    }

    /** {@return whether the result authorises progression.} */
    public boolean permits() {
        return outcome == DecisionOutcome.PERMIT;
    }
}