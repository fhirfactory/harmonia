/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Explicit component-only recovery witness; it models independent facts and never stands in for live storage evidence. */
public final class FixtureRecoveryWitness implements LossEvidenceVerifier {
    private final Facts facts;

    /** Binds one immutable fixture evidence record to its event, origin, observed outcomes and reconciliation watermark. */
    public FixtureRecoveryWitness(Facts facts) {
        this.facts = Objects.requireNonNull(facts, "facts");
    }

    @Override
    public Optional<LossEvidenceAssessment> assess(LossEvidence evidence, PersistenceEventStatus currentState) {
        if (!facts.eventId().equals(evidence.eventId()) || !facts.eventId().equals(currentState.eventId())
                || !facts.originatingNodeId().equals(currentState.originatingNodeId())
                || !facts.evidenceId().equals(evidence.evidenceId())
                || !facts.observedAt().equals(evidence.observedAt())) {
            return Optional.empty();
        }
        LossBasis basis;
        if (currentState.latestOutcome() == DeliveryOutcome.COMMITTED) {
            basis = LossBasis.RECOVERABLE_COPY_PRESENT;
        } else if (facts.indeterminateUnreconciled()
                || currentState.observedOutcomes().contains(DeliveryOutcome.INDETERMINATE)
                && facts.reconciledThroughAttemptNumber() < currentState.attemptNumber()) {
            basis = LossBasis.INDETERMINATE_UNRECONCILED;
        } else if (facts.temporaryInfrastructureImpairment()) {
            basis = LossBasis.TEMPORARY_INFRASTRUCTURE_IMPAIRMENT;
        } else if (facts.retryExhausted()) {
            basis = LossBasis.RETRY_EXHAUSTION;
        } else if (facts.recoverableCopyPresent()) {
            basis = LossBasis.RECOVERABLE_COPY_PRESENT;
        } else if (!facts.authoritativeRowAbsent() || !facts.allRecoveryLocationsInspected()) {
            basis = LossBasis.MISSING_ROW_ONLY;
        } else if (!facts.confirmedNonCommit()) {
            basis = LossBasis.INDETERMINATE_UNRECONCILED;
        } else {
            basis = LossBasis.VERIFIED_NO_RECOVERABLE_COPY;
        }
        return Optional.of(new LossEvidenceAssessment(basis, facts.reconciledThroughAttemptNumber(),
                facts.verifiedAt()));
    }

    /** Controlled facts whose truth is stipulated only inside a bounded Component test. */
    public record Facts(UUID eventId, UUID originatingNodeId, UUID evidenceId, Instant observedAt, Instant verifiedAt,
                        boolean confirmedNonCommit, boolean authoritativeRowAbsent,
                        boolean allRecoveryLocationsInspected, boolean recoverableCopyPresent,
                        boolean temporaryInfrastructureImpairment, boolean retryExhausted,
                        boolean indeterminateUnreconciled, long reconciledThroughAttemptNumber) {
    }
}