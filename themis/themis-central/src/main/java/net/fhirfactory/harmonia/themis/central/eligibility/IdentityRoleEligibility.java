/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.eligibility;

import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
/** Central-owned eligibility source; IdP claims alone cannot make an identity eligible for a Role. */
@FunctionalInterface
public interface IdentityRoleEligibility {
    /** Checks an authenticated identity against current governed assignments and repository Role definitions. */
    boolean isEligible(VerifiedIdentity identity, String roleId, PolicyRepositoryContent currentContent);
}