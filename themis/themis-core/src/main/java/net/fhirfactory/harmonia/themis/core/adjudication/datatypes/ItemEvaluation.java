/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
/**
 * Internal outcome of comparing one complete policy item with one request item. It carries no request data,
 * only the decision category and safe reason required by the shared PDP to continue or stop evaluation.
 */
public record ItemEvaluation(DecisionOutcome outcome, ReasonCode reason) {
    /**
     * Requires explicit outcome and reason so internal adjudication cannot encode absence as a decision.
     *
     * @param outcome item-level permit or non-permit classification
     * @param reason safe, stable explanation code
     * @throws NullPointerException if either value is {@code null}
     */
    public ItemEvaluation {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(reason, "reason");
    }
}