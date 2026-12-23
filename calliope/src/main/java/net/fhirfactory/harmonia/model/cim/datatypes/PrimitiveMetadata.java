/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/**
 * Metadata attached to a FHIR primitive occurrence, including an extension-only occurrence with no primitive value.
 * @param id primitive element identifier, when present
 * @param extensions extensions attached to this primitive occurrence
 */
public record PrimitiveMetadata(String id, List<Extension> extensions) {
    /** Normalizes extensions and requires metadata content for a value-less primitive.
     * @param id primitive element identifier, when present
     * @param extensions extensions attached to this primitive occurrence
     * @throws IllegalArgumentException if both the identifier and extensions are absent
     */
    public PrimitiveMetadata {
        extensions = Checks.list(extensions, "extensions");
        if (id == null && extensions.isEmpty()) {
            throw new IllegalArgumentException("Primitive metadata must contain an id or extension");
        }
    }
}