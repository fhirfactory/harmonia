/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;

/**
 * Immutable named profile containing references to complete items and ordinary
 * profiles. Role-to-profile legality is checked against the complete repository
 * by Themis Core.
 */
public class AuthorisationProfile {
    private final String id;
    private final String name;
    private final List<String> authorisationProfileItemIds;
    private final List<String> containedProfileIds;

    /** Creates a profile from immutable identity and reference values. */
    public AuthorisationProfile(
            String id,
            String name,
            List<String> authorisationProfileItemIds,
            List<String> containedProfileIds) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.authorisationProfileItemIds = List.copyOf(
                Objects.requireNonNull(authorisationProfileItemIds, "authorisationProfileItemIds"));
        this.containedProfileIds = List.copyOf(Objects.requireNonNull(containedProfileIds, "containedProfileIds"));
    }

    /** Returns the stable profile identifier. */
    public String id() {
        return id;
    }

    /** Returns the governed profile name. */
    public String name() {
        return name;
    }

    /** Returns item identifiers in authoring order. */
    public List<String> authorisationProfileItemIds() {
        return authorisationProfileItemIds;
    }

    /** Returns ordinary-profile identifiers in authoring order. */
    public List<String> containedProfileIds() {
        return containedProfileIds;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}