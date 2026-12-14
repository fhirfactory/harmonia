/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.control;

import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;

/** Host integration boundary for independently verifying every essential service before clearing a hold. */
@FunctionalInterface
public interface ControlRecoveryVerifier {
    /**
     * Verifies a fresh authoritative target/state snapshot plus Themis, Echo delivery/persistence and Central health.
     * Implementations must return false on missing or uncertain evidence.
     *
     * @param snapshot coherent current-writer snapshot
     * @return true only when the complete accepted recovery contract is verified
     */
    boolean isVerified(ControlPlaneStateSnapshot snapshot);
}