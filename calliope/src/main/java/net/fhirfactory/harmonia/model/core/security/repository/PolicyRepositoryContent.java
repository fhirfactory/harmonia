/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
/**
 * Immutable full-repository content candidate for one software release, containing policy definitions,
 * complete profile items, ordinary profiles and Role roots. Maps are copied into key-sorted snapshots so
 * canonical projection is deterministic and callers cannot mutate the candidate after construction.
 * Themis Core remains responsible for cross-reference validity, graph-cycle checks and executable strategy
 * support; creating this value alone does not make it an accepted or active repository revision.
 */
public record PolicyRepositoryContent(
        String softwareRelease,
        Map<String, NamedPolicy> policies,
        Map<String, AuthorisationProfileItem> profileItems,
        Map<String, AuthorisationProfile> profiles,
        Map<String, Role> roles,
        Map<String, RoleRetrievalScope> roleRetrievalScopes) {
    /** Retains source compatibility for repository revisions with no Role retrieval scopes. */
    public PolicyRepositoryContent(
            String softwareRelease,
            Map<String, NamedPolicy> policies,
            Map<String, AuthorisationProfileItem> profileItems,
            Map<String, AuthorisationProfile> profiles,
            Map<String, Role> roles) {
        this(softwareRelease, policies, profileItems, profiles, roles, Map.of());
    }
    /**
     * Captures every repository collection as an immutable, key-sorted snapshot for canonical serialization.
     *
     * @param softwareRelease software release identity associated with this policy content
     * @param policies named policy definitions keyed by their stable identifier
     * @param profileItems complete authorisation items keyed by identifier
     * @param profiles ordinary profile compositions keyed by identifier
     * @param roles selectable identity-authority composition roots keyed by identifier
     * @param roleRetrievalScopes optional retrieval scope keyed by Role identifier
     * @throws NullPointerException if a map or map value is {@code null}
     * @throws IllegalArgumentException if the release or any map key is blank
     */
    public PolicyRepositoryContent {
        requireText(softwareRelease, "softwareRelease");
        policies = immutableSorted(policies, "policies");
        profileItems = immutableSorted(profileItems, "profileItems");
        profiles = immutableSorted(profiles, "profiles");
        roles = immutableSorted(roles, "roles");
        roleRetrievalScopes = immutableSorted(roleRetrievalScopes, "roleRetrievalScopes");
    }

    private static <T> Map<String, T> immutableSorted(Map<String, T> source, String field) {
        Objects.requireNonNull(source, field);
        TreeMap<String, T> copy = new TreeMap<>();
        source.forEach((key, value) -> {
            requireText(key, field + " key");
            Objects.requireNonNull(value, field + " value");
            copy.put(key, value);
        });
        return Collections.unmodifiableMap(copy);
    }

    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}