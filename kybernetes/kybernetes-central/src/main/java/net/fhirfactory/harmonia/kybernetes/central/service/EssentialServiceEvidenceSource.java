/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;

/**
 * Supplies source-qualified Echo and Kybernetes assessments; absent evidence remains indeterminate. Implementations
 * may expose transient operational facts but do not replace Echo logging or Kleio audit ownership.
 */
@FunctionalInterface
public interface EssentialServiceEvidenceSource {
    /**
     * Returns the latest bounded assessments available at the requested trusted time.
     *
     * @param now trusted assessment time
     * @return current safe service assessments; absent required data must remain indeterminate
     */
    List<ServiceAssessment> currentAssessments(Instant now);


    /**
     * Selects assessments whose contributing evidence was observed strictly after a cause assertion. The caller
     * separately checks freshness and authority so expired evidence remains an explicit, diagnosable gap. This is a
     * qualification view over operational evidence, not an audit acknowledgement or durable record.
     *
     * @param serviceId required logical service identifier
     * @param notBefore cause assertion time; equal-time evidence is insufficient
     * @param now trusted assessment time
     * @return assessments for that service with post-assertion evidence only
     */
    default List<ServiceAssessment> assessSince(String serviceId, Instant notBefore, Instant now) {
        Objects.requireNonNull(serviceId, "serviceId");
        Objects.requireNonNull(notBefore, "notBefore");
        Objects.requireNonNull(now, "now");
        return currentAssessments(now).stream()
                .filter(assessment -> assessment.serviceId().equals(serviceId)
                        && assessment.observedAt().isAfter(notBefore))
                .toList();
    }

    /**
     * Returns the retained functional observations for one exact path and control epoch, strictly newer than the
     * attributed cause. Expired samples are deliberately retained in this view so the recovery verifier can report
     * them as stale rather than silently treating them as successful.
     *
     * @param serviceId required logical service
     * @param capabilityPath exact observed capability path
     * @param decisionEpoch current authoritative control decision epoch
     * @param notBefore cause assertion time; equal-time evidence is insufficient
     * @param now trusted evaluation time
     * @return matching path/epoch evidence observed after the cause
     */
    default List<ServiceMemberEvidence> evidenceSince(String serviceId, String capabilityPath, long decisionEpoch,
                                                      Instant notBefore, Instant now) {
        Objects.requireNonNull(serviceId, "serviceId");
        Objects.requireNonNull(capabilityPath, "capabilityPath");
        Objects.requireNonNull(notBefore, "notBefore");
        Objects.requireNonNull(now, "now");
        if (decisionEpoch < 1) {
            return List.of();
        }
        return List.of();
    }

    /**
     * Records a transient observation only when the configured source supports authenticated reporting.
     *
     * @param authenticatedObserverId identity established by the host security boundary
     * @param observation bounded payload-free service evidence
     * @return false by default when the source has no authorized ingestion path
     */
    default boolean record(String authenticatedObserverId, ServiceMemberObservation observation) {
        return false;
    }

    /**
     * Records the reporting Central's own payload-free heartbeat using the evidence source's configured scope.
     *
     * <p>The method is opt-in like {@link #record(String, ServiceMemberObservation)}. The authenticated observer ID
     * and member ID are supplied separately so implementations can enforce exact deployment membership. This
     * prevents Central from inferring its deployment scope from the solution name.</p>
     *
     * @param authenticatedObserverId reporting Central identity
     * @param memberId Central process identity being assessed
     * @param observedAt trusted heartbeat time
     * @param validUntil bounded evidence expiry
     * @return true only when the configured evidence source accepted the heartbeat
     */
    default boolean recordKybernetesMemberHeartbeat(String authenticatedObserverId, String memberId,
                                                    Instant observedAt, Instant validUntil) {
        Objects.requireNonNull(authenticatedObserverId, "authenticatedObserverId");
        Objects.requireNonNull(memberId, "memberId");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        return false;
    }
}