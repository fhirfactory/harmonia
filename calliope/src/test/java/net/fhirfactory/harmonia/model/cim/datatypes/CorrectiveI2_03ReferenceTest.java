/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CorrectiveI2_03ReferenceTest {
    @Test
    void containedBackReferencesAndFragmentOnlyCanonicalsArePreserved() {
        Reference rootBackReference = assertDoesNotThrow(() -> new Reference("#", null, null, null));
        Reference contained = new Reference("#lab-result", null, null, null);
        Canonical canonical = assertDoesNotThrow(() -> new Canonical("#lab"));
        PrimitiveValue primitive = assertDoesNotThrow(
                () -> new PrimitiveValue(PrimitiveType.CANONICAL, "#lab"));

        assertEquals("#", rootBackReference.reference());
        assertTrue(rootBackReference.isContainedBackReference());
        assertEquals("#lab-result", contained.reference());
        assertEquals("lab-result", contained.containedId().orElseThrow());
        assertEquals("#lab", canonical.lexicalValue());
        assertTrue(canonical.isFragmentOnly());
        assertEquals("#lab", primitive.lexicalValue());
    }
}