/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;
import java.net.URI;

/**
 * FHIR quantitative value with optional comparator and coded unit; decimal scale and comparator are retained.
 * @param value exact decimal quantity
 * @param comparator relation between the value and the represented quantity
 * @param unit human-readable unit
 * @param system URI identifying the unit code system
 * @param code coded unit within {@code system}
 * @param metadata element identifiers and extensions
 * @param release FHIR release controlling release-specific comparator availability
 */
public record Quantity(BigDecimal value, QuantityComparator comparator, String unit,
        String system, String code, ElementMetadata metadata, FhirRelease release) implements DataValue {
    /** Normalizes metadata and release, then validates unit and comparator constraints.
     * @param value exact decimal quantity
     * @param comparator relation between the value and the represented quantity
     * @param unit human-readable unit
     * @param system URI identifying the unit code system
     * @param code coded unit within {@code system}
     * @param metadata element identifiers and extensions
     * @param release FHIR release controlling release-specific comparator availability
     * @throws IllegalArgumentException if unit coding is incomplete, comparator is unsupported for the release, or
     *         the quantity has no content
     */
    public Quantity {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        release = release == null ? FhirRelease.R5 : release;
        if (system != null) {
            URI.create(system);
        }
        if (code != null) {
            new PrimitiveValue(PrimitiveType.CODE, code);
        }
        if (Checks.exists(code, "code", metadata) && !Checks.exists(system, "system", metadata)) {
            throw new IllegalArgumentException("Quantity unit code requires a system (qty-3)");
        }
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("value", value),
                Checks.scalar("comparator", comparator), Checks.scalar("unit", unit),
                Checks.scalar("system", system), Checks.scalar("code", code));
        if (comparator != null && !comparator.isDefinedIn(release)) {
            throw new IllegalArgumentException("Quantity comparator " + comparator.code()
                    + " is not defined in FHIR " + release.version());
        }
        if (value == null && comparator == null && unit == null && system == null && code == null
                && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Quantity is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates a quantity with R5 semantics and no element metadata.
     * @param value exact decimal quantity
     * @param comparator relation between the value and the represented quantity
     * @param unit human-readable unit
     * @param system URI identifying the unit code system
     * @param code coded unit within {@code system}
     */
    public Quantity(BigDecimal value, QuantityComparator comparator, String unit, String system, String code) {
        this(value, comparator, unit, system, code, ElementMetadata.empty(), FhirRelease.R5);
    }

    /** Creates an exact quantity without a comparator, using R5 semantics and no element metadata.
     * @param value exact decimal quantity
     * @param unit human-readable unit
     * @param system URI identifying the unit code system
     * @param code coded unit within {@code system}
     */
    public Quantity(BigDecimal value, String unit, String system, String code) {
        this(value, null, unit, system, code);
    }

    /** Indicates whether a numeric value is present, independently of unit metadata.
     * @return {@code true} when {@code value} is present
     */
    public boolean hasNumericValue() {
        return value != null;
    }
}