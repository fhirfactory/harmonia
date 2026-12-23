/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;

/**
 * Carries one local grouped decision with the optional retrieval boundary from the authority snapshot that produced
 * it. A scope cannot accompany a denial or indeterminate result. Conversely, an empty scope does not turn a permit
 * into usable Retrieval authority; the Retrieval caller must fail closed when it requires a scope and none is present.
 */
public record ScopedAuthorisationDecision(
        GroupedAuthorisationDecision decision,
        Optional<RoleRetrievalScope> retrievalScope) {
    /** Enforces that a non-permitting result cannot carry data-selection authority. */
    public ScopedAuthorisationDecision {
        Objects.requireNonNull(decision, "decision");
        retrievalScope = Objects.requireNonNull(retrievalScope, "retrievalScope");
        if (decision.outcome() != DecisionOutcome.PERMIT && retrievalScope.isPresent()) {
            throw new IllegalArgumentException("retrieval scope requires a permitting decision");
        }
    }
}