/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
/**
 * A complete policy concern: its envelope and supported security requirements
 * are evaluated together, never combined with another concern to fill gaps.
 */
public final class AuthorisationConcern extends SecurityContext {
    private final List<TopicMask> supportedSecurityRequirements;

    /** Creates an immutable concern with an explicit requirement-support list. */
    public AuthorisationConcern(
            List<TopicMask> informationEnvelope,
            List<TopicMask> functionEnvelope,
            TemporalBoundary temporalEnvelope,
            LocationBoundary locationEnvelope,
            List<TopicMask> supportedSecurityRequirements) {
        super(informationEnvelope, functionEnvelope, temporalEnvelope, locationEnvelope);
        this.supportedSecurityRequirements = List.copyOf(
                Objects.requireNonNull(supportedSecurityRequirements, "supportedSecurityRequirements"));
    }

    /** Returns the immutable security-requirement selector alternatives. */
    public List<TopicMask> supportedSecurityRequirements() {
        return supportedSecurityRequirements;
    }
}