/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.api.domain.SynkrisisAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;

/**
 * Derives overall status from target readiness and required functional-service assessments. It does not inspect the
 * global control state carried by {@link SynkrisisAssessment}, so a healthy target and services can yield
 * {@link OperationalStatus#OPERATIONAL} during a control hold. A logical service DOWN result requires complete
 * unavailable coverage from two distinct observer identifiers; the code does not establish that those observers are
 * operationally independent or that a surviving member has sufficient capacity. One remaining functional member is
 * DEGRADED, not DOWN.
 */
public final class EssentialServiceAssessor {
    /** Required service identifier for Echo synchronous delivery acknowledgements. */
    public static final String ECHO_SYNCHRONOUS = "echo-sync";
    /** Required service identifier for Echo asynchronous admission. */
    public static final String ECHO_ASYNCHRONOUS = "echo-async";
    /** Required service identifier for Echo durable Logging persistence. */
    public static final String ECHO_PERSISTENCE = "echo-persistence";
    /** Optional advisory-only Echo viewer service identifier. */
    public static final String ECHO_VIEWER = "echo-viewer";
    /** Required service identifier for Kybernetes control-plane functional evidence. */
    public static final String KYBERNETES = "kybernetes";
    /** Required service identifier for mandatory capture-function availability. */
    public static final String AUDIT_CAPTURE = "audit-capture";
    /** Required service domains whose loss can constrain overall OperationalStatus and recovery. */
    public static final Set<String> REQUIRED_SERVICE_IDS = Set.of(
            ECHO_SYNCHRONOUS, ECHO_ASYNCHRONOUS, ECHO_PERSISTENCE, KYBERNETES, AUDIT_CAPTURE);
    /** Advisory service domains excluded from required-service recovery gates. */
    public static final Set<String> OPTIONAL_ADVISORY_SERVICE_IDS = Set.of(ECHO_VIEWER);

    /**
     * Qualifies member evidence within one deployment scope. With complete, consistent evidence from one observer,
     * the service is {@code AVAILABLE} if all members function and {@code DEGRADED} if only some function.
     * If that observer reports every member unavailable, the result is {@code INDETERMINATE}. A finding of
     * {@code UNAVAILABLE} requires at least two distinct observer IDs each reporting every member unavailable.
     * During {@code STARTING}, incomplete service evidence remains STARTING so the narrower ingress path can establish
     * prerequisites; a confirmed unavailable service still yields DOWN. Distinct observer IDs alone do not establish
     * independent configurations or failure modes.
     *
     * @param serviceId logical functional service
     * @param deploymentScope exact deployment scope
     * @param expectedMembers configured service member identities
     * @param evidence current member reports from authenticated sources
     * @param now trusted assessment time
     * @param evidenceLifetime maximum report age
     * @return AVAILABLE, DEGRADED, UNAVAILABLE or INDETERMINATE summary with bounded freshness
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if membership or evidence lifetime is invalid
     */
    public ServiceAssessment assessMembers(String serviceId, String deploymentScope, Set<String> expectedMembers,
                                           List<ServiceMemberEvidence> evidence, Instant now,
                                           Duration evidenceLifetime) {
        Objects.requireNonNull(serviceId, "serviceId");
        Objects.requireNonNull(deploymentScope, "deploymentScope");
        Set<String> expected = Set.copyOf(Objects.requireNonNull(expectedMembers, "expectedMembers"));
        Objects.requireNonNull(evidence, "evidence");
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(evidenceLifetime, "evidenceLifetime");
        if (expected.isEmpty() || evidenceLifetime.isZero() || evidenceLifetime.isNegative()
                || expected.stream().anyMatch(member -> member == null
                || !member.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}"))) {
            throw new IllegalArgumentException("service membership or evidence lifetime is invalid");
        }

        List<ServiceMemberEvidence> qualified = evidence.stream()
                .filter(Objects::nonNull)
                .filter(value -> value.serviceId().equals(serviceId)
                        && value.deploymentScope().equals(deploymentScope)
                        && expected.contains(value.memberId()) && value.isCurrentAt(now)
                        && !value.observedAt().isBefore(now.minus(evidenceLifetime)))
                .toList();
        Map<String, Map<String, Set<Boolean>>> memberReports = new HashMap<>();
        Map<String, Set<String>> unavailableCoverage = new HashMap<>();
        for (ServiceMemberEvidence report : qualified) {
            memberReports.computeIfAbsent(report.memberId(), ignored -> new HashMap<>())
                    .computeIfAbsent(report.observerId(), ignored -> new HashSet<>()).add(report.functional());
            if (!report.functional()) {
                unavailableCoverage.computeIfAbsent(report.observerId(), ignored -> new HashSet<>())
                        .add(report.memberId());
            }
        }

        int functionalMembers = 0;
        boolean incomplete = false;
        boolean conflicting = false;
        for (String expectedMember : expected) {
            Map<String, Set<Boolean>> reports = memberReports.get(expectedMember);
            if (reports == null || reports.isEmpty()) {
                incomplete = true;
                continue;
            }
            Set<Boolean> memberStates = reports.values().stream().flatMap(Set::stream)
                    .collect(java.util.stream.Collectors.toSet());
            if (memberStates.size() != 1) {
                conflicting = true;
            } else if (memberStates.contains(true)) {
                functionalMembers++;
            }
        }
        if (incomplete || conflicting) {
            return indeterminate(serviceId, expected.size(), qualified, now, evidenceLifetime,
                    conflicting ? "CONFLICTING_MEMBER_EVIDENCE" : "MEMBER_EVIDENCE_INCOMPLETE");
        }

        ServiceCondition condition;
        String reason;
        if (functionalMembers == expected.size()) {
            condition = ServiceCondition.AVAILABLE;
            reason = "ALL_MEMBERS_FUNCTIONAL";
        } else if (functionalMembers > 0) {
            condition = ServiceCondition.DEGRADED;
            reason = "FUNCTIONAL_MEMBERS_REMAIN";
        } else {
            long independentCompleteReports = unavailableCoverage.values().stream()
                    .filter(members -> members.containsAll(expected)).count();
            if (independentCompleteReports < 2) {
                return indeterminate(serviceId, expected.size(), qualified, now, evidenceLifetime,
                        "UNAVAILABILITY_UNCONFIRMED");
            }
            condition = ServiceCondition.UNAVAILABLE;
            reason = "LOGICAL_UNAVAILABILITY_CORROBORATED";
        }

        Instant observedAt = qualified.stream().map(ServiceMemberEvidence::observedAt)
                .max(Instant::compareTo).orElse(now);
        Instant validUntil = qualified.stream().map(report -> {
                    Instant ageBound = report.observedAt().plus(evidenceLifetime);
                    return report.validUntil().isBefore(ageBound) ? report.validUntil() : ageBound;
                })
                .min(Instant::compareTo).orElse(now.plus(evidenceLifetime));
        Set<String> observers = qualified.stream().map(ServiceMemberEvidence::observerId)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        return new ServiceAssessment(serviceId, condition, functionalMembers, expected.size(), true,
                observedAt, validUntil, observers, reason);
    }

    /**
     * Combines target readiness and essential-service assessments. A confirmed unavailable required service yields
     * {@code DOWN} even when the target is absent. Otherwise {@code NO_TARGET} takes precedence over incomplete
     * service checks. A null assessment, unknown service ID or duplicate ID yields {@code INDETERMINATE}.
     * Otherwise, a current {@code UNAVAILABLE} assessment for any required service yields {@code DOWN}, even if
     * another required service has missing or stale evidence. Without such a loss, missing, stale or indeterminate
     * required-service evidence yields {@code INDETERMINATE}. Global control and host processing permission are
     * separate from this assessment.
     *
     * @param target Synkrisis readiness result
     * @param services current bounded service assessments
     * @param now trusted evaluation time
     * @return overall service status, independent of control state and processing permission
     * @throws NullPointerException if a required argument is null
     */
    public OperationalStatus overallStatus(SynkrisisAssessment target, List<ServiceAssessment> services,
                                           Instant now) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(services, "services");
        Objects.requireNonNull(now, "now");
        Map<String, ServiceAssessment> byId = new HashMap<>();
        for (ServiceAssessment service : services) {
            if (service == null || !REQUIRED_SERVICE_IDS.contains(service.serviceId())
                    && !OPTIONAL_ADVISORY_SERVICE_IDS.contains(service.serviceId())
                    || byId.putIfAbsent(service.serviceId(), service) != null) {
                return OperationalStatus.INDETERMINATE;
            }
        }
        if (REQUIRED_SERVICE_IDS.stream().map(byId::get).filter(Objects::nonNull)
                .anyMatch(service -> service.isCurrentAt(now)
                && service.condition() == ServiceCondition.UNAVAILABLE)) {
            return OperationalStatus.DOWN;
        }
        if (target.readiness() == SystemReadiness.NO_TARGET) {
            return OperationalStatus.NO_TARGET;
        }
        if (target.readiness() == SystemReadiness.STARTING) {
            return OperationalStatus.STARTING;
        }
        if (!byId.keySet().containsAll(REQUIRED_SERVICE_IDS)
                || REQUIRED_SERVICE_IDS.stream().map(byId::get)
                .anyMatch(service -> !service.isCurrentAt(now)
                || service.condition() == ServiceCondition.INDETERMINATE)) {
            return OperationalStatus.INDETERMINATE;
        }
        if (target.readiness() == SystemReadiness.INDETERMINATE) {
            return OperationalStatus.INDETERMINATE;
        }
        if (target.readiness() == SystemReadiness.NOT_OPERATIONAL) {
            return OperationalStatus.NOT_OPERATIONAL;
        }
        if (target.readiness() == SystemReadiness.STARTING) {
            return OperationalStatus.STARTING;
        }
        if (target.readiness() != SystemReadiness.OPERATIONAL) {
            return OperationalStatus.INDETERMINATE;
        }
        return REQUIRED_SERVICE_IDS.stream().map(byId::get)
                .anyMatch(service -> service.condition() == ServiceCondition.DEGRADED)
                ? OperationalStatus.DEGRADED : OperationalStatus.OPERATIONAL;
    }

    /** Creates a short-lived non-authoritative summary when evidence is incomplete or conflicting. */
    private static ServiceAssessment indeterminate(String serviceId, int expectedMembers,
                                                   List<ServiceMemberEvidence> evidence, Instant now,
                                                   Duration evidenceLifetime, String reason) {
        Set<String> observers = evidence.stream().map(ServiceMemberEvidence::observerId)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        return new ServiceAssessment(serviceId, ServiceCondition.INDETERMINATE, 0, expectedMembers,
                false, now, now.plus(evidenceLifetime), observers, reason);
    }
}