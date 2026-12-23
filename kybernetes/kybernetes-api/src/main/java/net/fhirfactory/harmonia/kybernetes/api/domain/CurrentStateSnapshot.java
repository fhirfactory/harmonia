/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Immutable Current-State projection with an explicit authority and validity
 * boundary. Cache presence alone never sets {@code authoritative}.
 *
 * @param stateEpoch monotonic snapshot epoch assigned by Central
 * @param capturedAt source time of the coherent snapshot
 * @param validUntil expiry of the authority/freshness proof
 * @param authoritative true only after a current authoritative read is established
 * @param observations qualified component reports included in the projection
 */
public record CurrentStateSnapshot(long stateEpoch, Instant capturedAt, Instant validUntil,
                                   boolean authoritative, List<ComponentObservation> observations) {
    /**
     * Copies observations and validates the snapshot's epoch and time interval. Duplicate canonical references are
     * rejected even when their incarnation values differ, so one coherent snapshot cannot count one live instance
     * more than once.
     *
     * @throws NullPointerException if required snapshot content is null
     * @throws IllegalArgumentException if the epoch or interval is invalid, or an instance identity is duplicated
     */
    public CurrentStateSnapshot {
        if (stateEpoch < 0) {
            throw new IllegalArgumentException("stateEpoch must not be negative");
        }
        Objects.requireNonNull(capturedAt, "capturedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        if (!validUntil.isAfter(capturedAt)) {
            throw new IllegalArgumentException("validUntil must be after capturedAt");
        }
        observations = List.copyOf(Objects.requireNonNull(observations, "observations"));
        Set<ComponentIdentity> identities = new HashSet<>();
        Set<SoftwareComponentInstanceReference> references = new HashSet<>();
        for (ComponentObservation observation : observations) {
            Objects.requireNonNull(observation, "observation");
            if (!identities.add(observation.identity()) || !references.add(observation.identity().reference())) {
                throw new IllegalArgumentException("snapshot contains duplicate component-instance identities");
            }
        }
    }

    /**
     * Returns whether the authoritative snapshot lease remains current at the supplied trusted time. Cached content
     * whose lease expired cannot be promoted to authority merely because it remains locally available.
     *
     * @param now trusted evaluation time
     * @return {@code true} only when the snapshot is authoritative and {@code capturedAt <= now < validUntil}
     * @throws NullPointerException if {@code now} is null
     */
    public boolean isCurrentAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return authoritative && !now.isBefore(capturedAt) && now.isBefore(validUntil);
    }
}