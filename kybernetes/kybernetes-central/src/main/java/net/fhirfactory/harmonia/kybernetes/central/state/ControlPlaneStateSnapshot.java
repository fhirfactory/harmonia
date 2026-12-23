/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.state;

import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetAuthoritySnapshot;

/**
 * Coherent PostgreSQL snapshot of the effective target, current observations and control state.
 *
 * @param authority effective target and durable control authority read in one transaction
 * @param currentState participant observations and state epoch from that same read
 * @param readAt start time used to bind all source freshness leases
 */
public record ControlPlaneStateSnapshot(TargetAuthoritySnapshot authority, CurrentStateSnapshot currentState,
                                        Instant readAt) {
    /**
     * Validates matching authoritative read times and freshness proofs.
     *
     * @throws NullPointerException if a required member is null
     * @throws IllegalArgumentException if read times or authority leases do not describe one authoritative snapshot
     */
    public ControlPlaneStateSnapshot {
        Objects.requireNonNull(authority, "authority");
        Objects.requireNonNull(currentState, "currentState");
        Objects.requireNonNull(readAt, "readAt");
        if (!authority.readAt().equals(readAt) || !currentState.capturedAt().equals(readAt)
                || !authority.validUntil().equals(currentState.validUntil())
                || !currentState.authoritative()) {
            throw new IllegalArgumentException("control-plane snapshot is not one coherent authoritative read");
        }
    }
}