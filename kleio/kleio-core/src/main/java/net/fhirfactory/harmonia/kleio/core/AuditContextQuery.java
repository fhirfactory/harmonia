/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Immutable internal metadata-only selector; it never requests or returns captured Value bytes.
 *
 * @param capturedFromInclusive inclusive lower capture-time boundary
 * @param capturedBeforeExclusive exclusive upper capture-time boundary
 * @param origin exact source component identity filter
 * @param classification complete version-qualified classification Topic filter
 * @param routeHop exact component identity searched across ordered route records
 * @param compartment complete version-qualified requirement Topic filter
 * @param limit positive maximum number of Context records returned by one selection
 */
public record AuditContextQuery(Optional<Instant> capturedFromInclusive,
                                Optional<Instant> capturedBeforeExclusive,
                                Optional<SoftwareComponentInstanceReference> origin,
                                Optional<Topic> classification,
                                Optional<SoftwareComponentInstanceReference> routeHop,
                                Optional<Topic> compartment,
                                int limit) {
    /** Validates filter containers and prevents inverted or empty time ranges. */
    public AuditContextQuery {
        Objects.requireNonNull(capturedFromInclusive, "capturedFromInclusive");
        Objects.requireNonNull(capturedBeforeExclusive, "capturedBeforeExclusive");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(classification, "classification");
        Objects.requireNonNull(routeHop, "routeHop");
        Objects.requireNonNull(compartment, "compartment");
        if (limit < 1) {
            throw new IllegalArgumentException("A metadata query limit must be positive");
        }
        if (capturedFromInclusive.isPresent() && capturedBeforeExclusive.isPresent()
                && !capturedFromInclusive.orElseThrow().isBefore(capturedBeforeExclusive.orElseThrow())) {
            throw new IllegalArgumentException("The captured-time interval must be non-empty");
        }
    }

}