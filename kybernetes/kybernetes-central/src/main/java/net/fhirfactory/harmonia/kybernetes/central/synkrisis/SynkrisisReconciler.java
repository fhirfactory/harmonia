/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.synkrisis;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentRequirement;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import net.fhirfactory.harmonia.kybernetes.api.domain.RequirementAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.RequirementOutcome;
import net.fhirfactory.harmonia.kybernetes.api.domain.SynkrisisAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;

/**
 * Reconciles only administrator-declared requirements against one current, authority-qualified snapshot. Unknown or
 * stale evidence never creates a positive readiness result. This computation does not infer extra requirements from
 * implementation topology and does not determine global OperationalStatus or grant permission.
 */
public final class SynkrisisReconciler {
    private final String solutionName;

    /** Uses Harmonia's conventional solution identity for existing deployments. */
    public SynkrisisReconciler() {
        this("Harmonia");
    }

    /**
     * Binds reconciliation to one configured deployment solution scope.
     *
     * @param solutionName canonical solution identity expected in Calliope instance references
     * @throws NullPointerException if {@code solutionName} is null
     * @throws IllegalArgumentException if it is not a bounded identifier
     */
    public SynkrisisReconciler(String solutionName) {
        this.solutionName = Objects.requireNonNull(solutionName, "solutionName");
        if (!solutionName.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("solutionName is malformed");
        }
    }
    /**
     * Evaluates one effective target and Current-State snapshot at a trusted time.
     *
     * @param targetRevision activated immutable revision, or {@code null} if there is no target
     * @param target decoded, validated target content, or {@code null} if absent
     * @param current coherent Current-State projection
     * @param control independently governed global control state
     * @param startup whether the CentralEngine is still in its declared startup phase
     * @param now trusted current time
     * @return complete, machine-readable readiness and per-requirement results
     * @throws NullPointerException if a required input is absent
     * @throws IllegalArgumentException if target identity and revision presence disagree
     */
    public SynkrisisAssessment reconcile(Long targetRevision, OperationalTargetState target,
                                         CurrentStateSnapshot current, ControlState control,
                                         boolean startup, Instant now) {
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(control, "control");
        Objects.requireNonNull(now, "now");
        if ((target == null) != (targetRevision == null) || targetRevision != null && targetRevision < 1) {
            throw new IllegalArgumentException("effective target and revision must be present together");
        }
        if (target == null) {
            return new SynkrisisAssessment(SystemReadiness.NO_TARGET, null, current.stateEpoch(),
                    current.isCurrentAt(now), control, now, List.of());
        }

        boolean authoritative = current.isCurrentAt(now);
        List<RequirementAssessment> results = target.requirements().stream()
                .map(requirement -> authoritative
                        ? assess(requirement, current.observations(), solutionName, now)
                        : result(requirement, RequirementOutcome.UNVERIFIED, 0))
                .toList();
        SystemReadiness readiness = readiness(results, authoritative, startup);
        return new SynkrisisAssessment(readiness, targetRevision, current.stateEpoch(), authoritative,
                control, now, results);
    }

    /** Classifies one declaration using matching, fresh observations; non-verified evidence cannot satisfy it. */
    private static RequirementAssessment assess(ComponentRequirement requirement,
                                               List<ComponentObservation> observations, String solutionName,
                                               Instant now) {
        List<ComponentObservation> instances = observations.stream()
                .filter(observation -> observation.identity().reference().solutionName().equals(solutionName))
                .filter(observation -> observation.componentId().equals(requirement.componentId()))
                .toList();
        if (instances.isEmpty()) {
            return result(requirement, RequirementOutcome.MISSING, 0);
        }

        List<ComponentObservation> fresh = instances.stream().filter(observation -> observation.isFreshAt(now)).toList();
        long matching = countAvailable(requirement, fresh.stream()
                .filter(observation -> observation.quality() == EvidenceQuality.VERIFIED).toList());
        if (matching >= requirement.minimumInstances()) {
            return result(requirement, RequirementOutcome.SATISFIED, Math.toIntExact(matching));
        }
        if (fresh.size() != instances.size() || instances.stream()
                .anyMatch(observation -> observation.quality() != EvidenceQuality.VERIFIED
                        || observation.availability() == Availability.UNKNOWN)) {
            return result(requirement, RequirementOutcome.UNVERIFIED,
                    Math.toIntExact(matching));
        }

        boolean anyAvailable = fresh.stream().anyMatch(observation -> observation.availability() == Availability.AVAILABLE);
        if (!anyAvailable) {
            return result(requirement, RequirementOutcome.UNAVAILABLE, 0);
        }
        return result(requirement, RequirementOutcome.INSUFFICIENT, Math.toIntExact(matching));
    }

    /** Counts distinct observation rows that advertise the exact required capability as AVAILABLE. */
    private static long countAvailable(ComponentRequirement requirement, List<ComponentObservation> observations) {
        return observations.stream().filter(observation -> observation.availability() == Availability.AVAILABLE
                && observation.capabilities().contains(requirement.capability())).count();
    }

    /** Keeps every target declaration in the result even when no qualifying evidence exists. */
    private static RequirementAssessment result(ComponentRequirement requirement, RequirementOutcome outcome,
                                                int matching) {
        return new RequirementAssessment(requirement.requirementId(), requirement.componentId(), outcome,
                requirement.minimumInstances(), matching);
    }

    /** Distinguishes uncertainty from a known unmet target and uses STARTING only during startup grace. */
    private static SystemReadiness readiness(List<RequirementAssessment> results, boolean authoritative,
                                             boolean startup) {
        if (!authoritative || results.stream().anyMatch(row -> row.outcome() == RequirementOutcome.UNVERIFIED)) {
            return SystemReadiness.INDETERMINATE;
        }
        if (results.stream().allMatch(row -> row.outcome() == RequirementOutcome.SATISFIED)) {
            return SystemReadiness.OPERATIONAL;
        }
        return startup ? SystemReadiness.STARTING : SystemReadiness.NOT_OPERATIONAL;
    }
}