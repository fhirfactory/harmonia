/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;

/**
 * Root-scoped local designation composed from namespace, qualifier, and value; it is not a globally managed identity.
 * @param scope local identifier namespace within the contained root
 * @param qualifier type or purpose of the designation
 * @param value identifier value in that scope and qualifier
 */
public record LocalIdentifier(String scope, String qualifier, String value) {
    /** Requires all identifier components to be non-null and non-blank.
     * @param scope local identifier namespace within the contained root
     * @param qualifier type or purpose of the designation
     * @param value identifier value in that scope and qualifier
     * @throws NullPointerException if a component is {@code null}
     * @throws IllegalArgumentException if a component is blank
     */
    public LocalIdentifier {
        requireText(scope, "scope");
        requireText(qualifier, "qualifier");
        requireText(value, "value");
    }

    /** Enforces the non-null, non-blank condition for one identifier component.
     * @param value component text
     * @param name component name used in failure messages
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IllegalArgumentException if {@code value} is blank
     */
    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}