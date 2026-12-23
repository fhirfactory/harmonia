/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

/** Distinguishes confirmed pair loss from a survivor and from insufficient or contradictory probes. */
public enum PairLossCondition {
    /** Both configured members are unavailable and at least two Central observers corroborate the complete pair. */
    CONFIRMED,
    /** At least one member remains functional; this is degradation, not pair loss. */
    SURVIVOR_DEGRADED,
    /** Probe coverage or qualification is insufficient to establish either loss or a survivor. */
    INSUFFICIENT,
    /** Current observers disagree about member state, role, or timeline. */
    CONTRADICTORY
}