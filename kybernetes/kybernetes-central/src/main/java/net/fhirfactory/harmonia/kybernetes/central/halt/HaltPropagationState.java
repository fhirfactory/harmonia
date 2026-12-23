/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.util.Objects;
import java.util.Set;

/**
 * Transient coordinator view; unconfirmed recipients are never described as having received enforcement.
 *
 * @param halted whether this Central's transient pair-loss halt remains active
 * @param haltEpoch current directive epoch
 * @param pairCondition latest independent pair-loss qualification
 * @param directiveAction latest HALT/CLEAR action, or {@code NONE}
 * @param knownRecipientIds recipients observed in Current-State
 * @param unconfirmedRecipientIds recipients without a delivery acknowledgement
 * @param reasonCode bounded status reason
 */
public record HaltPropagationState(boolean halted, long haltEpoch, PairLossCondition pairCondition,
                                   String directiveAction, Set<String> knownRecipientIds,
                                   Set<String> unconfirmedRecipientIds, String reasonCode) {
    /**
     * Copies identity sets and validates bounded status codes.
     *
     * @throws NullPointerException if a required field or recipient set is null
     * @throws IllegalArgumentException if epochs, reason, action, or recipient subset is invalid
     */
    public HaltPropagationState {
        Objects.requireNonNull(pairCondition, "pairCondition");
        Objects.requireNonNull(directiveAction, "directiveAction");
        knownRecipientIds = Set.copyOf(Objects.requireNonNull(knownRecipientIds, "knownRecipientIds"));
        unconfirmedRecipientIds = Set.copyOf(
                Objects.requireNonNull(unconfirmedRecipientIds, "unconfirmedRecipientIds"));
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (haltEpoch < 0 || !directiveAction.matches("[A-Z_]{1,32}")
                || !reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")
                || !knownRecipientIds.containsAll(unconfirmedRecipientIds)) {
            throw new IllegalArgumentException("halt propagation state is malformed");
        }
    }
}