/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;

class ElementDigestEntryTest {
    @Test
    void validEntryIsImmutableAndRetainsItsFields() {
        Topic qualifier = topic("Qualifier", "Meaning", "release-1");
        Topic structure = topic("Structure", "ExampleDatatype", "release-2");
        ElementDigestEntry entry = new ElementDigestEntry(0, qualifier, structure, "exact value");

        assertEquals(0, entry.sequence());
        assertSame(qualifier, entry.qualifier());
        assertSame(structure, entry.structure());
        assertEquals("exact value", entry.value());
        assertTrue(Modifier.isFinal(ElementDigestEntry.class.getModifiers()));
        for (Field field : ElementDigestEntry.class.getDeclaredFields()) {
            assertTrue(Modifier.isPrivate(field.getModifiers()), field.getName());
            assertTrue(Modifier.isFinal(field.getModifiers()), field.getName());
        }
    }

    @Test
    void requiredTopicsAndPayloadRejectNullAndSequenceMustBeNonNegative() {
        Topic qualifier = topic("Qualifier", "Meaning", null);
        Topic structure = topic("Structure", "ExampleDatatype", null);

        assertThrows(NullPointerException.class,
                () -> new ElementDigestEntry(0, null, structure, "value"));
        assertThrows(NullPointerException.class,
                () -> new ElementDigestEntry(0, qualifier, null, "value"));
        assertThrows(NullPointerException.class,
                () -> new ElementDigestEntry(0, qualifier, structure, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ElementDigestEntry(-1, qualifier, structure, "value"));
        assertEquals(Integer.MAX_VALUE,
                new ElementDigestEntry(Integer.MAX_VALUE, qualifier, structure, "value").sequence());
    }

    @Test
    void payloadExceedingTopicFieldLimitIsPreservedWithoutDiagnosticDisclosure() {
        Topic qualifier = topic("Qualifier", "Meaning", null);
        Topic structure = topic("Structure", "JsonFixture", null);
        String payload = "😀".repeat(300);
        ElementDigestEntry entry = new ElementDigestEntry(3, qualifier, structure, payload);

        assertTrue(payload.codePointCount(0, payload.length()) > 256);
        assertEquals(payload, entry.value());
        assertFalse(entry.toString().contains(payload));
        assertTrue(entry.toString().contains("valueLength="));
    }

    @Test
    void topicVersionsArePreservedWhileEqualityUsesTopicPathSemantics() {
        Topic qualifierV1 = topic("Qualifier", "Meaning", "1");
        Topic qualifierV2 = topic("Qualifier", "Meaning", "2");
        Topic structureV1 = topic("Structure", "ExampleDatatype", "1");
        Topic structureV2 = topic("Structure", "ExampleDatatype", "2");
        ElementDigestEntry first = new ElementDigestEntry(8, qualifierV1, structureV1, "5.00");
        ElementDigestEntry versionOnlyChange = new ElementDigestEntry(8, qualifierV2, structureV2, "5.00");

        assertEquals("Qualifier:1=Meaning", first.qualifier().getCanonicalNameWithVersion());
        assertEquals("Structure:1=ExampleDatatype", first.structure().getCanonicalNameWithVersion());
        assertEquals(first, versionOnlyChange);
        assertEquals(first.hashCode(), versionOnlyChange.hashCode());
        assertNotEquals(first.qualifier().getCanonicalNameWithVersion(),
                versionOnlyChange.qualifier().getCanonicalNameWithVersion());
        assertNotEquals(first, new ElementDigestEntry(8, qualifierV1, structureV1, "5.0"));
    }

    private static Topic topic(String qualifier, String value, String version) {
        return Topic.builder().addEntry(qualifier, value, version).build();
    }
}