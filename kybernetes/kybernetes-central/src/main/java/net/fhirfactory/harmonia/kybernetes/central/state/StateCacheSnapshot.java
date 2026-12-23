/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.state;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.SynkrisisAssessment;

/**
 * Cached reconciliation projection with the exact authoritative source snapshot it represents.
 *
 * @param source authoritative target/current-state read underlying the projection
 * @param assessment Synkrisis readiness and per-requirement results
 * @param computedAt time at which this derived status was computed
 * @param startup whether the projection used startup-phase status rules
 * @param serviceAssessments transient service evidence included in the projection
 * @param operationalStatus aggregate service status distinct from target readiness and permission
 */
public record StateCacheSnapshot(ControlPlaneStateSnapshot source, SynkrisisAssessment assessment,
                                 Instant computedAt, boolean startup, List<ServiceAssessment> serviceAssessments,
                                 OperationalStatus operationalStatus) {
    /**
     * Keeps older controlled construction fail-closed without essential-service evidence.
     *
     * @param source authoritative source snapshot
     * @param assessment matching target assessment
     * @param computedAt derivation time
     * @throws NullPointerException if a required value is null
     */
    public StateCacheSnapshot(ControlPlaneStateSnapshot source, SynkrisisAssessment assessment, Instant computedAt) {
        this(source, assessment, computedAt, assessment.readiness()
                == net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness.STARTING, List.of(),
                assessment.readiness() == net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness.NO_TARGET
                        ? OperationalStatus.NO_TARGET : OperationalStatus.INDETERMINATE);
    }

    /**
     * Keeps older controlled construction fail-closed without essential-service evidence.
     *
     * @param source authoritative source snapshot
     * @param assessment matching target assessment
     * @param computedAt derivation time
     * @param startup whether startup rules were used
     * @throws NullPointerException if a required value is null
     */
    public StateCacheSnapshot(ControlPlaneStateSnapshot source, SynkrisisAssessment assessment, Instant computedAt,
                              boolean startup) {
        this(source, assessment, computedAt, startup, List.of(),
                assessment.readiness() == net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness.NO_TARGET
                        ? OperationalStatus.NO_TARGET : OperationalStatus.INDETERMINATE);
    }

    /**
     * Rejects a cache assessment that does not correspond to its source target and state epochs.
     *
     * @throws NullPointerException if a required field or list is null
     * @throws IllegalArgumentException if the assessment does not correspond to the source authority epochs
     */
    public StateCacheSnapshot {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(assessment, "assessment");
        Objects.requireNonNull(computedAt, "computedAt");
        serviceAssessments = List.copyOf(Objects.requireNonNull(serviceAssessments, "serviceAssessments"));
        Objects.requireNonNull(operationalStatus, "operationalStatus");
        if (!Objects.equals(assessment.targetRevision(), source.authority().targetRevision())
                || assessment.stateEpoch() != source.currentState().stateEpoch()
                || assessment.controlState() != source.authority().controlState()) {
            throw new IllegalArgumentException("cache assessment does not correspond to source state");
        }
    }
}