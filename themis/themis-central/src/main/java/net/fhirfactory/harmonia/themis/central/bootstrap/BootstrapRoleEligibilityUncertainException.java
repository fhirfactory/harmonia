/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.bootstrap;


import net.fhirfactory.harmonia.model.core.security.policy.Role;

/** Bootstrap Role grant committed but its protected source-occurrence evidence is unresolved. */
public final class BootstrapRoleEligibilityUncertainException extends RuntimeException {
    private final String targetIdentityId;
    private final String roleId;
    private final long authorityEpoch;

    public BootstrapRoleEligibilityUncertainException(String targetIdentityId, String roleId,
                                                      long authorityEpoch, Throwable cause) {
        super("Bootstrap Role grant committed but source-occurrence evidence is unresolved", cause);
        this.targetIdentityId = targetIdentityId;
        this.roleId = roleId;
        this.authorityEpoch = authorityEpoch;
    }

    public String targetIdentityId() {
        return targetIdentityId;
    }

    public String roleId() {
        return roleId;
    }

    public long authorityEpoch() {
        return authorityEpoch;
    }
}