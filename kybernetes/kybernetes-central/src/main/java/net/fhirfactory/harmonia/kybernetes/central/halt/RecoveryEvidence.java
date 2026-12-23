/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;

/**
 * Current, qualified inputs required before a database-independent halt may be cleared.
 *
 * @param writerEvidence current PostgreSQL primary evidence
 * @param essentialServicesFunctional whether all required essential-service conditions are met
 * @param themisIntegrityVerified whether host-local Themis authority is current and intact
 * @param currentControlAuthority whether the verified control snapshot is authoritative
 * @param controlState verified global control state
 * @param controlEpoch source control epoch
 * @param stateEpoch source state epoch
 * @param verifiedAt time the composite recovery check completed
 * @param validUntil latest time this evidence can be used
 * @param observerIds independent Central observers corroborating the recovery
 */
public record RecoveryEvidence(DatabaseMemberEvidence writerEvidence, boolean essentialServicesFunctional,
                              boolean themisIntegrityVerified, boolean currentControlAuthority,
                              ControlState controlState, long controlEpoch, long stateEpoch,
                              Instant verifiedAt, Instant validUntil, Set<String> observerIds) {
    /**
     * Validates the recovery proof envelope without manufacturing the underlying checks.
     *
     * @throws NullPointerException if required values or observer set are null
     * @throws IllegalArgumentException if epochs, interval, or observer identities are invalid
     */
    public RecoveryEvidence {
        Objects.requireNonNull(writerEvidence, "writerEvidence");
        Objects.requireNonNull(controlState, "controlState");
        Objects.requireNonNull(verifiedAt, "verifiedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        observerIds = Set.copyOf(Objects.requireNonNull(observerIds, "observerIds"));
        if (controlEpoch < 1 || stateEpoch < 0 || !validUntil.isAfter(verifiedAt)
                || observerIds.isEmpty() || observerIds.stream()
                .anyMatch(observer -> observer == null
                || !observer.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}"))) {
            throw new IllegalArgumentException("recovery evidence is malformed");
        }
    }

    /**
     * Requires a current, writable primary and every independent recovery prerequisite.
     *
     * @param now trusted evaluation time
     * @return true only while all recovery evidence remains current and the durable control state is {@code NONE}
     * @throws NullPointerException if {@code now} is null
     */
    public boolean isQualifiedAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return currentControlAuthority && controlState == ControlState.NONE && essentialServicesFunctional
                && themisIntegrityVerified && writerEvidence.authoritativeWriter()
                && observerIds.size() >= 2 && writerEvidence.isCurrentAt(now)
                && !verifiedAt.isAfter(now) && validUntil.isAfter(now);
    }
}