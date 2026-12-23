/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MetadataTest {
    private static Extension sampleExtension() {
        return new Extension("https://example.test/fhir/StructureDefinition/source-note",
                new PrimitiveValue(PrimitiveType.STRING, "source supplied"));
    }

    @Test
    void extensionEnforcesValueOrNestedExtensions() {
        Extension simple = sampleExtension();
        Extension nested = new Extension("https://example.test/fhir/StructureDefinition/group",
                List.of(simple));

        assertEquals(List.of(simple), nested.extensions());
        assertThrows(IllegalArgumentException.class, () ->
                new Extension("https://example.test/fhir/StructureDefinition/empty", (DataValue) null));
        assertThrows(IllegalArgumentException.class, () ->
                new Extension("https://example.test/fhir/StructureDefinition/mixed", simple.value(), List.of(simple)));
    }

    @Test
    void primitiveAbsenceAndRepeatedPrimitiveMetadataRemainDistinct() {
        PrimitiveMetadata absentValue = new PrimitiveMetadata(null, List.of(sampleExtension()));
        PrimitiveValue missingBoolean = new PrimitiveValue(PrimitiveType.BOOLEAN, null, absentValue);
        assertTrue(missingBoolean.booleanValue().isEmpty());
        assertEquals("false", new PrimitiveValue(PrimitiveType.BOOLEAN, "false").lexicalValue());
        assertThrows(IllegalArgumentException.class,
                () -> new PrimitiveValue(PrimitiveType.BOOLEAN, null, new PrimitiveMetadata("id", List.of())));

        ElementMetadata arrayMetadata = new ElementMetadata(null, List.of(), List.of(),
                Map.of("given[1]", absentValue));
        HumanName partial = new HumanName(NameUse.USUAL, null, "Smith",
                java.util.Arrays.asList("Alex", null), List.of(), List.of(), null, arrayMetadata);
        assertEquals(2, partial.given().size());
        assertNull(partial.given().get(1));
        assertThrows(IllegalArgumentException.class, () -> new HumanName(NameUse.USUAL, null, "Smith",
                java.util.Arrays.asList("Alex", null), List.of(), List.of(), null));
    }
}