/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/**
 * FHIR unsignedInt value, represented by a non-negative Java integer.
 * @param value non-negative integer value
 */
public record UnsignedInt(int value) implements DataValue {
    /** Rejects values outside the unsigned integer domain supported by this representation.
     * @param value non-negative integer value
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public UnsignedInt {
        if (value < 0) {
            throw new IllegalArgumentException("unsignedInt must not be negative");
        }
    }
}