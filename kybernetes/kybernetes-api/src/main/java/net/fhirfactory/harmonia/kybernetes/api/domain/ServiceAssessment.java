/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

/**
 * Bounded evidence summary for one functional service domain and its deployment scope. Member counts describe
 * assessed functional capacity, not merely reachable processes; only current authoritative assessments may influence
 * recovery eligibility.
 *
 * @param serviceId bounded service-domain identifier
 * @param condition qualified aggregate functional condition
 * @param functionalMembers number of members currently evidenced as functional
 * @param expectedMembers number of members in the assessed scope
 * @param authoritative whether the source is trusted for recovery decisions
 * @param observedAt time of the assessment
 * @param validUntil latest time the assessment may be used
 * @param observerIds independent evidence sources supporting the assessment
 * @param reasonCode safe, bounded explanation category
 */
public record ServiceAssessment(String serviceId, ServiceCondition condition, int functionalMembers,
                                int expectedMembers, boolean authoritative, Instant observedAt,
                                Instant validUntil, Set<String> observerIds, String reasonCode) {
    /**
     * Validates source scope, bounded member counts, safe reason code and evidence interval. Aggregate conditions are
     * constrained by their member evidence so a caller cannot label full service loss from one missing observation.
     *
     * @throws NullPointerException if a required value or observer set is null
     * @throws IllegalArgumentException if scope, counts, reason, interval, or condition evidence is inconsistent
     */
    public ServiceAssessment {
        Objects.requireNonNull(serviceId, "serviceId");
        Objects.requireNonNull(condition, "condition");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        Objects.requireNonNull(reasonCode, "reasonCode");
        observerIds = Set.copyOf(Objects.requireNonNull(observerIds, "observerIds"));
        if (!serviceId.matches("[a-z][a-z0-9-]{0,63}") || expectedMembers < 1
                || functionalMembers < 0 || functionalMembers > expectedMembers
                || !validUntil.isAfter(observedAt) || !reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")
                || authoritative && observerIds.isEmpty() || observerIds.stream()
                .anyMatch(observer -> observer == null || !observer.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}"))) {
            throw new IllegalArgumentException("service assessment is malformed");
        }
        if (condition == ServiceCondition.AVAILABLE && functionalMembers != expectedMembers
                || condition == ServiceCondition.DEGRADED
                && (functionalMembers == 0 || functionalMembers == expectedMembers)
                || condition == ServiceCondition.UNAVAILABLE
                && (functionalMembers != 0 || observerIds.size() < 2)) {
            throw new IllegalArgumentException("service condition conflicts with member evidence");
        }
    }

    /**
     * Returns true only for an authoritative, non-future observation within its lease.
     *
     * @param now trusted evaluation time
     * @return {@code true} when this authoritative assessment is current at {@code now}
     * @throws NullPointerException if {@code now} is null
     */
    public boolean isCurrentAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return authoritative && !observedAt.isAfter(now) && validUntil.isAfter(now);
    }
}