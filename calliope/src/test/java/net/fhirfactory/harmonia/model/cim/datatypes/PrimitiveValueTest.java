/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PrimitiveValueTest {
    @Test
    void primitivesRetainExactDecimalAndTemporalLexicalForms() {
        PrimitiveValue decimal = new PrimitiveValue(PrimitiveType.DECIMAL, "-0.00700");
        PrimitiveValue partialDate = new PrimitiveValue(PrimitiveType.DATE, "2026-03");
        PrimitiveValue integer = new PrimitiveValue(PrimitiveType.INTEGER, "2147483647");

        assertEquals("-0.00700", decimal.lexicalValue());
        assertEquals(new BigDecimal("-0.00700"), decimal.decimalValue().orElseThrow());
        assertEquals(5, decimal.decimalValue().orElseThrow().scale());
        assertTrue(partialDate.dateValue().isEmpty());
        assertEquals("2026-03", partialDate.lexicalValue());
        assertEquals(2147483647, integer.integerValue().orElseThrow());
        assertEquals("+1", new PrimitiveValue(PrimitiveType.INTEGER, "+1").lexicalValue());
        assertThrows(IllegalArgumentException.class, () -> new PrimitiveValue(PrimitiveType.DECIMAL, "1e3"));
        assertThrows(IllegalArgumentException.class, () -> new PrimitiveValue(PrimitiveType.INTEGER, "-0"));
        assertThrows(IllegalArgumentException.class, () -> new PrimitiveValue(PrimitiveType.CODE, "not  a code"));
    }

    @Test
    void constrainedNumbersAndUriFlavoursRejectInvalidLexicalValues() {
        assertEquals(1, new PositiveInt(1).value());
        assertEquals(0, new UnsignedInt(0).value());
        assertThrows(IllegalArgumentException.class, () -> new PositiveInt(0));
        assertThrows(IllegalArgumentException.class, () -> new UnsignedInt(-1));
        assertThrows(IllegalArgumentException.class,
                () -> new PrimitiveValue(PrimitiveType.POSITIVE_INT, "0"));
        assertThrows(IllegalArgumentException.class,
                () -> new PrimitiveValue(PrimitiveType.UNSIGNED_INT, "-1"));
        assertThrows(IllegalArgumentException.class,
                () -> new PrimitiveValue(PrimitiveType.URL, "relative/path"));
        assertThrows(IllegalArgumentException.class,
                () -> new PrimitiveValue(PrimitiveType.ID, "invalid id"));
        assertEquals("urn:uuid:00000000-0000-0000-0000-000000000001",
                new PrimitiveValue(PrimitiveType.UUID, "urn:uuid:00000000-0000-0000-0000-000000000001")
                        .lexicalValue());
    }

    @Test
    void canonicalAndPrimitiveReleaseValuesStayExplicit() {
        Canonical canonical = new Canonical("https://example.test/StructureDefinition/lab|2.1#value");
        assertEquals("https://example.test/StructureDefinition/lab", canonical.url());
        assertEquals("2.1", canonical.version());
        assertEquals("value", canonical.fragment());
        assertEquals("https://example.test/StructureDefinition/lab|2.1#value", canonical.lexicalValue());
        assertEquals("4.0.1", FhirRelease.R4.version());
        assertEquals("5.0.0", FhirRelease.R5.version());
    }
}