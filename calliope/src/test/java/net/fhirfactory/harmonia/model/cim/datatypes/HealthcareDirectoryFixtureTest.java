/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import net.fhirfactory.harmonia.model.cim.CompositeBusinessElement;
import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.Local;
import net.fhirfactory.harmonia.model.cim.LocalIdentifier;
import org.junit.jupiter.api.Test;

class HealthcareDirectoryFixtureTest {
    @Test
    void directoryDatatypeFixtureKeepsIdentificationContactAndAvailabilityGroups() {
        Identifier practitionerIdentifier = new Identifier(IdentifierUse.OFFICIAL, null,
                "https://directory.example/identifier/practitioner", "000731", null, null);
        Identifier organizationIdentifier = new Identifier(IdentifierUse.OFFICIAL, null,
                "https://directory.example/identifier/organization", "001204", null, null);
        Period current = Period.of(new FhirDateTime("2024"), new FhirDateTime("2028-12-31"));
        List<HumanName> names = List.of(
                new HumanName(NameUse.OFFICIAL, null, "Nguyen", List.of("Mai", "Lan"),
                        List.of("Dr"), List.of(), current),
                new HumanName(NameUse.USUAL, "Mai L. Nguyen", null, List.of(), List.of(), List.of(), current));
        Address address = new Address(AddressUse.WORK, AddressType.BOTH, null,
                List.of("Building 2", "12 Health Street"), "Melbourne", "Central", "VIC", "3000", "AU", current);
        List<ContactPoint> contacts = List.of(
                new ContactPoint(ContactPointSystem.EMAIL, "mai.nguyen@example.test", ContactPointUse.WORK, 1, current),
                new ContactPoint(ContactPointSystem.PHONE, "+61-3-5550-1000", ContactPointUse.WORK, 2, current));
        Availability availability = new Availability(List.of(new Availability.AvailableTime(
                List.of(DayOfWeek.TUESDAY), false, new FhirTime("09:00:00"), new FhirTime("17:00:00"))),
                List.of(new Availability.NotAvailableTime("Annual closure",
                        Period.of(new FhirDateTime("2026-12-24"), new FhirDateTime("2026-12-26")))));
        ExtendedContactDetail contactDetail = new ExtendedContactDetail(null, names, contacts,
                address, new Reference("Organization/001204", null, organizationIdentifier, null), current);
        DirectoryValues fixture = new DirectoryValues(practitionerIdentifier, names,
                organizationIdentifier, address, contacts, availability);

        assertEquals("000731", fixture.practitionerIdentifier().value());
        assertEquals("001204", fixture.organizationIdentifier().value());
        assertEquals(2, fixture.names().size());
        assertEquals(2, contactDetail.name().size());
        assertEquals(fixture.names(), contactDetail.name());
        assertEquals(List.of("Mai", "Lan"), fixture.names().getFirst().given());
        assertEquals(List.of("Building 2", "12 Health Street"), fixture.address().line());
        assertEquals(List.of(1, 2), fixture.contacts().stream().map(ContactPoint::rank).toList());
        assertEquals(DayOfWeek.TUESDAY, fixture.availability().availableTime().getFirst()
                .daysOfWeek().getFirst());
        assertEquals(List.of("tue"), fixture.availability().availableTime().getFirst().daysOfWeekCodes());
        assertEquals("Annual closure", fixture.availability().notAvailableTime().getFirst().description());
        assertEquals(Period.of(new FhirDateTime("2026-12-24"), new FhirDateTime("2026-12-26")),
                fixture.availability().notAvailableTime().getFirst().during());
        assertEquals(current, contactDetail.period());
        assertEquals(Period.of(new FhirDateTime("2024"), new FhirDateTime("2028-12-31")),
                contactDetail.period());
    }

    @Test
    void distinctDirectoryParticipantsResolveToTheirOwnLocalElements() {
        DirectoryRoot root = new DirectoryRoot();
        DirectoryActor practitioner = new DirectoryActor("practitioner");
        DirectoryActor organization = new DirectoryActor("organization");
        LocalIdentifier practitionerKey = new LocalIdentifier("directory", "actor", "practitioner");
        LocalIdentifier organizationKey = new LocalIdentifier("directory", "actor", "organization");
        practitioner.addLocalIdentifier(practitionerKey);
        organization.addLocalIdentifier(organizationKey);
        root.addChild(practitioner);
        root.addChild(organization);
        root.addInternalReference(new Local(practitionerKey));
        root.addInternalReference(new Local(organizationKey));

        assertSame(practitioner, root.resolveLocal(new Local(practitionerKey)).orElseThrow());
        assertSame(organization, root.resolveLocal(new Local(organizationKey)).orElseThrow());
        assertNotSame(practitioner, organization);
        assertEquals("practitioner", practitioner.kind);
        assertEquals("organization", organization.kind);
        root.validate();
    }

    private record DirectoryValues(Identifier practitionerIdentifier, List<HumanName> names,
            Identifier organizationIdentifier, Address address, List<ContactPoint> contacts,
            Availability availability) {
        private DirectoryValues {
            names = List.copyOf(names);
            contacts = List.copyOf(contacts);
        }
    }

    private static final class DirectoryActor extends CompositeBusinessElement {
        private final String kind;

        private DirectoryActor(String kind) {
            this.kind = kind;
        }
    }

    private static final class DirectoryRoot extends CompositeBusinessElement {
        private final List<Element> children = new ArrayList<>();

        private void addChild(Element child) {
            children.add(child);
        }

        @Override
        protected void collectChildren(List<Element> children) {
            children.addAll(this.children);
        }
    }
}