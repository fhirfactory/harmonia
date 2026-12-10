/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Opaque reference to independently established recovery evidence for one admitted event. */
public record LossEvidence(UUID eventId, UUID evidenceId, Instant observedAt) {
    /** Requires distinct opaque UUIDv4 references and an attributable evidence observation time. */
    public LossEvidence {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(evidenceId, "evidenceId");
        Objects.requireNonNull(observedAt, "observedAt");
        if (eventId.version() != 4 || evidenceId.version() != 4 || eventId.equals(evidenceId)) {
            throw new IllegalArgumentException("loss evidence requires distinct opaque UUIDv4 identities");
        }
    }
}