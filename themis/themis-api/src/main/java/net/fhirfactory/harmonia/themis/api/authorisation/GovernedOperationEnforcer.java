/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.authorisation;

import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
/**
 * Applies Themis' aggregate result at the application operation boundary owned by the caller. It makes
 * the permit check explicit and keeps non-permit reasons available through a safe checked exception;
 * it does not evaluate policy, obtain authority, or replace the host's surrounding transaction semantics.
 */
public final class GovernedOperationEnforcer {
    /**
     * Executes the supplied operation only after an aggregate {@code PERMIT}; all other outcomes stop before
     * the action is invoked, so the caller can place this guard immediately around the governed side effect.
     *
     * @param decision aggregate decision for the operation being guarded
     * @param action side effect to invoke only when permitted
     * @param <T> result type returned by the guarded action
     * @return the action result when the decision permits
     * @throws NullPointerException if the decision or action is {@code null}
     * @throws OperationNotPermittedException if the decision is any non-permit outcome
     */
    public <T> T execute(GroupedAuthorisationDecision decision, Supplier<T> action)
            throws OperationNotPermittedException {
        Objects.requireNonNull(decision, "decision");
        Objects.requireNonNull(action, "action");
        if (!decision.permits()) {
            throw new OperationNotPermittedException(decision);
        }
        return action.get();
    }
}