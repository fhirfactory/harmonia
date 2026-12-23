/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.service;

import java.time.Instant;
import java.util.Objects;

/**
 * One scope-bound functional observation of a configured service member.
 *
 * @param serviceId logical service domain
 * @param deploymentScope exact configured deployment
 * @param memberId service member identity
 * @param observerId authenticated source identity
 * @param functional whether this source's defined path met its functional outcome
 * @param observedAt source observation time
 * @param validUntil latest time the evidence may be used
 * @param authoritative whether source qualification succeeded
 * @param capabilityPath bounded function whose outcome was observed
 * @param decisionEpoch control decision epoch under which the outcome was observed; zero means not applicable
 */
public record ServiceMemberEvidence(String serviceId, String deploymentScope, String memberId,
                                    String observerId, boolean functional, Instant observedAt,
                                    Instant validUntil, boolean authoritative, String capabilityPath,
                                    long decisionEpoch) {
    /** Preserves existing non-audit test and evidence sources without claiming a control decision epoch. */
    public ServiceMemberEvidence(String serviceId, String deploymentScope, String memberId,
                                 String observerId, boolean functional, Instant observedAt,
                                 Instant validUntil, boolean authoritative) {
        this(serviceId, deploymentScope, memberId, observerId, functional, observedAt, validUntil,
                authoritative, serviceId, 0);
    }
    /**
     * Rejects malformed identities and non-positive evidence intervals.
     *
     * @throws NullPointerException if a required identity or time is null
     * @throws IllegalArgumentException if identifiers or the positive evidence interval are invalid
     */
    public ServiceMemberEvidence {
        Objects.requireNonNull(serviceId, "serviceId");
        Objects.requireNonNull(deploymentScope, "deploymentScope");
        Objects.requireNonNull(memberId, "memberId");
        Objects.requireNonNull(observerId, "observerId");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        Objects.requireNonNull(capabilityPath, "capabilityPath");
        if (!serviceId.matches("[a-z][a-z0-9-]{0,63}")
                || !deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !memberId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || !observerId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || !capabilityPath.matches("[a-z][a-z0-9-]{0,63}") || decisionEpoch < 0
                || !validUntil.isAfter(observedAt)) {
            throw new IllegalArgumentException("service member evidence is malformed");
        }
    }

    /**
     * Returns true only while qualified evidence is current and not future-dated.
     *
     * @param now trusted assessment time
     * @return true when authoritative and {@code observedAt <= now < validUntil}
     * @throws NullPointerException if {@code now} is null
     */
    public boolean isCurrentAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return authoritative && !observedAt.isAfter(now) && validUntil.isAfter(now);
    }
}