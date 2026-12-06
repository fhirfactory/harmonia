/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.eligibility;


import net.fhirfactory.harmonia.model.core.security.policy.Role;

/** Assignment committed but the resulting mandatory authoritative audit was not confirmed. */
public final class RoleAssignmentAuditUnconfirmedException extends RuntimeException {
    private final long authorityEpoch;

    public RoleAssignmentAuditUnconfirmedException(long authorityEpoch) {
        super("Role assignment committed but mandatory completion audit is unresolved");
        this.authorityEpoch = authorityEpoch;
    }

    public long authorityEpoch() {
        return authorityEpoch;
    }
}