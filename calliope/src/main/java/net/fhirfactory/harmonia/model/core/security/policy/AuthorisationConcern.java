/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
/**
 * Complete policy-side concern pairing an information/function/time/location envelope with the
 * security requirements it supports. Core adjudicates each concern as a whole; a partial match cannot
 * be assembled from another concern, preserving the accepted complete-item semantics. The requirement
 * selectors are immutable data and do not establish the trustworthiness of request facts.
 */
public final class AuthorisationConcern extends SecurityContext {
    private final List<TopicMask> supportedSecurityRequirements;

    /**
     * Creates a complete concern and snapshots its supported security-requirement selectors.
     *
     * @param informationEnvelope explicit non-empty information selectors
     * @param functionEnvelope explicit non-empty function selectors
     * @param temporalEnvelope explicit temporal boundary descriptor
     * @param locationEnvelope explicit location boundary descriptor
     * @param supportedSecurityRequirements non-empty selectors for the requirements this concern supports
     * @throws NullPointerException if a boundary or list is absent
     * @throws IllegalArgumentException if either inherited selector list is empty or a required value is absent
     */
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

    /**
     * Returns the immutable OR alternatives describing supported security requirements for this concern.
     *
     * @return non-empty selector list copied at construction time
     */
    public List<TopicMask> supportedSecurityRequirements() {
        return supportedSecurityRequirements;
    }
}