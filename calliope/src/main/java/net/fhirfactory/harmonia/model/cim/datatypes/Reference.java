/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;
import java.util.Optional;

/**
 * FHIR domain reference carrying a literal reference, target type, identifier, or display designation; it neither
 * resolves the target nor replaces an HCIM {@link net.fhirfactory.harmonia.model.cim.InternalReference}.
 * @param reference literal resource reference or contained-resource fragment
 * @param type URI identifying the target resource type
 * @param identifier logical identifier for the target
 * @param display human-readable target designation
 * @param metadata element identifiers and extensions
 */
public record Reference(String reference, String type, Identifier identifier, String display,
        ElementMetadata metadata) implements DataValue {
    /** Validates reference syntax and requires a designation or extension content.
     * @param reference literal resource reference or contained-resource fragment
     * @param type URI identifying the target resource type
     * @param identifier logical identifier for the target
     * @param display human-readable target designation
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if a URI is invalid or no reference designation/metadata is present
     */
    public Reference {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("reference", reference),
                Checks.scalar("type", type), Checks.scalar("display", display));
        if (reference != null) {
            Checks.nonBlank(reference, "reference");
            if (!reference.startsWith("#")) {
                URI.create(reference);
            }
        }
        if (type != null) {
            URI.create(type);
        }
        if (!Checks.exists(reference, "reference", metadata) && identifier == null
                && !Checks.exists(display, "display", metadata) && metadata.extensions().isEmpty()) {
            throw new IllegalArgumentException("Reference must contain a designation or metadata");
        }
    }

    /** Creates a reference without explicit element metadata.
     * @param reference literal resource reference or contained-resource fragment
     * @param type URI identifying the target resource type
     * @param identifier logical identifier for the target
     * @param display human-readable target designation
     */
    public Reference(String reference, String type, Identifier identifier, String display) {
        this(reference, type, identifier, display, ElementMetadata.empty());
    }

    /** Indicates whether the reference is the exact {@code #} contained-resource back-reference marker.
     * @return {@code true} when {@code reference} equals {@code #}
     */
    public boolean isContainedBackReference() {
        return "#".equals(reference);
    }

    /** Extracts a contained-resource identifier from a {@code #id} reference.
     * @return identifier after {@code #}, or empty when no non-empty contained id is present
     */
    public Optional<String> containedId() {
        return reference != null && reference.startsWith("#") && reference.length() > 1
                ? Optional.of(reference.substring(1)) : Optional.empty();
    }
}