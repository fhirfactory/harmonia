/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;

/** Host-configured Themis policy gate for Satellite component registration. */
@FunctionalInterface
public interface SatelliteRegistrationAuthorizer {
    /** Checks verified component identity against configured registration policy and current repository. */
    boolean authorize(VerifiedIdentity identity, String satelliteNodeId,
                      PolicyRepositoryContent currentRepository);
}