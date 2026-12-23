/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.facts;

import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
/**
 * Trusted non-IU facts for a request, established by the host boundary rather than accepted from caller
 * assertions. Verified status requires the complete concept, function, time and location tuple; any other
 * status preserves failure explicitly so missing context cannot become an unconstrained match.
 */
public record RequestContextFacts(
        FactsStatus status,
        Topic targetIUConcept,
        Topic requestedFunction,
        Instant associatedInstant,
        String associatedLocation,
        boolean informationUnitRequired,
        String invocationContext) {
    /** A legacy source verifies the original tuple only. It cannot assert differentiated invocation rights. */
    public RequestContextFacts(FactsStatus status, Topic concept, Topic function, Instant at,
                               String location, boolean requiresUnit) {
        this(status, concept, function, at, location, requiresUnit, null);
    }

    /**
     * Preserves legacy trusted-context sources as InformationUnit-required by default.
     *
     * @param status result of the trusted context lookup
     * @param targetIUConcept authoritative target information concept when verified
     * @param requestedFunction authoritative function represented by the host operation when verified
     * @param associatedInstant trusted operation time when verified
     * @param associatedLocation trusted non-blank location value when verified
     */
    public RequestContextFacts(FactsStatus status, Topic targetIUConcept, Topic requestedFunction,
                               Instant associatedInstant, String associatedLocation) {
        this(status, targetIUConcept, requestedFunction, associatedInstant, associatedLocation, true);
    }

    /**
     * Requires all contextual facts when the source claims they were verified, while preserving incomplete
     * values for explicit unavailable/invalid results.
     *
     * @param status result of the trusted context lookup
     * @param targetIUConcept authoritative target information concept when verified
     * @param requestedFunction authoritative function represented by the host operation when verified
     * @param associatedInstant trusted operation time when verified
     * @param associatedLocation trusted non-blank location value when verified
     * @param invocationContext independent host invocation identity, absent for legacy facts
     * @param informationUnitRequired host-registration decision controlling whether IU facts are required
     * @throws NullPointerException if status is {@code null} or a verified tuple field is absent
     * @throws IllegalArgumentException if verified location is blank
     */
    public RequestContextFacts {
        Objects.requireNonNull(status, "status");
        if (status == FactsStatus.VERIFIED) {
            Objects.requireNonNull(targetIUConcept, "verified targetIUConcept");
            Objects.requireNonNull(requestedFunction, "verified requestedFunction");
            Objects.requireNonNull(associatedInstant, "verified associatedInstant");
            Objects.requireNonNull(associatedLocation, "verified associatedLocation");
            if (associatedLocation.isBlank()) {
                throw new IllegalArgumentException("verified associatedLocation must not be blank");
            }
        }
    }
}