/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class QuantityTest {
    @Test
    void comparatorAndExactDecimalAreNotCollapsedToEquality() {
        Quantity measured = new Quantity(new BigDecimal("5.000"), QuantityComparator.LESS_THAN,
                "millimoles per litre", "http://unitsofmeasure.org", "mmol/L");
        Quantity exact = new Quantity(new BigDecimal("5.000"), null,
                "millimoles per litre", "http://unitsofmeasure.org", "mmol/L");

        assertEquals(QuantityComparator.LESS_THAN, measured.comparator());
        assertEquals(new BigDecimal("5.000"), measured.value());
        assertEquals(3, measured.value().scale());
        assertEquals("mmol/L", measured.code());
        assertNotEquals(measured, exact);
        Quantity comparatorOnly = new Quantity(null, QuantityComparator.LESS_THAN, "unit", null, null);
        assertFalse(comparatorOnly.hasNumericValue());
        assertThrows(IllegalArgumentException.class, () -> new Quantity(BigDecimal.ONE,
                null, "unit", null, "code"));
    }

    @Test
    void rangesAndRatiosPreserveBoundsAndReleaseSpecificDenominators() {
        SimpleQuantity low = new SimpleQuantity(new BigDecimal("2.00"), "mg", "urn:units", "mg");
        SimpleQuantity high = new SimpleQuantity(new BigDecimal("5.00"), "mg", "urn:units", "mg");
        Range range = new Range(low, high);
        Quantity numerator = new Quantity(new BigDecimal("4"), "mg", "urn:units", "mg");
        Quantity denominator = new Quantity(new BigDecimal("2"), "mL", "urn:units", "mL");
        Ratio ratio = new Ratio(numerator, new SimpleQuantity(denominator.value(), denominator.unit(),
                denominator.system(), denominator.code()));

        assertEquals(low, range.low());
        assertEquals(high, range.high());
        assertEquals(FhirRelease.R5, ratio.release());
        assertEquals(new BigDecimal("2"), ratio.denominator().value());
        assertEquals(new BigDecimal("2"), ratio.simpleDenominator().value());
        assertThrows(IllegalArgumentException.class, () -> new Range(high, low));
        assertThrows(IllegalArgumentException.class, () -> new Ratio(numerator, null, FhirRelease.R5));
        assertThrows(IllegalArgumentException.class, () -> new Ratio(numerator,
                new Quantity(BigDecimal.ONE, QuantityComparator.GREATER_THAN, "mL", "urn:units", "mL")));
        assertEquals(FhirRelease.R4, new Ratio(numerator,
                new Quantity(BigDecimal.ONE, QuantityComparator.GREATER_THAN, "mL", "urn:units", "mL"),
                FhirRelease.R4).release());
        ElementMetadata extensionMetadata = new ElementMetadata(null,
                List.of(new Extension("https://example.test/fhir/StructureDefinition/ratio-note",
                        new PrimitiveValue(PrimitiveType.STRING, "value omitted"))), List.of(), Map.of());
        assertEquals(FhirRelease.R5, new Ratio(null, null, FhirRelease.R5, extensionMetadata).release());
    }
}