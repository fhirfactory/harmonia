/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;

/**
 * One coherent authoritative read of the effective target and global control state.
 *
 * @param targetRevision selected immutable target revision, or null when no target is active
 * @param target decoded immutable target content corresponding to that revision
 * @param controlState durable global restriction
 * @param controlEpoch current target/control authority epoch
 * @param readAt successful source read time
 * @param validUntil latest time this authority snapshot may be used
 */
public record TargetAuthoritySnapshot(Long targetRevision, OperationalTargetState target,
                                      ControlState controlState, long controlEpoch,
                                      Instant readAt, Instant validUntil) {
    /**
     * Validates target/revision correspondence and the short authority-read lease.
     *
     * @throws NullPointerException if control state or a time is null
     * @throws IllegalArgumentException if revision/content correspondence, epoch, or validity interval is invalid
     */
    public TargetAuthoritySnapshot {
        if ((targetRevision == null) != (target == null)
                || targetRevision != null && targetRevision < 1 || controlEpoch < 1) {
            throw new IllegalArgumentException("target authority snapshot is malformed");
        }
        Objects.requireNonNull(controlState, "controlState");
        Objects.requireNonNull(readAt, "readAt");
        Objects.requireNonNull(validUntil, "validUntil");
        if (!validUntil.isAfter(readAt)) {
            throw new IllegalArgumentException("validUntil must be after readAt");
        }
    }
}