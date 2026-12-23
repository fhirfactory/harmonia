/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class CorrectiveI2_07PositiveIntLexicalTest {
    @Test
    void integerRetainsValidSignedLexicalRepresentations() {
        for (String value : List.of("+1", "-1", "0", "+2147483647", "-2147483648")) {
            PrimitiveValue integer = new PrimitiveValue(PrimitiveType.INTEGER, value);
            assertEquals(value, integer.lexicalValue());
        }
    }

    @Test
    void positiveIntAcceptsOnlyPublishedPositiveLexicalFormsWithinRange() {
        for (String value : List.of("1", "2147483647")) {
            assertEquals(value, new PrimitiveValue(PrimitiveType.POSITIVE_INT, value).lexicalValue());
        }
        for (String value : List.of("+1", "0", "01", "-1", "2147483648", " 1")) {
            assertThrows(IllegalArgumentException.class,
                    () -> new PrimitiveValue(PrimitiveType.POSITIVE_INT, value), value);
        }
    }

    @Test
    void absentPositiveIntRequiresExtensionAndRemainsDistinctFromExplicitValue() {
        PrimitiveMetadata metadata = new PrimitiveMetadata(null, List.of(new Extension(
                "https://example.test/extension/positive-int-reason",
                new PrimitiveValue(PrimitiveType.STRING, "not supplied"))));
        PrimitiveValue absent = new PrimitiveValue(PrimitiveType.POSITIVE_INT, null, metadata);
        PrimitiveValue explicit = new PrimitiveValue(PrimitiveType.POSITIVE_INT, "1");

        assertNull(absent.lexicalValue());
        assertEquals("1", explicit.lexicalValue());
    }
}