/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;

/**
 * Transient evidence boundary for trusted Echo delivery/persistence and Kybernetes member reports. Missing or expired
 * reports remain indeterminate. Evidence is process-local, authenticated by the caller identity and configured source
 * membership, and never becomes durable audit evidence.
 */
public final class EssentialServiceEvidenceRegistry implements EssentialServiceEvidenceSource {
    private final String deploymentScope;
    private final Map<String, Set<String>> expectedMembersByService;
    private final Map<String, Set<String>> trustedObserversByService;
    private final Duration maximumEvidenceAge;
    private final Clock clock;
    private final EssentialServiceAssessor assessor;
    private final Map<String, Map<String, Map<String, ServiceMemberEvidence>>> evidence = new HashMap<>();
    private final Map<String, ServiceMemberObservation> viewerAdvisories = new HashMap<>();

    /**
     * Binds configured service members and source identities without granting authority to unlisted reporters.
     *
     * @param deploymentScope exact environment scope
     * @param expectedMembersByService exact required service/member declarations
     * @param trustedObserversByService source identities allowed for each required service
     * @param maximumEvidenceAge maximum report age
     * @param assessor functional-service qualifier
     * @param clock trusted evaluation clock
     * @throws NullPointerException if a required value or set is null
     * @throws IllegalArgumentException if a required service/member/observer mapping is incomplete or invalid
     */
    public EssentialServiceEvidenceRegistry(String deploymentScope,
                                            Map<String, Set<String>> expectedMembersByService,
                                            Map<String, Set<String>> trustedObserversByService,
                                            Duration maximumEvidenceAge, EssentialServiceAssessor assessor,
                                            Clock clock) {
        this.deploymentScope = Objects.requireNonNull(deploymentScope, "deploymentScope");
        this.expectedMembersByService = copyServiceSets(expectedMembersByService, "expectedMembersByService");
        this.trustedObserversByService = copyServiceSets(trustedObserversByService, "trustedObserversByService");
        this.maximumEvidenceAge = Objects.requireNonNull(maximumEvidenceAge, "maximumEvidenceAge");
        this.assessor = Objects.requireNonNull(assessor, "assessor");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !this.expectedMembersByService.keySet().equals(EssentialServiceAssessor.REQUIRED_SERVICE_IDS)
                || !this.trustedObserversByService.keySet().equals(EssentialServiceAssessor.REQUIRED_SERVICE_IDS)
                || this.expectedMembersByService.values().stream().anyMatch(Set::isEmpty)
                || this.trustedObserversByService.values().stream().anyMatch(Set::isEmpty)
                || maximumEvidenceAge.isZero() || maximumEvidenceAge.isNegative()) {
            throw new IllegalArgumentException("essential service evidence configuration is incomplete");
        }
    }

    /**
     * Accepts a fresh report only from the configured observer for its exact service/member/scope.
     *
     * @param authenticatedObserverId identity established at the reporting boundary
     * @param observation qualified source report
     * @return true only when the report replaces the observer's current member evidence
     * @throws NullPointerException if an argument is null
     */
    public synchronized boolean record(String authenticatedObserverId, ServiceMemberEvidence observation) {
        Objects.requireNonNull(authenticatedObserverId, "authenticatedObserverId");
        Objects.requireNonNull(observation, "observation");
        Instant now = clock.instant();
        if (!observation.authoritative() || !authenticatedObserverId.equals(observation.observerId())
                || !deploymentScope.equals(observation.deploymentScope())
                || !expectedMembersByService.containsKey(observation.serviceId())
                || !expectedMembersByService.get(observation.serviceId()).contains(observation.memberId())
                || !trustedObserversByService.get(observation.serviceId()).contains(authenticatedObserverId)
                || !observation.isCurrentAt(now)
                || observation.observedAt().isBefore(now.minus(maximumEvidenceAge))) {
            return false;
        }
        Map<String, ServiceMemberEvidence> byObserver = evidence
                .computeIfAbsent(observation.serviceId(), ignored -> new HashMap<>())
                .computeIfAbsent(observation.memberId(), ignored -> new HashMap<>());
        ServiceMemberEvidence previous = byObserver.get(authenticatedObserverId);
        if (previous != null && (observation.observedAt().isBefore(previous.observedAt())
                || observation.observedAt().equals(previous.observedAt()) && !observation.equals(previous))) {
            return false;
        }
        byObserver.put(authenticatedObserverId, observation);
        return true;
    }

    /**
     * Adapts the closed wire observation only when its typed evidence matches the declared service path. Viewer
     * observations remain optional advisory input and never satisfy a required service.
     *
     * @param authenticatedObserverId source identity established by Themis and the active registration
     * @param observation typed, payload-free observation
     * @return true if current evidence was accepted
     */
    @Override
    public boolean record(String authenticatedObserverId, ServiceMemberObservation observation) {
        Objects.requireNonNull(observation, "observation");
        if (observation.evidenceType() == ServiceEvidenceType.ECHO_VIEWER_ADVISORY) {
            return recordViewerAdvisory(authenticatedObserverId, observation);
        }
        ServiceEvidenceType expectedType = switch (observation.serviceId()) {
            case EssentialServiceAssessor.ECHO_SYNCHRONOUS -> ServiceEvidenceType.ECHO_SYNC_ACK;
            case EssentialServiceAssessor.ECHO_ASYNCHRONOUS -> ServiceEvidenceType.ECHO_ASYNC_ADMISSION;
            case EssentialServiceAssessor.ECHO_PERSISTENCE -> ServiceEvidenceType.ECHO_PERSISTENCE_COMMIT;
            case EssentialServiceAssessor.KYBERNETES -> ServiceEvidenceType.KYBERNETES_MEMBER_HEARTBEAT;
            default -> null;
        };
        if (expectedType == null || observation.evidenceType() != expectedType) {
            return false;
        }
        return record(authenticatedObserverId, new ServiceMemberEvidence(observation.serviceId(),
                observation.deploymentScope(), observation.memberId(), authenticatedObserverId,
                observation.functional(), observation.observedAt(), observation.validUntil(), true));
    }

    /**
     * Produces current per-service assessments; any missing member remains explicitly indeterminate. Expired and
     * future-dated samples are pruned and cannot become positive through repeated reads.
     *
     * @param now trusted evaluation time
     * @return immutable assessments for required services, plus a viewer advisory when present
     */
    @Override
    public synchronized List<ServiceAssessment> currentAssessments(Instant now) {
        Objects.requireNonNull(now, "now");
        prune(now);
        List<ServiceAssessment> assessments = new ArrayList<>();
        for (String serviceId : EssentialServiceAssessor.REQUIRED_SERVICE_IDS) {
            List<ServiceMemberEvidence> current = evidence.getOrDefault(serviceId, Map.of()).values().stream()
                    .flatMap(byObserver -> byObserver.values().stream()).toList();
            assessments.add(assessor.assessMembers(serviceId, deploymentScope,
                    expectedMembersByService.get(serviceId), current, now, maximumEvidenceAge));
        }
        viewerAdvisories.entrySet().removeIf(entry -> !isCurrent(entry.getValue(), now));
        if (!viewerAdvisories.isEmpty()) {
            List<ServiceMemberObservation> reports = List.copyOf(viewerAdvisories.values());
            boolean allFunctional = reports.stream().allMatch(ServiceMemberObservation::functional);
            boolean conflicting = reports.stream().map(ServiceMemberObservation::functional).distinct().count() > 1;
            Instant observedAt = reports.stream().map(ServiceMemberObservation::observedAt)
                    .max(Instant::compareTo).orElse(now);
            Instant validUntil = reports.stream().map(ServiceMemberObservation::validUntil)
                    .min(Instant::compareTo).orElse(now.plus(maximumEvidenceAge));
            Set<String> observers = Set.copyOf(viewerAdvisories.keySet());
            assessments.add(new ServiceAssessment(EssentialServiceAssessor.ECHO_VIEWER,
                    allFunctional && !conflicting ? net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition.AVAILABLE
                            : net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition.INDETERMINATE,
                    allFunctional && !conflicting ? 1 : 0, 1, allFunctional && !conflicting,
                    observedAt, validUntil, observers,
                    allFunctional && !conflicting ? "VIEWER_ADVISORY_AVAILABLE" : "VIEWER_ADVISORY_UNAVAILABLE"));
        }
        return List.copyOf(assessments);
    }

    /** Stores current viewer-only evidence without adding it to the required service/member aggregate. */
    private synchronized boolean recordViewerAdvisory(String authenticatedObserverId,
                                                       ServiceMemberObservation observation) {
        Objects.requireNonNull(authenticatedObserverId, "authenticatedObserverId");
        Instant now = clock.instant();
        boolean trustedObserver = trustedObserversByService.values().stream()
                .anyMatch(observerIds -> observerIds.contains(authenticatedObserverId));
        if (!"echo-viewer".equals(observation.serviceId()) || !deploymentScope.equals(observation.deploymentScope())
                || !observation.memberId().matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || !trustedObserver || !isCurrent(observation, now)) {
            return false;
        }
        ServiceMemberObservation previous = viewerAdvisories.get(authenticatedObserverId);
        if (previous != null && (observation.observedAt().isBefore(previous.observedAt())
                || observation.observedAt().equals(previous.observedAt()) && !observation.equals(previous))) {
            return false;
        }
        viewerAdvisories.put(authenticatedObserverId, observation);
        return true;
    }

    /** Applies both source validity and configured maximum-age bounds to optional advisory reports. */
    private boolean isCurrent(ServiceMemberObservation observation, Instant now) {
        return !observation.observedAt().isAfter(now) && observation.validUntil().isAfter(now)
                && !observation.observedAt().isBefore(now.minus(maximumEvidenceAge));
    }

    /** Removes stale evidence so the in-memory registry cannot accidentally reuse an expired sample. */
    private void prune(Instant now) {
        evidence.values().forEach(byMember -> byMember.values().forEach(byObserver ->
                byObserver.values().removeIf(observation -> !observation.isCurrentAt(now)
                        || observation.observedAt().isBefore(now.minus(maximumEvidenceAge)))));
        evidence.values().forEach(byMember -> byMember.values().removeIf(Map::isEmpty));
        evidence.values().removeIf(Map::isEmpty);
    }

    /** Deep-copies configured membership maps so deployment mutation cannot broaden trusted sources at runtime. */
    private static Map<String, Set<String>> copyServiceSets(Map<String, Set<String>> source, String name) {
        Objects.requireNonNull(source, name);
        Map<String, Set<String>> copied = new HashMap<>();
        source.forEach((serviceId, values) -> copied.put(Objects.requireNonNull(serviceId, name),
                Set.copyOf(Objects.requireNonNull(values, name))));
        return Map.copyOf(copied);
    }
}