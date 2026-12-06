/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
/**
 * Immutable full repository content candidate. Validation of references,
 * composition cycles and unsupported strategies is owned by Themis Core.
 */
public record PolicyRepositoryContent(
        String softwareRelease,
        Map<String, NamedPolicy> policies,
        Map<String, AuthorisationProfileItem> profileItems,
        Map<String, AuthorisationProfile> profiles,
        Map<String, Role> roles) {
    /** Copies maps into key-sorted immutable snapshots for deterministic projection. */
    public PolicyRepositoryContent {
        requireText(softwareRelease, "softwareRelease");
        policies = immutableSorted(policies, "policies");
        profileItems = immutableSorted(profileItems, "profileItems");
        profiles = immutableSorted(profiles, "profiles");
        roles = immutableSorted(roles, "roles");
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