/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.eligibility;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
/**
 * Indicates a Role assignment or withdrawal committed but its mandatory completion audit was not confirmed. The
 * epoch identifies the committed authority change for reconciliation; the caller must not repeat the mutation
 * blindly, and this exception does not claim that Kleio accepted the event.
 */
public final class RoleAssignmentAuditUnconfirmedException extends RuntimeException {
    private final long authorityEpoch;

    /**
     * Preserves the new epoch so the committed assignment state can be reconciled with audit evidence.
     *
     * @param authorityEpoch epoch advanced by the durable eligibility transaction
     */
    public RoleAssignmentAuditUnconfirmedException(long authorityEpoch) {
        super("Role assignment committed but mandatory completion audit is unresolved");
        this.authorityEpoch = authorityEpoch;
    }

    /**
     * Returns the authority epoch produced by the committed change.
     *
     * @return resulting Passport authority epoch
     */
    public long authorityEpoch() {
        return authorityEpoch;
    }
}