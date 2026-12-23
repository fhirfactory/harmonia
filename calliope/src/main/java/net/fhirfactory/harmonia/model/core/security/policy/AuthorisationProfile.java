/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.util.List;
import java.util.Objects;
/**
 * Immutable named composition of references to complete authorisation items and ordinary profiles.
 * This model stores identity and edges rather than copying policy rules; Themis Core resolves the full
 * repository graph, detects missing references/cycles and applies Role-specific legality constraints.
 * A plain profile is not identity authority and must not be used in place of a selected {@link Role}.
 */
public class AuthorisationProfile {
    private final String id;
    private final String name;
    private final List<String> authorisationProfileItemIds;
    private final List<String> containedProfileIds;

    /**
     * Creates a profile whose reference lists preserve authoring order and cannot be mutated afterward.
     * Referenced entities are resolved and validated by Core against complete repository content.
     *
     * @param id stable repository identifier for this profile
     * @param name governed display name
     * @param authorisationProfileItemIds identifiers of complete items composed by this profile
     * @param containedProfileIds identifiers of nested ordinary profiles
     * @throws NullPointerException if either reference list is {@code null}
     * @throws IllegalArgumentException if id or name is {@code null} or blank
     */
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

    /**
     * Returns the stable key used to resolve this profile in repository content.
     *
     * @return non-blank profile identifier
     */
    public String id() {
        return id;
    }

    /**
     * Returns the human-readable governed name; policy matching uses identifiers and references instead.
     *
     * @return non-blank profile name
     */
    public String name() {
        return name;
    }

    /**
     * Returns complete-item references in their preserved authoring order.
     *
     * @return immutable list of item identifiers, possibly empty when the profile composes nested profiles
     */
    public List<String> authorisationProfileItemIds() {
        return authorisationProfileItemIds;
    }

    /**
     * Returns ordinary nested-profile references in their preserved authoring order.
     *
     * @return immutable list of profile identifiers; Role legality is checked by Core
     */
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