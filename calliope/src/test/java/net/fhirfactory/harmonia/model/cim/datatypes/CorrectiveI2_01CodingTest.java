/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.List;
import org.junit.jupiter.api.Test;

class CorrectiveI2_01CodingTest {
    @Test
    void partialCodingsAndRepeatedOccurrencesRemainRepresentable() {
        Coding partial = assertDoesNotThrow(() -> new Coding("urn:example:system", "v1", null, null));
        Coding warningOnly = new Coding(null, null, null, "display without code");
        Coding extensionOnly = new Coding(null, null, null, null, null,
                new ElementMetadata(null, List.of(), List.of(),
                        java.util.Map.of("code", new PrimitiveMetadata(null, List.of(
                                new Extension("https://example.test/extension/code-reason",
                                        new PrimitiveValue(PrimitiveType.STRING, "withheld")))))));

        CodeableConcept repeated = new CodeableConcept(List.of(partial, partial), null);

        assertEquals("urn:example:system", partial.system());
        assertEquals("display without code", warningOnly.display());
        assertEquals(null, extensionOnly.code());
        assertEquals(2, repeated.coding().size());
        assertThrows(IllegalArgumentException.class,
                () -> new Coding(null, null, null, null));
    }
}