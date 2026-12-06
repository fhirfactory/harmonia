/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.authorisation;

import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;

/** Applies Themis outcomes at the boundary owned by the calling component. */
public final class GovernedOperationEnforcer {
    /** Runs the action only for PERMIT and preserves every other outcome as a denial exception. */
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