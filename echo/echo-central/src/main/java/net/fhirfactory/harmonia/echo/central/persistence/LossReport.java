/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Qualified PHI-safe record of independent recovery evidence and the exact persistence state it reconciled. */
public record LossReport(UUID reportId, UUID eventId, UUID originatingNodeId, UUID reconciliationId, LossBasis basis,
                         Instant evidenceObservedAt,
                         Instant verifiedAt, long attemptNumber, long reconciledThroughAttemptNumber,
                         DeliveryOutcome latestOutcome, Set<DeliveryOutcome> observedOutcomes) {
    /** Validates identifiers and snapshots the finite transaction outcome set without storing event content. */
    public LossReport {
        Objects.requireNonNull(reportId, "reportId");
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(originatingNodeId, "originatingNodeId");
        Objects.requireNonNull(reconciliationId, "reconciliationId");
        Objects.requireNonNull(basis, "basis");
        Objects.requireNonNull(evidenceObservedAt, "evidenceObservedAt");
        Objects.requireNonNull(verifiedAt, "verifiedAt");
        Objects.requireNonNull(latestOutcome, "latestOutcome");
        observedOutcomes = Set.copyOf(observedOutcomes);
        if (!OpaqueIdentifierPolicy.isSafe(reportId) || !OpaqueIdentifierPolicy.isSafe(eventId)
                || !OpaqueIdentifierPolicy.isSafe(originatingNodeId) || !OpaqueIdentifierPolicy.isSafe(reconciliationId)
                || reportId.equals(eventId) || reportId.equals(originatingNodeId)
                || reportId.equals(reconciliationId) || eventId.equals(originatingNodeId)
                || eventId.equals(reconciliationId) || originatingNodeId.equals(reconciliationId)
                || attemptNumber < 0 || reconciledThroughAttemptNumber < attemptNumber
                || basis != LossBasis.VERIFIED_NO_RECOVERABLE_COPY) {
            throw new IllegalArgumentException("qualified loss report fields are invalid");
        }
    }

    /** Builds a diagnostic from technical identities and enumerated outcomes only. */
    public String safeDiagnostic() {
        String outcomes = observedOutcomes.stream().map(Enum::name).sorted().collect(Collectors.joining(","));
        return "HARMONIA_ECHO_CONFIRMED_LOSS reportId=" + reportId + " eventId=" + eventId
                + " originatingNodeId=" + originatingNodeId + " reconciliationId=" + reconciliationId + " basis="
                + basis.name() + " attempt=" + attemptNumber
                + " reconciledThrough=" + reconciledThroughAttemptNumber + " latest=" + latestOutcome.name()
                + " observed=" + outcomes + " verifiedAt=" + verifiedAt;
    }
}