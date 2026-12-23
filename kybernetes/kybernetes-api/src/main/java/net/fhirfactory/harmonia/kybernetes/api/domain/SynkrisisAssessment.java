/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Target readiness and per-requirement outcomes produced from one effective target and one qualified Current-State
 * snapshot. The global control state is carried separately but the current overall-status assessor does not examine
 * it; essential-service assessments are supplied independently. Neither target satisfaction nor this record grants
 * processing permission.
 *
 * @param readiness current readiness against the declared target
 * @param targetRevision activated immutable target revision, or {@code null} if absent
 * @param stateEpoch Current-State epoch evaluated
 * @param authoritativeCurrentState whether the evaluated Current-State has a current authoritative proof
 * @param controlState independently governed global control state, not currently used by the overall-status assessor
 * @param assessedAt trusted time of reconciliation
 * @param requirements one result for every target requirement
 */
public record SynkrisisAssessment(SystemReadiness readiness, Long targetRevision, long stateEpoch,
                                 boolean authoritativeCurrentState, ControlState controlState, Instant assessedAt,
                                 List<RequirementAssessment> requirements) {
    /**
     * Copies result rows and prevents {@code OPERATIONAL} target readiness without a satisfied authoritative target.
     * This record retains global control state, but the current overall-status assessor does not use it; target
     * satisfaction therefore does not establish overall operational status or permission to process.
     *
     * @throws NullPointerException if a required value or requirement row is null
     * @throws IllegalArgumentException if the revision, epoch, or readiness evidence is inconsistent
     */
    public SynkrisisAssessment {
        Objects.requireNonNull(readiness, "readiness");
        if (targetRevision != null && targetRevision < 1 || stateEpoch < 0) {
            throw new IllegalArgumentException("target revision or state epoch is invalid");
        }
        Objects.requireNonNull(controlState, "controlState");
        Objects.requireNonNull(assessedAt, "assessedAt");
        requirements = List.copyOf(Objects.requireNonNull(requirements, "requirements"));
        if (readiness == SystemReadiness.OPERATIONAL
                && (targetRevision == null || !authoritativeCurrentState || requirements.isEmpty()
                || requirements.stream().anyMatch(row -> row.outcome() != RequirementOutcome.SATISFIED))) {
            throw new IllegalArgumentException("OPERATIONAL requires authoritative current evidence and a satisfied target");
        }
        if (readiness == SystemReadiness.NO_TARGET && targetRevision != null) {
            throw new IllegalArgumentException("NO_TARGET cannot reference an active revision");
        }
    }
}