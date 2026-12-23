/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.util.Objects;
import java.util.Set;

/**
 * Immutable pair-loss qualification with explicit observing members and bounded reason code.
 *
 * @param condition confirmed loss, surviving member, insufficient evidence, or contradiction
 * @param observerIds configured Central observers contributing evidence
 * @param unresponsiveMemberIds members qualified unavailable
 * @param reasonCode safe machine-readable qualification outcome
 */
public record PairLossAssessment(PairLossCondition condition, Set<String> observerIds,
                                 Set<String> unresponsiveMemberIds, String reasonCode) {
    /**
     * Copies observer/member sets and validates the safe summary.
     *
     * @throws NullPointerException if a required value or set is null
     * @throws IllegalArgumentException if the reason is malformed or confirmed loss lacks two observers and both members
     */
    public PairLossAssessment {
        Objects.requireNonNull(condition, "condition");
        observerIds = Set.copyOf(Objects.requireNonNull(observerIds, "observerIds"));
        unresponsiveMemberIds = Set.copyOf(Objects.requireNonNull(unresponsiveMemberIds, "unresponsiveMemberIds"));
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("pair-loss reason code is malformed");
        }
        if (condition == PairLossCondition.CONFIRMED
                && (observerIds.size() < 2 || unresponsiveMemberIds.size() != 2)) {
            throw new IllegalArgumentException("confirmed pair loss requires two observers and both members");
        }
    }
}