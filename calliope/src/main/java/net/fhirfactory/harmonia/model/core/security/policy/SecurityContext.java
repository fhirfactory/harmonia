/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
/**
 * Immutable policy-side envelope over information, function, time and location, shared by concerns and
 * privileges rather than containing adjudication behaviour or caller authority.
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

    /**
     * Snapshots non-empty information and function selectors and requires explicit time and location bounds.
     * Empty selectors are rejected because treating absence as a wildcard would silently widen policy.
     *
     * @param informationEnvelope OR alternatives for the addressed information concepts
     * @param functionEnvelope OR alternatives for the requested functions
     * @param temporalEnvelope explicit universal or constrained temporal boundary
     * @param locationEnvelope explicit universal or constrained location boundary
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if either selector list is empty
     */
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

    /**
     * Returns immutable information selector alternatives; each alternative is evaluated independently.
     *
     * @return non-empty copied information selector list
     */
    public List<TopicMask> informationEnvelope() {
        return informationEnvelope;
    }

    /**
     * Returns immutable function selector alternatives; each alternative is evaluated independently.
     *
     * @return non-empty copied function selector list
     */
    public List<TopicMask> functionEnvelope() {
        return functionEnvelope;
    }

    /**
     * Returns the temporal boundary descriptor; a constrained value is not thereby supported at runtime.
     *
     * @return explicit temporal boundary
     */
    public TemporalBoundary temporalEnvelope() {
        return temporalEnvelope;
    }

    /**
     * Returns the location boundary descriptor; a constrained value is not thereby supported at runtime.
     *
     * @return explicit location boundary
     */
    public LocationBoundary locationEnvelope() {
        return locationEnvelope;
    }

    /**
     * Tests whether any information selector matches the supplied concrete concept; absence is never a match.
     *
     * @param topic concrete information concept, or {@code null} when unavailable
     * @return {@code true} only when a non-null topic matches at least one selector
     */
    public boolean matchesInformation(Topic topic) {
        return topic != null && informationEnvelope.stream().anyMatch(mask -> mask.matches(topic));
    }

    /**
     * Tests whether any function selector matches the supplied concrete function; absence is never a match.
     *
     * @param topic concrete requested function, or {@code null} when unavailable
     * @return {@code true} only when a non-null topic matches at least one selector
     */
    public boolean matchesFunction(Topic topic) {
        return topic != null && functionEnvelope.stream().anyMatch(mask -> mask.matches(topic));
    }

    /**
     * Checks whether both boundary descriptors use the explicitly supported R1/R2 representation.
     * Unsupported constrained values remain representable but must cause fail-closed adjudication.
     *
     * @return {@code true} only when both temporal and location boundaries are supported
     */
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