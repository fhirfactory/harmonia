/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.eligibility;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
/**
 * Central-owned source of durable identity-to-Role eligibility. A successfully authenticated IdP identity is not
 * automatically eligible; the queried Role must exist in the current governed repository and a Central assignment
 * must be active in the authoritative eligibility store.
 */
@FunctionalInterface
public interface IdentityRoleEligibility {
    /**
     * Checks whether a verified identity has an active assignment to a Role present in current content.
     *
     * @param identity provider-independent identity established by a trusted verifier
     * @param roleId selected Role identifier requested for a Passport
     * @param currentContent complete current repository used to verify the Role exists
     * @return {@code true} only when both current policy definition and durable eligibility are established
     */
    boolean isEligible(VerifiedIdentity identity, String roleId, PolicyRepositoryContent currentContent);
}