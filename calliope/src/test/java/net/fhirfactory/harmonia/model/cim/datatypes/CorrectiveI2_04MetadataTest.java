/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CorrectiveI2_04MetadataTest {
    private static Extension extension(String label) {
        return new Extension("https://example.test/extension/" + label.replace("[", "-").replace("]", ""),
                new PrimitiveValue(PrimitiveType.STRING, label));
    }

    private static ElementMetadata metadata(String key) {
        return new ElementMetadata(null, List.of(), List.of(),
                Map.of(key, new PrimitiveMetadata(null, List.of(extension(key)))));
    }

    @Test
    void elementExistenceIncludesPrimitiveExtensionsAndRejectsOrphanKeys() {
        Reference reference = new Reference(null, null, null, null, metadata("display"));
        ContactPoint contact = new ContactPoint(null, "123", null, null, null, metadata("system"));
        Quantity quantity = new Quantity(null, null, null, null, "unit-code", metadata("system"), FhirRelease.R5);

        assertEquals(1, reference.metadata().primitiveMetadata().size());
        assertEquals("123", contact.value());
        assertEquals("unit-code", quantity.code());
        assertThrows(IllegalArgumentException.class, () -> new HumanName(NameUse.USUAL, null, "Smith",
                List.of(), List.of(), List.of(), null, metadata("orphan")));
        assertThrows(IllegalArgumentException.class, () -> new HumanName(NameUse.USUAL, null, "Smith",
                List.of("Alex"), List.of(), List.of(), null, metadata("given[1]")));
        assertThrows(IllegalArgumentException.class, () -> new HumanName(NameUse.USUAL, null, "Smith",
                List.of(), List.of(), List.of(), null, metadata("family[0]")));
    }

    @Test
    void primitiveMetadataPreservesExtensionOnlyValuesAndValidatesOccurrenceAlignment() {
        Quantity extensionOnlyValue = new Quantity(null, QuantityComparator.LESS_THAN,
                null, null, null, metadata("value"), FhirRelease.R5);
        Availability.AvailableTime days = new Availability.AvailableTime(
                Arrays.asList(DayOfWeek.MONDAY, null), false, null, null, metadata("daysOfWeek[1]"));
        Extension identified = new Extension("extension-id", "https://example.test/extension/id",
                new Canonical("#lab"));
        Extension availabilityChoice = new Extension("https://example.test/extension/availability",
                new Availability(List.of(new Availability.AvailableTime(
                        List.of(DayOfWeek.MONDAY), true, null, null)), List.of()));
        ExtendedContactDetail contactDetail = new ExtendedContactDetail(null,
                List.of(new HumanName(NameUse.USUAL, "Alex Example", null, List.of(), List.of(), List.of(), null)),
                List.of(), null, null, null);
        Extension contactDetailChoice = new Extension("https://example.test/extension/contact-detail", contactDetail);
        ElementMetadata repeatedExtensions = new ElementMetadata("source-id",
                List.of(extension("repeat"), extension("repeat")), List.of(), Map.of());
        Reference repeated = new Reference("Patient/1", null, null, null, repeatedExtensions);

        assertEquals(QuantityComparator.LESS_THAN, extensionOnlyValue.comparator());
        assertEquals(Arrays.asList("mon", null), days.daysOfWeekCodes());
        assertEquals("extension-id", identified.id());
        assertEquals("#lab", ((Canonical) identified.value()).lexicalValue());
        assertEquals(Availability.class, availabilityChoice.value().getClass());
        assertEquals(ExtendedContactDetail.class, contactDetailChoice.value().getClass());
        assertEquals(List.of(extension("repeat"), extension("repeat")), repeated.metadata().extensions());
        assertTrue(Arrays.stream(DataValue.class.getPermittedSubclasses())
                .anyMatch(type -> type == Availability.class));
        assertTrue(Arrays.stream(DataValue.class.getPermittedSubclasses())
                .anyMatch(type -> type == ExtendedContactDetail.class));
    }

    @Test
    void comparatorExclusionAndPrimitivePresenceRulesIncludeMetadata() {
        assertThrows(IllegalArgumentException.class,
                () -> new SimpleQuantity(BigDecimal.ONE, "mg", "urn:units", "mg", metadata("comparator")));
        assertThrows(IllegalArgumentException.class, () -> new Quantity(null, null, null, null, null,
                metadata("code"), FhirRelease.R5));
        assertThrows(IllegalArgumentException.class,
                () -> new ContactPoint(null, null, null, null, null, metadata("value")));
        assertThrows(IllegalArgumentException.class, () -> new Reference(null, null, null, null,
                new ElementMetadata(null, List.of(), List.of(extension("modifier-only")), Map.of())));
        Quantity denominator = new Quantity(BigDecimal.ONE, null, "mg", "urn:units", "mg",
                metadata("comparator"), FhirRelease.R5);
        Quantity numerator = new Quantity(BigDecimal.ONE, "ratio", "urn:units", "ratio");

        assertThrows(IllegalArgumentException.class, () -> new Ratio(numerator, denominator));
        assertThrows(IllegalArgumentException.class, () -> new Availability.AvailableTime(List.of(), true,
                null, new FhirTime("09:00:00"), metadata("availableStartTime")));
    }
}