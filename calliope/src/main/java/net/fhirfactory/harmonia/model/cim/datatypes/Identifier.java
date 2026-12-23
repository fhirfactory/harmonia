/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;

/**
 * Identifier assigned within an issuer's namespace; the lexical value remains separate and retains significant
 * formatting such as leading zeroes.
 * @param use intended status of the identifier
 * @param type coded nature of the identifier
 * @param system URI identifying the assigning namespace
 * @param value exact identifier value as assigned
 * @param period period during which the identifier is valid
 * @param assigner reference to the assigning entity
 * @param metadata element identifiers and extensions
 */
public record Identifier(IdentifierUse use, CodeableConcept type, String system, String value,
        Period period, Reference assigner, ElementMetadata metadata) implements DataValue {
    /** Validates the assigning-system URI, normalizes metadata, and rejects an empty identifier.
     * @param use intended status of the identifier
     * @param type coded nature of the identifier
     * @param system URI identifying the assigning namespace
     * @param value exact identifier value as assigned
     * @param period period during which the identifier is valid
     * @param assigner reference to the assigning entity
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if the system URI is invalid or all identifier content is absent
     */
    public Identifier {
        if (system != null) {
            URI.create(system);
        }
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("use", use), Checks.scalar("system", system),
                Checks.scalar("value", value));
        if (use == null && type == null && system == null && value == null && period == null
                && assigner == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Identifier is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates an identifier without explicit element metadata.
     * @param use intended status of the identifier
     * @param type coded nature of the identifier
     * @param system URI identifying the assigning namespace
     * @param value exact identifier value as assigned
     * @param period period during which the identifier is valid
     * @param assigner reference to the assigning entity
     */
    public Identifier(IdentifierUse use, CodeableConcept type, String system, String value,
            Period period, Reference assigner) {
        this(use, type, system, value, period, assigner, ElementMetadata.empty());
    }
}