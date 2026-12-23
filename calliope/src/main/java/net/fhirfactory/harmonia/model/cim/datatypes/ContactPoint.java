/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/**
 * A communication channel and its use, priority, and period of applicability.
 * @param system kind of channel, required when a value is present
 * @param value address or identifier used to reach the contact
 * @param use purpose for which the contact channel is used
 * @param rank relative preference, as a positive integer
 * @param period period during which the contact channel is valid
 * @param metadata element identifiers and extensions
 */
public record ContactPoint(ContactPointSystem system, String value, ContactPointUse use,
        Integer rank, Period period, ElementMetadata metadata) implements DataValue {
    /** Enforces channel, rank, and FHIR element-content constraints.
     * @param system kind of channel, required when a value is present
     * @param value address or identifier used to reach the contact
     * @param use purpose for which the contact channel is used
     * @param rank relative preference, as a positive integer
     * @param period period during which the contact channel is valid
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if a value has no system, rank is less than one, or the element is empty
     */
    public ContactPoint {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("system", system), Checks.scalar("value", value),
                Checks.scalar("use", use), Checks.scalar("rank", rank));
        if (Checks.exists(value, "value", metadata) && !Checks.exists(system, "system", metadata)) {
            throw new IllegalArgumentException("ContactPoint system is required when value is present (cpt-2)");
        }
        if (rank != null && rank < 1) {
            throw new IllegalArgumentException("ContactPoint rank must be a positiveInt");
        }
        if (system == null && value == null && use == null && rank == null && period == null
                && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty ContactPoint is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates a contact point without explicit element metadata.
     * @param system kind of channel, required when a value is present
     * @param value address or identifier used to reach the contact
     * @param use purpose for which the contact channel is used
     * @param rank relative preference, as a positive integer
     * @param period period during which the contact channel is valid
     */
    public ContactPoint(ContactPointSystem system, String value, ContactPointUse use,
            Integer rank, Period period) {
        this(system, value, use, rank, period, ElementMetadata.empty());
    }
}