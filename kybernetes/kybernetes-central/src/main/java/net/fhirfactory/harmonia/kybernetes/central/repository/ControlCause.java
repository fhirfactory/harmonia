/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One unresolved, authoritative cause of the current restrictive control state (HCRL software-0.0.2 DR-8.3).
 *
 * <p><b>Why causes are recorded.</b> A hold is cleared automatically only when current, qualified evidence shows
 * that the condition which caused it has resolved. That requires knowing the condition. Each cause is stored in
 * PostgreSQL in the same transaction that advanced the control epoch for it, so the cause and the authoritative
 * control decision always correspond.</p>
 *
 * <p><b>Epoch binding.</b> {@link #controlEpoch()} is the epoch at which the cause was last asserted. Every new or
 * re-asserted cause advances the epoch, so recovery verified against an earlier epoch is rejected as stale when it
 * attempts to clear. {@link #assertedAt()} is the authoritative instant of that assertion; resolution evidence must
 * be observed strictly after it.</p>
 *
 * @param causeId stable identity of the cause (the idempotency key of the request that first recorded it)
 * @param controlEpoch control epoch at which the cause was last asserted
 * @param source authority that asserted the cause
 * @param reasonCode bounded, non-sensitive reason code supplied by that authority
 * @param recordedBy attributable actor identity of the recording component or operator
 * @param assertedAt authoritative instant of the latest assertion
 */
public record ControlCause(UUID causeId, long controlEpoch, Source source, String reasonCode, String recordedBy,
                           Instant assertedAt) {
    /** Authority that asserted a restriction cause. */
    public enum Source {
        /** Themis Central via the {@code ControlSignalSink} boundary. */
        THEMIS,
        /** A Themis-authorised operator via the global-hold OAM operation. */
        OPERATOR
    }

    /**
     * Validates identity, epoch and the bounded reason vocabulary. A cause is historical attribution within the active
     * restriction interval; it is not itself proof that the represented condition remains present or has resolved.
     *
     * @throws NullPointerException if any required field is null
     * @throws IllegalArgumentException if the epoch or reason-code syntax is invalid
     */
    public ControlCause {
        Objects.requireNonNull(causeId, "causeId");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(reasonCode, "reasonCode");
        Objects.requireNonNull(recordedBy, "recordedBy");
        Objects.requireNonNull(assertedAt, "assertedAt");
        if (controlEpoch < 1 || !reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("control cause is malformed");
        }
    }
}
