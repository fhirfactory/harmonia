/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.service;

import java.time.Instant;
import java.util.List;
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
     * Records a transient observation only when the configured source supports authenticated reporting.
     *
     * @param authenticatedObserverId identity established by the host security boundary
     * @param observation bounded payload-free service evidence
     * @return false by default when the source has no authorized ingestion path
     */
    default boolean record(String authenticatedObserverId, ServiceMemberObservation observation) {
        return false;
    }
}