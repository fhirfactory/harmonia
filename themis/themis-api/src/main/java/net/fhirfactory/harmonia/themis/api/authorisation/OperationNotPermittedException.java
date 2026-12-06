/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.authorisation;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;

/** Safe enforcement exception retaining the non-permit decision for the host. */
public final class OperationNotPermittedException extends Exception {
    private final GroupedAuthorisationDecision decision;

    public OperationNotPermittedException(GroupedAuthorisationDecision decision) {
        super("Themis did not permit the governed operation: " + Objects.requireNonNull(decision, "decision").reason());
        if (decision.permits()) {
            throw new IllegalArgumentException("a permitted decision cannot reject an operation");
        }
        this.decision = decision;
    }

    /** Returns the complete decision that withheld the host operation. */
    public GroupedAuthorisationDecision decision() {
        return decision;
    }
}