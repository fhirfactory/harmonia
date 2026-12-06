/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;

/**
 * The selected identity-authority composition root, specialising an ordinary
 * profile. Roles are not legal children of profiles or other Roles.
 */
public final class Role extends AuthorisationProfile {
    /** Creates a Role from stable identity and profile references. */
    public Role(
            String id,
            String name,
            List<String> authorisationProfileItemIds,
            List<String> containedProfileIds) {
        super(id, name, authorisationProfileItemIds, containedProfileIds);
    }
}