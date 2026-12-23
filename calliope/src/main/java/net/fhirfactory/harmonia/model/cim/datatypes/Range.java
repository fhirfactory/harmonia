/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;

/**
 * Inclusive lower and upper quantitative bounds expressed in compatible units.
 * @param low lower bound, when present
 * @param high upper bound, when present
 * @param metadata element identifiers and extensions
 */
public record Range(SimpleQuantity low, SimpleQuantity high, ElementMetadata metadata) implements DataValue {
    /** Validates bound units, ordering, and FHIR element-content constraints.
     * @param low lower bound, when present
     * @param high upper bound, when present
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if both bounds are absent, units differ, or the lower bound exceeds the upper
     */
    public Range {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata);
        if (low == null && high == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Range is not a valid FHIR element (ele-1)");
        }
        if (low != null && high != null) {
            if (!sameUnits(low, high)) {
                throw new IllegalArgumentException("Range bounds must use matching units");
            }
            if (low.value() != null && high.value() != null
                    && lowBoundary(low.value()).compareTo(highBoundary(high.value())) > 0) {
                throw new IllegalArgumentException("Range low must not exceed high (rng-2)");
            }
        }
    }

    /** Creates a range without explicit element metadata.
     * @param low lower bound, when present
     * @param high upper bound, when present
     * @throws IllegalArgumentException if both bounds are absent, units differ, or the lower bound exceeds the upper
     */
    public Range(SimpleQuantity low, SimpleQuantity high) {
        this(low, high, ElementMetadata.empty());
    }

    /** Checks whether both bounds use the same unit designation.
     * @param left first bound
     * @param right second bound
     * @return {@code true} when system, code, and display unit agree
     */
    private static boolean sameUnits(SimpleQuantity left, SimpleQuantity right) {
        return java.util.Objects.equals(left.system(), right.system())
                && java.util.Objects.equals(left.code(), right.code())
                && java.util.Objects.equals(left.unit(), right.unit());
    }

    /** Computes the lower edge represented by a decimal's retained precision.
     * @param value decimal bound
     * @return value minus half of its last-place unit
     */
    private static BigDecimal lowBoundary(BigDecimal value) {
        return value.subtract(value.ulp().divide(BigDecimal.valueOf(2)));
    }

    /** Computes the upper edge represented by a decimal's retained precision.
     * @param value decimal bound
     * @return value plus half of its last-place unit
     */
    private static BigDecimal highBoundary(BigDecimal value) {
        return value.add(value.ulp().divide(BigDecimal.valueOf(2)));
    }
}