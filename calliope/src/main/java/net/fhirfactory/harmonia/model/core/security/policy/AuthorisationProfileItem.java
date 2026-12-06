/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;

import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
/**
 * The indivisible policy decision unit. Concerns and privileges in this item
 * are evaluated together; distinct additive items may be OR-combined only after
 * each complete item has been adjudicated.
 */
public record AuthorisationProfileItem(
        String id,
        String name,
        List<AuthorisationConcern> securityConcerns,
        List<AuthorisationPrivilege> grantedPrivileges,
        AuthorisationProfileItemAdjudicationStrategy strategy) {
    /** Makes immutable list snapshots while leaving semantic validation to Themis Core. */
    public AuthorisationProfileItem {
        requireText(id, "id");
        requireText(name, "name");
        securityConcerns = List.copyOf(Objects.requireNonNull(securityConcerns, "securityConcerns"));
        grantedPrivileges = List.copyOf(Objects.requireNonNull(grantedPrivileges, "grantedPrivileges"));
        Objects.requireNonNull(strategy, "strategy");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}