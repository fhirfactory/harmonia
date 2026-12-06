/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/** Preserves each request-item result while exposing one fail-closed group outcome. */
public record GroupedAuthorisationDecision(
        UUID requestId,
        DecisionOutcome outcome,
        ReasonCode reason,
        List<AuthorisationDecision> itemDecisions,
        RepositoryRevision repositoryRevision,
        String selectedRoleId,
        Instant decidedAt) {
    /** Copies item outcomes and prevents an incomplete group from claiming PERMIT. */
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

    /** {@return whether the entire grouped operation may proceed.} */
    public boolean permits() {
        return outcome == DecisionOutcome.PERMIT;
    }
}