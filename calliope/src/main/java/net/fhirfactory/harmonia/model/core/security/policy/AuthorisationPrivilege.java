/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
/** A complete policy-side privilege envelope evaluated with one concern. */
public final class AuthorisationPrivilege extends SecurityContext {
    /** Creates an immutable privilege envelope. */
    public AuthorisationPrivilege(
            List<TopicMask> informationEnvelope,
            List<TopicMask> functionEnvelope,
            TemporalBoundary temporalEnvelope,
            LocationBoundary locationEnvelope) {
        super(informationEnvelope, functionEnvelope, temporalEnvelope, locationEnvelope);
    }
}