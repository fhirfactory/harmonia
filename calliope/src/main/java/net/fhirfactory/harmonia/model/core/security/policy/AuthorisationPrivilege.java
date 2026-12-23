/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
/**
 * Complete policy-side privilege envelope describing the information, function, temporal and location
 * scope a policy item may grant. Core evaluates it with one concern as part of the indivisible item;
 * matching dimensions cannot be combined across separate privileges to manufacture a partial grant.
 */
public final class AuthorisationPrivilege extends SecurityContext {
    /**
     * Creates a privilege with explicit non-empty information/function selectors and boundary descriptors.
     *
     * @param informationEnvelope OR alternatives for the information concepts the privilege covers
     * @param functionEnvelope OR alternatives for the functions the privilege permits
     * @param temporalEnvelope explicit temporal boundary descriptor
     * @param locationEnvelope explicit location boundary descriptor
     * @throws NullPointerException if a selector list or boundary is {@code null}
     * @throws IllegalArgumentException if either selector list is empty
     */
    public AuthorisationPrivilege(
            List<TopicMask> informationEnvelope,
            List<TopicMask> functionEnvelope,
            TemporalBoundary temporalEnvelope,
            LocationBoundary locationEnvelope) {
        super(informationEnvelope, functionEnvelope, temporalEnvelope, locationEnvelope);
    }
}