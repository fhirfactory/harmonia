/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.distribution.valuesets.SatelliteControlOperation;

/**
 * Current-policy gate for each distinct Satellite control action. Successful registration does not cache permission;
 * implementations must establish identity, node binding, Role eligibility and current repository adjudication each time.
 */
@FunctionalInterface
public interface SatelliteControlAuthorizer {
    /**
     * Determines whether the verified identity bound to one deployment node may perform one current control action.
     *
     * @param identity externally verified provider-independent identity
     * @param satelliteNodeId configured deployment identity asserted by the authenticated transport member
     * @param operation fixed REGISTER/HEARTBEAT/POLL/RETRIEVE operation kind
     * @param currentContent complete authoritative repository content
     * @param currentRevision established revision bound to that content
     * @return true only after current Role eligibility and current-policy PERMIT are established
     */
    boolean authorize(VerifiedIdentity identity, String satelliteNodeId, SatelliteControlOperation operation,
                      PolicyRepositoryContent currentContent, RepositoryRevision currentRevision);
}