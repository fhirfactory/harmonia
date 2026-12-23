/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Immutable per-event write-attempt observation; a replay receives a distinct attempt identity. */
public record PersistenceAttempt(UUID attemptId, UUID eventId, long attemptNumber,
                                 DeliveryOutcome outcome, Instant observedAt) {
    /** Validates the bounded identities and restricts values to persistence or evidence outcomes. */
    public PersistenceAttempt {
        Objects.requireNonNull(attemptId, "attemptId");
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(observedAt, "observedAt");
        if (attemptId.version() != 4 || eventId.version() != 4 || attemptNumber < 1
                || !switch (outcome) {
                    case PENDING, COMMITTED, ROLLED_BACK, INDETERMINATE, CONFIRMED_LOSS -> true;
                    default -> false;
                }) {
            throw new IllegalArgumentException("persistence attempt has an invalid identity, number or outcome");
        }
    }
}