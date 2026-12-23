/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class TerminologyTest {
    @Test
    void codingAndConceptPreserveAlternativesVersionAndTextInOrder() {
        Coding loinc = new Coding("http://loinc.org", "2.77", "2345-7", "Glucose", true,
                ElementMetadata.empty());
        Coding local = new Coding("urn:lab:local", "unreleased", "GLU", "Local glucose", false,
                ElementMetadata.empty());
        CodeableConcept concept = new CodeableConcept(List.of(loinc, local), "Glucose in serum");

        assertEquals(List.of(loinc, local), concept.coding());
        assertEquals("http://loinc.org", concept.coding().getFirst().system());
        assertEquals("2.77", concept.coding().getFirst().version());
        assertEquals(Boolean.FALSE, concept.coding().get(1).userSelected());
        assertEquals("Glucose in serum", concept.text());
        assertThrows(UnsupportedOperationException.class, () -> concept.coding().clear());
        assertThrows(IllegalArgumentException.class, () -> new CodeableConcept(List.of(), null));
    }

    @Test
    void identifierKeepsSystemAndLexicalValueDistinct() {
        Identifier identifier = new Identifier(IdentifierUse.OFFICIAL, null,
                "https://directory.example/identifier/practitioner", "000731", null, null);

        assertEquals(IdentifierUse.OFFICIAL, identifier.use());
        assertEquals("https://directory.example/identifier/practitioner", identifier.system());
        assertEquals("000731", identifier.value());
        assertThrows(IllegalArgumentException.class, () -> new Coding(null, null, " ", null));
        assertThrows(IllegalArgumentException.class, () -> new Coding("invalid uri with spaces", null, "x", null));
    }
}