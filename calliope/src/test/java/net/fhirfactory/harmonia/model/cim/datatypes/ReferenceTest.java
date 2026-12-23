/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ReferenceTest {
    @Test
    void domainReferencesRetainLiteralContainedHistoryAndUnresolvedDesignations() {
        Reference literal = new Reference("Observation/7/_history/2", "http://hl7.org/fhir/StructureDefinition/Observation",
                null, "historic result");
        Reference contained = new Reference("#lab-result", null, null, null);
        Reference backReference = new Reference("#", null, null, null);
        Reference external = new Reference("https://directory.example/Practitioner/unresolved", null, null, null);
        Reference extensionOnly = new Reference(null, null, null, null,
                new ElementMetadata(null, List.of(new Extension(
                        "https://example.test/fhir/StructureDefinition/reference-note",
                        new PrimitiveValue(PrimitiveType.STRING, "unresolved by design"))), List.of(), java.util.Map.of()));

        assertEquals("Observation/7/_history/2", literal.reference());
        assertEquals("#lab-result", contained.reference());
        assertEquals("lab-result", contained.containedId().orElseThrow());
        assertTrue(backReference.isContainedBackReference());
        assertEquals("https://directory.example/Practitioner/unresolved", external.reference());
        assertEquals(1, extensionOnly.metadata().extensions().size());
        assertThrows(IllegalArgumentException.class, () -> new Reference(null, null, null, null));
    }

    @Test
    void logicalIdentifierAndLiteralDesignationCanCoexistWithoutResolution() {
        Identifier identifier = new Identifier(IdentifierUse.OFFICIAL, null,
                "urn:system:patient", "0007", null, null);
        Reference disputed = new Reference("Patient/7", null, identifier, "subject");

        assertEquals("Patient/7", disputed.reference());
        assertEquals(identifier, disputed.identifier());
        assertEquals("0007", disputed.identifier().value());
    }
}