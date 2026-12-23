/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;
import java.net.URI;

/**
 * Quantity profile with value and unit but without comparator semantics.
 * @param value exact decimal quantity
 * @param unit human-readable unit
 * @param system URI identifying the unit code system
 * @param code coded unit within {@code system}
 * @param metadata element identifiers and extensions
 */
public record SimpleQuantity(BigDecimal value, String unit, String system, String code,
        ElementMetadata metadata) implements DataValue {
    /** Validates unit coding and rejects an empty quantity.
     * @param value exact decimal quantity
     * @param unit human-readable unit
     * @param system URI identifying the unit code system
     * @param code coded unit within {@code system}
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if unit coding is incomplete or all quantity content is absent
     */
    public SimpleQuantity {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        if (system != null) {
            URI.create(system);
        }
        if (code != null) {
            new PrimitiveValue(PrimitiveType.CODE, code);
        }
        if (Checks.exists(code, "code", metadata) && !Checks.exists(system, "system", metadata)) {
            throw new IllegalArgumentException("Quantity unit code requires a system (qty-3)");
        }
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("value", value), Checks.scalar("unit", unit),
                Checks.scalar("system", system), Checks.scalar("code", code));
        if (value == null && unit == null && system == null && code == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty SimpleQuantity is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates a simple quantity without explicit element metadata.
     * @param value exact decimal quantity
     * @param unit human-readable unit
     * @param system URI identifying the unit code system
     * @param code coded unit within {@code system}
     */
    public SimpleQuantity(BigDecimal value, String unit, String system, String code) {
        this(value, unit, system, code, ElementMetadata.empty());
    }

    /** Views this quantity as an R5 Quantity with no comparator.
     * @return quantity carrying the same value, unit, and metadata
     */
    public Quantity asQuantity() {
        return new Quantity(value, null, unit, system, code, metadata, FhirRelease.R5);
    }
}