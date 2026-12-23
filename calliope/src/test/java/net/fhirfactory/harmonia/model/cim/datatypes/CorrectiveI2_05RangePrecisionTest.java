/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CorrectiveI2_05RangePrecisionTest {
    @Test
    void overlappingPrecisionBoundariesAndOpenOrEqualBoundsArePreserved() {
        Range overlap = assertDoesNotThrow(() -> new Range(quantity("1.04", "mg"), quantity("1.0", "mg")));
        assertEquals(2, overlap.low().value().scale());
        assertEquals(1, overlap.high().value().scale());

        assertDoesNotThrow(() -> new Range(quantity("2.0", "mg"), quantity("2.00", "mg")));
        assertDoesNotThrow(() -> new Range(quantity("1", "mg"), quantity("0", "mg")));
        assertDoesNotThrow(() -> new Range(quantity("2", "mg"), null));
        assertDoesNotThrow(() -> new Range(null, quantity("2", "mg")));
    }

    @Test
    void disjointPrecisionBoundariesAndClearReversalsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Range(quantity("1.04", "mg"), quantity("1.00", "mg")));
        assertThrows(IllegalArgumentException.class,
                () -> new Range(quantity("1.04", "mg"), quantity("0.99", "mg")));
        assertThrows(IllegalArgumentException.class,
                () -> new Range(quantity("10", "mg"), quantity("2", "mg")));
    }

    @Test
    void matchingUnitsStillRequireEqualUnitSystemAndCodeWithoutConversion() {
        SimpleQuantity low = quantity("9", "mg");
        assertThrows(IllegalArgumentException.class,
                () -> new Range(low, new SimpleQuantity(new BigDecimal("2"), "milligrams",
                        "http://unitsofmeasure.org", "mg")));
        assertThrows(IllegalArgumentException.class,
                () -> new Range(low, new SimpleQuantity(new BigDecimal("2"), "mg", "urn:other", "mg")));
        assertThrows(IllegalArgumentException.class,
                () -> new Range(low, quantity("2", "g")));
    }

    private static SimpleQuantity quantity(String value, String code) {
        return new SimpleQuantity(new BigDecimal(value), code, "http://unitsofmeasure.org", code);
    }
}