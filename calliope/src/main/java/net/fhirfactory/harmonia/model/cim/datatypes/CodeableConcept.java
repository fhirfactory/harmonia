/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/**
 * A concept represented by zero or more alternative terminology codings and optional human-readable text.
 * @param coding alternative codings for the concept
 * @param text text conveying the concept when available
 * @param metadata element identifiers and extensions; an absent value is normalized to empty metadata
 */
public record CodeableConcept(List<Coding> coding, String text, ElementMetadata metadata)
        implements DataValue {
    /** Normalizes metadata and rejects an empty concept without child content.
     * @param coding alternative codings for the concept
     * @param text text conveying the concept when available
     * @param metadata element identifiers and extensions
     * @throws NullPointerException if {@code coding} is {@code null} or contains a {@code null} coding
     * @throws IllegalArgumentException if no coding, text, or child metadata is present
     */
    public CodeableConcept {
        coding = Checks.list(coding, "coding");
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("text", text));
        if (coding.isEmpty() && text == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty CodeableConcept is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates a concept without explicit element metadata.
     * @param coding alternative codings for the concept
     * @param text text conveying the concept when available
     */
    public CodeableConcept(List<Coding> coding, String text) {
        this(coding, text, ElementMetadata.empty());
    }
}