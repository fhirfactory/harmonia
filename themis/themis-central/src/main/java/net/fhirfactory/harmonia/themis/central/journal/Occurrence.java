/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.journal;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Durable source occurrence required for restricted bootstrap/recovery evidence. */
public record Occurrence(
        UUID occurrenceId,
        Instant originalTime,
        String actorIdentity,
        String context,
        String outcomeCode) {
    /** Requires attributable recovery facts without implying Kleio AuditEvent standing. */
    public Occurrence {
        Objects.requireNonNull(occurrenceId, "occurrenceId");
        Objects.requireNonNull(originalTime, "originalTime");
        requireText(actorIdentity, "actorIdentity");
        requireText(context, "context");
        requireText(outcomeCode, "outcomeCode");
    }

    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > 16_384) {
            throw new IllegalArgumentException(field + " must be non-blank and within the configured size bound");
        }
    }
}