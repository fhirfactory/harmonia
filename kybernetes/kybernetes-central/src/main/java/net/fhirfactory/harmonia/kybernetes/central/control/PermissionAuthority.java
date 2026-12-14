/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.kybernetes.api.domain.RequirementOutcome;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;

/** Issues heartbeat-bounded, evidence-qualified host grants from a fresh authoritative cache projection. */
public final class PermissionAuthority {
    /** Operational-Target-State capability that designates an essential diagnostic, control or recovery provider. */
    public static final String ESSENTIAL_CAPABILITY = "essential";
    private final Clock clock;
    private final Duration maximumGrantLifetime;

    /**
     * Binds the trusted clock and upper heartbeat bound.
     *
     * @param clock trusted grant-issue clock
     * @param maximumGrantLifetime upper lease bound, ordinarily no longer than a registration heartbeat lease
     * @throws NullPointerException if an argument is null
     * @throws IllegalArgumentException if the grant lifetime is not positive
     */
    public PermissionAuthority(Clock clock, Duration maximumGrantLifetime) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumGrantLifetime = Objects.requireNonNull(maximumGrantLifetime, "maximumGrantLifetime");
        if (maximumGrantLifetime.isZero() || maximumGrantLifetime.isNegative()) {
            throw new IllegalArgumentException("maximumGrantLifetime must be positive");
        }
    }

    /**
     * Issues the narrowest permission supported by the exact target, current observation and control state.
     *
     * @param snapshot latest fresh authoritative control-plane projection
     * @param participant exact registered Calliope identity and incarnation
     * @return bounded grant, or empty when no positive permission can be established
     * @throws NullPointerException if either argument is null
     */
    public Optional<PermissionGrant> issue(StateCacheSnapshot snapshot, ComponentIdentity participant) {
        Objects.requireNonNull(snapshot, "snapshot");
        Objects.requireNonNull(participant, "participant");
        Instant now = clock.instant();
        var source = snapshot.source();
        var authority = source.authority();
        var current = source.currentState();
        if (authority.targetRevision() == null || !current.isCurrentAt(now)
                || !authority.validUntil().isAfter(now)) {
            return Optional.empty();
        }
        ComponentObservation observation = current.observations().stream()
                .filter(value -> value.identity().equals(participant)).findFirst().orElse(null);
        if (observation == null || !observation.isFreshAt(now)
                || observation.quality() != EvidenceQuality.VERIFIED
                || observation.availability() != Availability.AVAILABLE) {
            return Optional.empty();
        }
        OperationalTargetState target = authority.target();
        boolean declaredAndPresent = target.requirements().stream().anyMatch(requirement ->
                requirement.componentId().equals(observation.componentId())
                        && observation.capabilities().contains(requirement.capability()));
        if (!declaredAndPresent) {
            return Optional.empty();
        }

        PermissionScope scope = scopeFor(snapshot, observation);
        if (scope == PermissionScope.WITHHELD) {
            return Optional.empty();
        }
        Instant validUntil = minimum(now.plus(maximumGrantLifetime), authority.validUntil(),
                current.validUntil(), observation.validUntil());
        if (!validUntil.isAfter(now)) {
            return Optional.empty();
        }
        boolean essentialDesignated = observation.capabilities().contains(ESSENTIAL_CAPABILITY)
                && target.requirements().stream().anyMatch(requirement ->
                        requirement.componentId().equals(observation.componentId())
                                && requirement.capability().equals(ESSENTIAL_CAPABILITY));
        return Optional.of(new PermissionGrant(UUID.randomUUID(), participant, scope,
                authority.targetRevision(), authority.controlEpoch(), now, validUntil, essentialDesignated));
    }

    /** Derives scope from target readiness and control restrictions; declared essential obligations stay narrow. */
    private static PermissionScope scopeFor(StateCacheSnapshot snapshot, ComponentObservation observation) {
        ControlState control = snapshot.source().authority().controlState();
        if (control == ControlState.HOLD_GLOBAL || control == ControlState.SYSTEM_HALT) {
            // DR-8.2: during both restrictions only declared, satisfied essential-capability providers receive a
            // grant, and only of ESSENTIAL scope; every other participant is withheld.
            return observation.capabilities().contains(ESSENTIAL_CAPABILITY)
                    && requirementSatisfied(snapshot, observation.componentId(), ESSENTIAL_CAPABILITY)
                    ? PermissionScope.ESSENTIAL : PermissionScope.WITHHELD;
        }
        if (snapshot.operationalStatus() == OperationalStatus.OPERATIONAL
                && snapshot.assessment().readiness() == SystemReadiness.OPERATIONAL) {
            return PermissionScope.NORMAL;
        }
        if (snapshot.operationalStatus() == OperationalStatus.STARTING
                && snapshot.assessment().readiness() == SystemReadiness.STARTING
                && observation.capabilities().contains("admission")
                && observation.capabilities().contains("durability")
                && requirementSatisfied(snapshot, observation.componentId(), "admission")
                && requirementSatisfied(snapshot, observation.componentId(), "durability")) {
            return PermissionScope.INGRESS_ONLY;
        }
        return PermissionScope.WITHHELD;
    }

    /** Requires at least one matching target obligation and its recursively declared prerequisites to be satisfied. */
    private static boolean requirementSatisfied(StateCacheSnapshot snapshot, String componentId,
                                                String capability) {
        return snapshot.source().authority().target().requirements().stream()
                .filter(requirement -> requirement.componentId().equals(componentId)
                        && requirement.capability().equals(capability))
                .anyMatch(requirement -> requirementAndDependenciesSatisfied(snapshot,
                        snapshot.source().authority().target(), requirement, new java.util.HashSet<>()));
    }

    /** Uses a per-path visited set so a prerequisite cannot be counted through a cyclic or repeated path. */
    private static boolean requirementAndDependenciesSatisfied(StateCacheSnapshot snapshot,
                                                                OperationalTargetState target,
                                                                net.fhirfactory.harmonia.kybernetes.api.domain.ComponentRequirement requirement,
                                                                java.util.Set<String> visited) {
        if (!visited.add(requirement.requirementId()) || snapshot.assessment().requirements().stream()
                .noneMatch(result -> result.requirementId().equals(requirement.requirementId())
                        && result.outcome() == RequirementOutcome.SATISFIED)) {
            return false;
        }
        return requirement.dependsOn().stream().allMatch(prerequisiteId -> target.requirements().stream()
                .filter(prerequisite -> prerequisite.requirementId().equals(prerequisiteId))
                .findFirst().map(prerequisite -> requirementAndDependenciesSatisfied(snapshot, target,
                        prerequisite, new java.util.HashSet<>(visited))).orElse(false));
    }

    /** Clamps each grant to the earliest of grant policy, authoritative state and participant evidence expiries. */
    private static Instant minimum(Instant... instants) {
        Instant result = instants[0];
        for (int index = 1; index < instants.length; index++) {
            if (instants[index].isBefore(result)) {
                result = instants[index];
            }
        }
        return result;
    }
}