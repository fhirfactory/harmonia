/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.authorisation;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
/**
 * Checked boundary exception raised when the aggregate authorisation result does not permit progression.
 * It retains the structured non-permit decision so the host can select a safe response without parsing a
 * message or losing the underlying reason; exception text intentionally contains no request or clinical data.
 */
public final class OperationNotPermittedException extends Exception {
    private final GroupedAuthorisationDecision decision;

    /**
     * Builds an enforcement failure only from a non-permit result.
     *
     * @param decision complete grouped decision that withheld the operation
     * @throws NullPointerException if the decision is {@code null}
     * @throws IllegalArgumentException if the supplied decision is a permit
     */
    public OperationNotPermittedException(GroupedAuthorisationDecision decision) {
        super("Themis did not permit the governed operation: " + Objects.requireNonNull(decision, "decision").reason());
        if (decision.permits()) {
            throw new IllegalArgumentException("a permitted decision cannot reject an operation");
        }
        this.decision = decision;
    }

    /**
     * Returns the structured result responsible for stopping the operation.
     *
     * @return non-permit grouped decision, including per-item outcomes and safe reason
     */
    public GroupedAuthorisationDecision decision() {
        return decision;
    }
}