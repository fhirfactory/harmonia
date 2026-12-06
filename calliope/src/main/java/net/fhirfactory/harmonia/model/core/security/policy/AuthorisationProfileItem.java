/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
/**
 * Indivisible policy decision unit pairing security concerns, granted privileges and one adjudication
 * strategy. Core evaluates every required concern and privilege relationship within this item before it
 * contributes a result; distinct additive items may be OR-combined only after complete-item adjudication.
 * This model can retain a blocking strategy, but the current foundation reports it unsupported rather
 * than silently interpreting it as an additive grant.
 */
public record AuthorisationProfileItem(
        String id,
        String name,
        List<AuthorisationConcern> securityConcerns,
        List<AuthorisationPrivilege> grantedPrivileges,
        AuthorisationProfileItemAdjudicationStrategy strategy) {
    /**
     * Preserves the supplied item structure while freezing both lists against caller mutation.
     * Cross-reference, completeness and strategy-support checks require whole repository context and occur
     * in Themis Core rather than in this Calliope information model.
     *
     * @param id stable repository identifier for this complete decision unit
     * @param name governed human-readable item name
     * @param securityConcerns complete concern alternatives and requirements for matching
     * @param grantedPrivileges complete privilege envelopes that may be granted on a match
     * @param strategy represented adjudication strategy, including strategies not executable in this release
     * @throws IllegalArgumentException if id or name is {@code null} or blank
     * @throws NullPointerException if either list or the strategy is {@code null}
     */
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