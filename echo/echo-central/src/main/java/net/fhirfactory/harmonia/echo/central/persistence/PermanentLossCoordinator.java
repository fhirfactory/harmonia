/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;

/** Gates loss disposition on independent reconciliation, retained evidence and at least one successful report channel. */
final class PermanentLossCoordinator {
    private static final int MAX_AUTOMATIC_EMISSION_ATTEMPTS = 3;
    private final LossEvidenceVerifier evidenceVerifier;
    private final PersistenceAttemptListener primaryChannel;
    private final LossReportChannel essentialAlternate;
    private final BoundedLossReportRegister reportRegister;
    private final Clock clock;

    /** Configures primary/alternate reporting and bounded evidence retention for one Central writer. */
    PermanentLossCoordinator(LossEvidenceVerifier evidenceVerifier, PersistenceAttemptListener primaryChannel,
                             LossReportChannel essentialAlternate, BoundedLossReportRegister reportRegister,
                             Clock clock) {
        this.evidenceVerifier = Objects.requireNonNull(evidenceVerifier, "evidenceVerifier");
        this.primaryChannel = Objects.requireNonNull(primaryChannel, "primaryChannel");
        this.essentialAlternate = Objects.requireNonNull(essentialAlternate, "essentialAlternate");
        this.reportRegister = Objects.requireNonNull(reportRegister, "reportRegister");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Returns a disposition only when current evidence qualifies it and a reporting channel emitted it; automatic
     * dispatch reserves at most three channel rounds per retained report. An emitted report can be reused for a
     * newly admitted replay, but every such terminal timestamp comes from the current assessment after its latest
     * persistence attempt. An evicted report can be recreated only for a new responsibility, so replay can cause
     * bounded duplicates without creating a report loop.
     *
     * @param evidence current independent evidence for the event
     * @param currentState current persistence-attempt state for the event
     * @param automatic whether this call was triggered by the writer's automatic reconciliation path
     * @param notBefore latest recorded attempt time for this responsibility, when one exists
     * @return the stable report and current terminal assessment time after successful channel emission, or
     *         {@code null} while qualification or emission remains unresolved
     */
    LossDisposition confirm(LossEvidence evidence, PersistenceEventStatus currentState, boolean automatic,
                            Optional<Instant> notBefore) {
        Objects.requireNonNull(notBefore, "notBefore");
        Optional<LossReport> retained = reportRegister.find(evidence.eventId());
        if (automatic && retained.isPresent() && !reportRegister.emitted(evidence.eventId())
                && reportRegister.automaticEmissionAttempts(evidence.eventId()) >= MAX_AUTOMATIC_EMISSION_ATTEMPTS) {
            return null;
        }
        Optional<LossEvidenceAssessment> assessment;
        try {
            assessment = evidenceVerifier.assess(evidence, currentState);
        } catch (RuntimeException unavailable) {
            return null;
        }
        if (assessment == null || assessment.isEmpty()) {
            return null;
        }
        LossEvidenceAssessment verified = assessment.get();
        if (!evidence.eventId().equals(currentState.eventId())
                || verified.basis() != LossBasis.VERIFIED_NO_RECOVERABLE_COPY
                || verified.reconciledThroughAttemptNumber() < currentState.attemptNumber()
                || verified.verifiedAt().isBefore(evidence.observedAt())
                || notBefore.filter(verified.verifiedAt()::isBefore).isPresent()
                || verified.verifiedAt().isAfter(clock.instant())) {
            return null;
        }
        if (retained.isPresent() && reportRegister.emitted(evidence.eventId())) {
            return new LossDisposition(retained.orElseThrow(), verified.verifiedAt());
        }
        LossReport report;
        try {
            UUID reconciliationId = retained.map(LossReport::reconciliationId)
                    .orElseGet(() -> generateDistinct(evidence.eventId(), currentState.originatingNodeId()));
            UUID reportId = retained.map(LossReport::reportId).orElseGet(
                    () -> generateDistinct(evidence.eventId(), currentState.originatingNodeId(), reconciliationId));
            LossReport candidate = new LossReport(reportId, evidence.eventId(), currentState.originatingNodeId(),
                    reconciliationId, verified.basis(), evidence.observedAt(), verified.verifiedAt(),
                    currentState.attemptNumber(), verified.reconciledThroughAttemptNumber(),
                    currentState.latestOutcome(), currentState.observedOutcomes());
            if (retained.isPresent()) {
                report = reportRegister.refreshUnemitted(candidate).orElse(null);
            } else {
                report = reportRegister.retainOrGet(candidate).orElse(null);
            }
        } catch (RuntimeException invalidEvidence) {
            return null;
        }
        if (report == null) {
            return null;
        }
        if (reportRegister.emitted(evidence.eventId())) {
            return new LossDisposition(report, verified.verifiedAt());
        }
        if (automatic && !reportRegister.tryBeginAutomaticEmissionAttempt(evidence.eventId(),
                MAX_AUTOMATIC_EMISSION_ATTEMPTS)) {
            return null;
        }
        boolean emitted = false;
        try {
            emitted = primaryChannel.onLossReport(report);
        } catch (RuntimeException unavailable) {
            // The alternate remains independent of the primary observer.
        }
        if (!emitted) {
            try {
                emitted = essentialAlternate.emit(report);
            } catch (RuntimeException unavailable) {
                emitted = false;
            }
        }
        if (emitted && reportRegister.markEmitted(evidence.eventId())) {
            return new LossDisposition(report, verified.verifiedAt());
        }
        return null;
    }

    /** Exposes retained qualification records without leaking event payloads. */
    java.util.List<LossReport> reports() {
        return reportRegister.snapshot();
    }

    /** Discards an unemitted candidate when a subsequent durable commit resolves the pending responsibility. */
    void forgetUnemitted(UUID eventId) {
        reportRegister.removeUnemitted(eventId);
    }

    private static UUID generateDistinct(UUID... identities) {
        for (int attempt = 0; attempt < 32; attempt++) {
            UUID candidate = OpaqueIdentifierPolicy.generate();
            if (java.util.Arrays.stream(identities).noneMatch(candidate::equals)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Central reconciliation identity generation did not complete");
    }
}
