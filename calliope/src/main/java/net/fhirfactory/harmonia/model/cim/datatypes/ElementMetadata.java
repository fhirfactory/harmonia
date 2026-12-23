/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;
import java.util.Map;

/**
 * FHIR Element metadata shared by datatype values, with primitive metadata keyed to represented field occurrences.
 * @param id element identifier, when present
 * @param extensions additional extensions that do not alter the meaning of the containing element
 * @param modifierExtensions extensions that may change the interpretation of the containing element
 * @param primitiveMetadata metadata associated with primitive field occurrences
 */
public record ElementMetadata(
        String id,
        List<Extension> extensions,
        List<Extension> modifierExtensions,
        Map<String, PrimitiveMetadata> primitiveMetadata) {
    /** Normalizes repeated fields and verifies primitive metadata keys and values.
     * @param id element identifier, when present
     * @param extensions additional extensions
     * @param modifierExtensions modifier extensions
     * @param primitiveMetadata metadata keyed by field occurrence
     * @throws NullPointerException if a collection, map, key, or map value is {@code null}
     * @throws IllegalArgumentException if a primitive metadata key is blank
     */
    public ElementMetadata {
        extensions = Checks.list(extensions, "extensions");
        modifierExtensions = Checks.list(modifierExtensions, "modifierExtensions");
        primitiveMetadata = Map.copyOf(primitiveMetadata);
        primitiveMetadata.forEach((key, value) -> {
            Checks.nonBlank(key, "primitiveMetadata key");
            if (value == null) {
                throw new IllegalArgumentException("primitiveMetadata values must not be null");
            }
        });
    }

    /** Returns the shared metadata value with no identifier or child metadata.
     * @return immutable empty element metadata
     */
    public static ElementMetadata empty() {
        return EmptyHolder.EMPTY;
    }

    /** Indicates whether any extension or primitive metadata is present.
     * @return {@code true} when a child-content collection is non-empty
     */
    public boolean hasChildContent() {
        return !extensions.isEmpty() || !modifierExtensions.isEmpty() || !primitiveMetadata.isEmpty();
    }

    private static final class EmptyHolder {
        private static final ElementMetadata EMPTY = new ElementMetadata(null, List.of(), List.of(), Map.of());
    }
}