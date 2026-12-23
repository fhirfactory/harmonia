/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
/**
 * Selected identity-authority composition root, specialising an ordinary profile with the same
 * immutable reference structure. A Passport selects one Role; Core resolves its complete composition
 * against the repository and rejects Roles nested under profiles or other Roles, preventing ambiguous
 * authority roots.
 */
public final class Role extends AuthorisationProfile {
    /**
     * Creates a Role from stable identity and references to its complete policy composition.
     * Repository-wide checks, including nested Role prohibition and reference completeness, occur in Core.
     *
     * @param id stable repository identifier for the Role
     * @param name governed Role name
     * @param authorisationProfileItemIds identifiers of complete items directly included by this Role
     * @param containedProfileIds identifiers of ordinary profiles included in the Role composition
     * @throws NullPointerException if either reference list is {@code null}
     * @throws IllegalArgumentException if id or name is {@code null} or blank
     */
    public Role(
            String id,
            String name,
            List<String> authorisationProfileItemIds,
            List<String> containedProfileIds) {
        super(id, name, authorisationProfileItemIds, containedProfileIds);
    }
}