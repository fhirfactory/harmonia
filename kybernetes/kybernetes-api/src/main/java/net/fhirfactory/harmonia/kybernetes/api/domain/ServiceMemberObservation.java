/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.Locale;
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
 * @param capabilityPath bounded functional path observed at the source
 * @param decisionEpoch control decision epoch under which the outcome was observed; zero means not applicable
 */
public record ServiceMemberObservation(String serviceId, String deploymentScope, String memberId,
                                       ServiceEvidenceType evidenceType, boolean functional,
                                       Instant observedAt, Instant validUntil, String capabilityPath,
                                       long decisionEpoch) {
    /** The established Kleio capture port observed by the generic Kybernetes outcome wrapper. */
    public static final String MANDATORY_AUDIT_CAPTURE_PATH = "mandatory-audit-capture";
    /** Preserves existing non-audit observations with a path derived from their closed evidence type. */
    public ServiceMemberObservation(String serviceId, String deploymentScope, String memberId,
                                    ServiceEvidenceType evidenceType, boolean functional,
                                    Instant observedAt, Instant validUntil) {
        this(serviceId, deploymentScope, memberId, evidenceType, functional, observedAt, validUntil,
                pathFor(evidenceType), 0);
    }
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
        Objects.requireNonNull(capabilityPath, "capabilityPath");
        if (!serviceId.matches("[a-z][a-z0-9-]{0,63}")
                || !deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !memberId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || !capabilityPath.matches("[a-z][a-z0-9-]{0,63}")
                || decisionEpoch < 0 || !validUntil.isAfter(observedAt)
                || evidenceType == ServiceEvidenceType.AUDIT_CAPTURE_OUTCOME && decisionEpoch < 1) {
            throw new IllegalArgumentException("service member observation is malformed");
        }
    }

    private static String pathFor(ServiceEvidenceType evidenceType) {
        return Objects.requireNonNull(evidenceType, "evidenceType").name().toLowerCase(Locale.ROOT)
                .replace('_', '-');
    }
}