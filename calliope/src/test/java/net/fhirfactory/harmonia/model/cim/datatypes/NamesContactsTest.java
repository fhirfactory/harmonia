/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DayOfWeek;
import java.util.List;
import org.junit.jupiter.api.Test;

class NamesContactsTest {
    @Test
    void namesAndAddressesRetainRepeatsAndOccurrenceOrder() {
        Period current = Period.of(new FhirDateTime("2022"), new FhirDateTime("2026-12-31"));
        HumanName formal = new HumanName(NameUse.OFFICIAL, null, "Nguyen",
                List.of("Mai", "Lan"), List.of("Dr"), List.of("PhD"), current);
        HumanName prior = new HumanName(NameUse.OLD, "Mai L. Nguyen", null,
                List.of(), List.of(), List.of(), null);
        Address address = new Address(AddressUse.WORK, AddressType.BOTH, null,
                List.of("Building 2", "12 Health Street"), "Melbourne", "Central", "VIC",
                "3000", "AU", current);
        Address postal = new Address(AddressUse.HOME, AddressType.POSTAL, null,
                List.of("PO Box 18"), "Melbourne", null, "VIC", "3001", "AU", current);
        List<Address> addresses = List.of(address, postal);

        assertEquals(List.of("Mai", "Lan"), formal.given());
        assertEquals(List.of("Dr"), formal.prefix());
        List<HumanName> names = List.of(formal, prior);
        assertEquals(NameUse.OFFICIAL, names.getFirst().use());
        assertEquals(NameUse.OLD, names.getLast().use());
        assertEquals(current, names.getFirst().period());
        assertEquals(List.of("Building 2", "12 Health Street"), address.line());
        assertEquals("3000", address.postalCode());
        assertEquals(current, address.period());
        assertEquals(List.of("Building 2", "PO Box 18"), addresses.stream().map(Address::line)
                .map(lines -> lines.getFirst()).toList());
        ExtendedContactDetail contactDetail = new ExtendedContactDetail(null, List.of(formal, prior), List.of(), address,
                new Reference("Organization/12", null, null, "directory owner"), current);
        assertEquals(List.of(formal, prior), contactDetail.name());
        assertEquals("Organization/12", contactDetail.organization().reference());
        assertThrows(UnsupportedOperationException.class, () -> address.line().add("Third"));
    }

    @Test
    void contactsAndAvailabilityRetainQualifiersPeriodsAndGroupedTimes() {
        Period active = Period.of(new FhirDateTime("2026-01-01"), new FhirDateTime("2026-12-31"));
        ContactPoint email = new ContactPoint(ContactPointSystem.EMAIL, "clinic@example.test",
                ContactPointUse.WORK, 1, active);
        ContactPoint phone = new ContactPoint(ContactPointSystem.PHONE, "+61-3-5550-1000",
                ContactPointUse.WORK, 2, active);
        Availability.AvailableTime tuesday = new Availability.AvailableTime(List.of(DayOfWeek.TUESDAY),
                false, new FhirTime("09:00:00"), new FhirTime("17:00:00"));
        Availability availability = new Availability(List.of(tuesday), List.of(
                new Availability.NotAvailableTime("Public holiday", active)));

        assertEquals(1, email.rank());
        assertEquals(active, phone.period());
        assertEquals(DayOfWeek.TUESDAY, availability.availableTime().getFirst().daysOfWeek().getFirst());
        assertEquals(List.of("tue"), availability.availableTime().getFirst().daysOfWeekCodes());
        assertEquals("09:00:00", availability.availableTime().getFirst().availableStartTime().value());
        assertEquals("Public holiday", availability.notAvailableTime().getFirst().description());
        assertThrows(IllegalArgumentException.class,
                () -> new ContactPoint(null, "person@example.test", ContactPointUse.HOME, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ContactPoint(ContactPointSystem.PHONE, "1", ContactPointUse.WORK, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Availability.AvailableTime(List.of(DayOfWeek.MONDAY), true,
                        new FhirTime("09:00:00"), null));
        assertEquals(List.of(DayOfWeek.MONDAY), new Availability.AvailableTime(
                List.of(DayOfWeek.MONDAY), false, null, null).daysOfWeek());
    }
}