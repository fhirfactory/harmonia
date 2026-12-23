/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/**
 * FHIR positiveInt value, represented by an integer strictly greater than zero.
 * @param value positive integer value
 */
public record PositiveInt(int value) implements DataValue {
    /** Rejects values outside the positiveInt domain.
     * @param value positive integer value
     * @throws IllegalArgumentException if {@code value} is less than one
     */
    public PositiveInt {
        if (value < 1) {
            throw new IllegalArgumentException("positiveInt must be greater than zero");
        }
    }
}