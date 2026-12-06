/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Objects;

/** A governed policy definition name, distinct from profile-item mnemonics. */
public record NamedPolicy(String id, String name) {
    /** Validates stable identity and human-readable governed name. */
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