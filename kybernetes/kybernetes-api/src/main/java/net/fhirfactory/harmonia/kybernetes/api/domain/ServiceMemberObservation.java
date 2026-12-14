/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Transient, payload-free observation of one essential-service member and functional path. It carries a safe outcome
 * category rather than log or clinical content; independent Central assessment determines whether the evidence is
 * sufficient to classify a service.
 *
 * @param serviceId assessed essential-service domain
 * @param deploymentScope bounded deployment whose capacity is being assessed
 * @param memberId identity of the observed service member
 * @param evidenceType functional path represented by this observation
 * @param functional whether that path produced the required functional outcome
 * @param observedAt source observation time
 * @param validUntil latest time the observation may be considered current
 */
public record ServiceMemberObservation(String serviceId, String deploymentScope, String memberId,
                                       ServiceEvidenceType evidenceType, boolean functional,
                                       Instant observedAt, Instant validUntil) {
    /**
     * Validates the bounded wire contract and safe service evidence category.
     *
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if an identifier or evidence interval is invalid
     */
    public ServiceMemberObservation {
        Objects.requireNonNull(serviceId, "serviceId");
        Objects.requireNonNull(deploymentScope, "deploymentScope");
        Objects.requireNonNull(memberId, "memberId");
        Objects.requireNonNull(evidenceType, "evidenceType");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        if (!serviceId.matches("[a-z][a-z0-9-]{0,63}")
                || !deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !memberId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || !validUntil.isAfter(observedAt)) {
            throw new IllegalArgumentException("service member observation is malformed");
        }
    }
}