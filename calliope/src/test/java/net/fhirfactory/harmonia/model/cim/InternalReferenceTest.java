/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import org.junit.jupiter.api.Test;

class InternalReferenceTest {
    private static final InformationUnitReference REVISION_7 = new InformationUnitReference(
            Topic.builder().addEntry("System", "Harmonia").addEntry("Concept", "Observation", "2.2").build(),
            UUID.fromString("a6d00c7f-8fd1-44ab-b57c-703abdb154ec"), 7);

    @Test
    void distinguishesLocalSnapshotAndCurrentWithoutResolvingManagedValues() {
        LocalIdentifier key = new LocalIdentifier("report", "entry", "observation");
        Local local = new Local(key);
        Snapshot snapshot = new Snapshot(REVISION_7);
        Current current = new Current(REVISION_7);
        assertEquals(key, local.target());
        assertSame(REVISION_7, snapshot.target());
        assertSame(REVISION_7, current.anchor());
        assertEquals(snapshot, new Snapshot(REVISION_7));
        assertEquals(current, new Current(REVISION_7));
    }

    @Test
    void snapshotsPreserveExactManagedRevisionAndCurrentKeepsItsExactAnchor() {
        InformationUnitReference revision8 = new InformationUnitReference(
                REVISION_7.concept(), REVISION_7.id(), 8);
        Snapshot snapshot = new Snapshot(REVISION_7);
        Current current = new Current(REVISION_7);
        assertEquals(7, snapshot.target().managedRevision());
        assertEquals(REVISION_7, current.anchor());
        assertFalse(snapshot.target().equals(revision8));
        assertFalse(new Current(revision8).anchor().equals(current.anchor()));
    }

    @Test
    void referencesAreInspectedInOccurrenceOrderWithoutManagedLookup() {
        BusinessFixture element = new BusinessFixture();
        LocalIdentifier key = new LocalIdentifier("report", "entry", "subject");
        element.addLocalIdentifier(key);
        Local local = new Local(key);
        Snapshot snapshot = new Snapshot(REVISION_7);
        Current current = new Current(REVISION_7);
        element.addInternalReference(local);
        element.addInternalReference(snapshot);
        element.addInternalReference(current);

        assertEquals(List.of(local, snapshot, current), element.internalReferences());
        assertEquals(List.of(local, snapshot, current), element.referencesInSubtree());
        assertSame(element, element.resolveLocal(local).orElseThrow());
        assertTrue(element.resolveLocal(snapshot).isEmpty());
        assertTrue(element.resolveLocal(current).isEmpty());
        element.validate();
    }

    private static class BusinessFixture extends CompositeBusinessElement {
    }
}