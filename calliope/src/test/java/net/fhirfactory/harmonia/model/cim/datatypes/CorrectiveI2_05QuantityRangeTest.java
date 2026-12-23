/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CorrectiveI2_05QuantityRangeTest {
    @Test
    void comparatorMayBePresentWithoutNumericValue() {
        assertDoesNotThrow(() -> new Quantity(null, QuantityComparator.LESS_THAN, "mg", "urn:units", "mg"));
        assertDoesNotThrow(() -> new Quantity(BigDecimal.ONE, QuantityComparator.AD, "mg", "urn:units", "mg",
                ElementMetadata.empty(), FhirRelease.R5));
        assertThrows(IllegalArgumentException.class, () -> new Quantity(BigDecimal.ONE,
                QuantityComparator.AD, "mg", "urn:units", "mg", ElementMetadata.empty(), FhirRelease.R4));
    }

    @Test
    void rangeBoundsMustHaveMatchingUnitFieldsBeforeOrdering() {
        SimpleQuantity low = new SimpleQuantity(new BigDecimal("9"), "mg", "urn:units", "mg");
        SimpleQuantity differentUnit = new SimpleQuantity(new BigDecimal("2"), "milligrams", "urn:units", "mg");
        assertThrows(IllegalArgumentException.class, () -> new Range(low, differentUnit));
    }
}