/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
/**
 * Immutable policy-side envelope over information, function, time and location.
 *
 * <p>Alternative masks within an information or function envelope are ORed;
 * the four dimensions are combined by the adjudicator using AND. Empty lists
 * are rejected rather than being interpreted as universal.</p>
 */
public class SecurityContext {
    private final List<TopicMask> informationEnvelope;
    private final List<TopicMask> functionEnvelope;
    private final TemporalBoundary temporalEnvelope;
    private final LocationBoundary locationEnvelope;

    /** Creates a defensive policy-envelope snapshot. */
    public SecurityContext(
            List<TopicMask> informationEnvelope,
            List<TopicMask> functionEnvelope,
            TemporalBoundary temporalEnvelope,
            LocationBoundary locationEnvelope) {
        this.informationEnvelope = requireMasks(informationEnvelope, "informationEnvelope");
        this.functionEnvelope = requireMasks(functionEnvelope, "functionEnvelope");
        this.temporalEnvelope = Objects.requireNonNull(temporalEnvelope, "temporalEnvelope");
        this.locationEnvelope = Objects.requireNonNull(locationEnvelope, "locationEnvelope");
    }

    /** Returns the immutable information selector alternatives. */
    public List<TopicMask> informationEnvelope() {
        return informationEnvelope;
    }

    /** Returns the immutable function selector alternatives. */
    public List<TopicMask> functionEnvelope() {
        return functionEnvelope;
    }

    /** Returns the explicit temporal boundary. */
    public TemporalBoundary temporalEnvelope() {
        return temporalEnvelope;
    }

    /** Returns the explicit location boundary. */
    public LocationBoundary locationEnvelope() {
        return locationEnvelope;
    }

    /** Matches a concrete Topic against any information selector. */
    public boolean matchesInformation(Topic topic) {
        return topic != null && informationEnvelope.stream().anyMatch(mask -> mask.matches(topic));
    }

    /** Matches a concrete Topic against any function selector. */
    public boolean matchesFunction(Topic topic) {
        return topic != null && functionEnvelope.stream().anyMatch(mask -> mask.matches(topic));
    }

    /** Reports whether both policy-side boundary predicates are supported in R1/R2. */
    public boolean hasSupportedR1R2Boundaries() {
        return temporalEnvelope.isSupportedForR1R2() && locationEnvelope.isSupportedForR1R2();
    }

    private static List<TopicMask> requireMasks(List<TopicMask> masks, String field) {
        List<TopicMask> snapshot = List.copyOf(Objects.requireNonNull(masks, field));
        if (snapshot.isEmpty()) {
            throw new IllegalArgumentException(field + " must be explicit and non-empty");
        }
        return snapshot;
    }
}