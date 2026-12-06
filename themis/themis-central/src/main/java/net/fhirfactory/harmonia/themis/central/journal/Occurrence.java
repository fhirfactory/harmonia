/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.journal;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
/**
 * Immutable attributable source occurrence retained for restricted Bootstrap/Recovery operations. The record carries
 * identity, original time, operation context and a bounded outcome code without asserting authoritative Kleio
 * AuditEvent standing; it preserves evidence for later reconciliation and must not be used to represent clinical data.
 */
public record Occurrence(
        UUID occurrenceId,
        Instant originalTime,
        String actorIdentity,
        String context,
        String outcomeCode) {
    /**
     * Requires complete attributable facts and bounded text before the journal serializes this occurrence.
     *
     * @param occurrenceId unique identifier for this source occurrence
     * @param originalTime time the operation occurred, not replay time
     * @param actorIdentity verified actor identifier
     * @param context bounded non-sensitive operation context
     * @param outcomeCode bounded non-sensitive result code
     * @throws NullPointerException if a required fact is {@code null}
     * @throws IllegalArgumentException if text facts are blank or exceed the configured size limit
     */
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