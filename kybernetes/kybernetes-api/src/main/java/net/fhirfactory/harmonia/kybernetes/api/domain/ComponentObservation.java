/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

/**
 * A bounded-lifetime report about one component incarnation. It is an observation,
 * not durable authority; Central qualifies it against freshness and policy before use.
 *
 * @param identity Calliope instance reference and its process incarnation
 * @param componentId stable administrator-facing component identifier
 * @param capabilities capabilities the component claims to provide
 * @param availability reported operational availability
 * @param quality source qualification of the evidence
 * @param observedAt time the source made the observation
 * @param validUntil latest time the observation may be considered current
 */
public record ComponentObservation(ComponentIdentity identity, String componentId, Set<String> capabilities,
                                   Availability availability, EvidenceQuality quality,
                                   Instant observedAt, Instant validUntil) {
    /**
     * Validates bounded identifiers, copies mutable inputs and enforces a positive evidence interval. A capability
     * set is copied so later caller mutation cannot change evidence after it has been admitted.
     *
     * @throws NullPointerException if a required component is null
     * @throws IllegalArgumentException if an identifier is malformed or {@code validUntil} is not after
     *                                  {@code observedAt}
     */
    public ComponentObservation {
        Objects.requireNonNull(identity, "identity");
        requireIdentifier(componentId, "componentId");
        capabilities = Set.copyOf(Objects.requireNonNull(capabilities, "capabilities"));
        if (capabilities.stream().anyMatch(value -> !validIdentifier(value))) {
            throw new IllegalArgumentException("capability identifier is malformed");
        }
        Objects.requireNonNull(availability, "availability");
        Objects.requireNonNull(quality, "quality");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        if (!validUntil.isAfter(observedAt)) {
            throw new IllegalArgumentException("validUntil must be after observedAt");
        }
    }

    /**
     * Returns whether the evidence is within its half-open validity interval at the supplied trusted time.
     * A future-dated observation is not fresh; callers must supply their trusted evaluation time.
     *
     * @param now trusted evaluation time
     * @return {@code true} when {@code observedAt <= now < validUntil}
     * @throws NullPointerException if {@code now} is null
     */
    public boolean isFreshAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return !now.isBefore(observedAt) && now.isBefore(validUntil);
    }

    /**
     * Rejects absent or unsafe wire identifiers before they can become registry or policy keys.
     *
     * @param value candidate identifier
     * @param name field name used in a safe validation error
     * @throws NullPointerException if {@code value} is null
     * @throws IllegalArgumentException if the value is outside the shared identifier grammar
     */
    private static void requireIdentifier(String value, String name) {
        Objects.requireNonNull(value, name);
        if (!validIdentifier(value)) {
            throw new IllegalArgumentException(name + " is malformed");
        }
    }

    /**
     * Applies the bounded lower-case-leading identifier grammar shared by observations and target declarations.
     *
     * @param value candidate identifier
     * @return true only when the complete bounded grammar matches
     */
    private static boolean validIdentifier(String value) {
        return value != null && value.matches("[a-z][A-Za-z0-9._-]{0,127}");
    }
}