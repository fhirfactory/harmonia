/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
/**
 * Indicates a Role eligibility grant committed but its required protected occurrence evidence could not be
 * confirmed. Identity, Role and authority epoch are preserved for reconciliation; the grant must not be repeated
 * automatically and the exception does not masquerade as an authoritative Kleio audit event.
 */
public final class BootstrapRoleEligibilityUncertainException extends RuntimeException {
    private final String targetIdentityId;
    private final String roleId;
    private final long authorityEpoch;

    /**
     * Preserves the exact eligibility grant identifiers and new authority epoch for investigation.
     *
     * @param targetIdentityId verified identity receiving the grant
     * @param roleId selected Role identifier that was committed
     * @param authorityEpoch epoch returned by the eligibility ledger
     * @param cause journal or post-commit failure preventing evidence confirmation
     */
    public BootstrapRoleEligibilityUncertainException(String targetIdentityId, String roleId,
                                                      long authorityEpoch, Throwable cause) {
        super("Bootstrap Role grant committed but source-occurrence evidence is unresolved", cause);
        this.targetIdentityId = targetIdentityId;
        this.roleId = roleId;
        this.authorityEpoch = authorityEpoch;
    }

    /**
     * Returns the verified identity whose eligibility grant may require reconciliation.
     *
     * @return target identity's stable internal identifier
     */
    public String targetIdentityId() {
        return targetIdentityId;
    }

    /**
     * Returns the Role identifier associated with the committed grant.
     *
     * @return selected policy Role ID
     */
    public String roleId() {
        return roleId;
    }

    /**
     * Returns the resulting authority epoch used to identify the grant's current status.
     *
     * @return committed eligibility authority epoch
     */
    public long authorityEpoch() {
        return authorityEpoch;
    }
}