/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CorrectiveI2_07PrimitiveFidelityTest {
    @Test
    void integerLexicalFormAndBooleanAbsenceRemainDistinct() {
        PrimitiveValue signedInteger = new PrimitiveValue(PrimitiveType.INTEGER, "+1");
        PrimitiveValue absentBoolean = new PrimitiveValue(PrimitiveType.BOOLEAN, null,
                new PrimitiveMetadata(null, java.util.List.of(new Extension(
                        "https://example.test/extension/boolean-reason",
                        new PrimitiveValue(PrimitiveType.STRING, "not supplied")))));

        assertEquals("+1", signedInteger.lexicalValue());
        assertEquals(1, signedInteger.integerValue().orElseThrow());
        assertThrows(IllegalArgumentException.class,
                () -> new PrimitiveValue(PrimitiveType.POSITIVE_INT, "+1"));
        assertTrue(absentBoolean.booleanValue().isEmpty());
        assertEquals(Boolean.FALSE, new PrimitiveValue(PrimitiveType.BOOLEAN, "false").booleanValue().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> new PrimitiveValue(PrimitiveType.INTEGER, "-0"));
    }

    @Test
    void typedAccessorsRejectOtherPrimitiveChoices() {
        PrimitiveValue code = new PrimitiveValue(PrimitiveType.CODE, "unknown");
        assertThrows(IllegalStateException.class, code::booleanValue);
        assertThrows(IllegalStateException.class, code::integerValue);
        assertThrows(IllegalStateException.class, code::decimalValue);
        assertThrows(IllegalStateException.class, code::dateValue);
        assertThrows(IllegalStateException.class, code::dateTimeValue);
        assertThrows(IllegalStateException.class, code::timeValue);
    }
}