/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
/**
 * Host-configured Themis policy gate for allowing a verified Satellite component to join Central's control group.
 * The implementation evaluates the identity and requested node against current repository policy; cryptographic
 * authentication of the external evidence occurs before this boundary.
 */
@FunctionalInterface
public interface SatelliteRegistrationAuthorizer {
    /**
     * Evaluates whether a verified component identity may register under the supplied deployment node identity.
     *
     * @param identity provider-independent identity established by the trusted verifier
     * @param satelliteNodeId stable deployment identity presented by the node
     * @param currentRepository complete currently committed policy content
     * @return {@code true} only when current policy explicitly permits registration
     */
    boolean authorize(VerifiedIdentity identity, String satelliteNodeId,
                      PolicyRepositoryContent currentRepository);
}