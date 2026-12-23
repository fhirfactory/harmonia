/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Objects;
/**
 * Stable repository identity and governed display name for a named policy definition. It remains distinct
 * from an AuthorisationProfileItem mnemonic so repository structure does not conflate policy identity with
 * a vocabulary label used during adjudication.
 */
public record NamedPolicy(String id, String name) {
    /**
     * Requires explicit stable identity and display text before this value enters repository content.
     *
     * @param id stable identifier used for repository lookup
     * @param name governed human-readable policy name
     * @throws NullPointerException if either value is {@code null}
     * @throws IllegalArgumentException if either value is blank
     */
    public NamedPolicy {
        requireText(id, "id");
        requireText(name, "name");
    }

    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}