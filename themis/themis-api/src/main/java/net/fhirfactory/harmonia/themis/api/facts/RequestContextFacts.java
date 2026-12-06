/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.facts;

import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;

import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
/** Trusted non-IU request facts established by a host-owned boundary. */
public record RequestContextFacts(
        FactsStatus status,
        Topic targetIUConcept,
        Topic requestedFunction,
        Instant associatedInstant,
        String associatedLocation) {
    /** Requires complete context only when status asserts verified authority. */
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