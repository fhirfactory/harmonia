/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.util.List;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;
import org.junit.jupiter.api.Test;

class DataConceptAspectTest {
    @Test
    void supportsZeroOneAndMultipleAspectOccurrencesIncludingRepeatedMeanings() {
        BusinessFixture element = new BusinessFixture();
        assertTrue(element.aspects().isEmpty());
        DataConceptAspect first = new DataConceptAspect(coding("REPORT"));
        DataConceptAspect second = new DataConceptAspect(coding("REPORT"));
        element.addAspect(first);
        assertEquals(List.of(first), element.aspects());
        element.addAspect(second);

        assertEquals(2, element.aspects().size());
        assertSame(first, element.aspects().get(0));
        assertSame(second, element.aspects().get(1));
        assertNotSame(first, second);
        assertEquals(first.meaning(), second.meaning());
        assertFalse(first.context().isPresent());
        assertFalse(first.effective().isPresent());
        assertFalse(first.evidence().isPresent());
        assertFalse(first.assertedAt().isPresent());
        assertFalse(first.assessedAt().isPresent());
    }

    @Test
    void governedMeaningRequiresACodeEvenWhenPartialCodingIsPreserved() {
        assertThrows(NullPointerException.class,
                () -> new DataConceptAspect(new Coding("urn:meaning", null, null, "display only")));
    }

    @Test
    void preservesIndependentlyQualifiedSimultaneousFulfilmentAssertions() {
        BusinessFixture element = new BusinessFixture();
        LocalIdentifier qualification = key("qualification");
        LocalIdentifier roster = key("roster");
        LocalIdentifier activity = key("activity");
        LocalIdentifier completedAssignment = key("completed-assignment");
        for (LocalIdentifier identifier : List.of(qualification, roster, activity, completedAssignment)) {
            element.addLocalIdentifier(identifier);
        }

        OffsetDateTime now = OffsetDateTime.parse("2026-12-13T10:00:00+11:00");
        DataConceptAspect eligible = new DataConceptAspect(coding("CAN_BE_FULFILLED"));
        eligible.setContext(new Local(qualification));
        eligible.setEvidence(new Snapshot(reference(6)));
        eligible.setEffective(new Period(now.minusDays(30), now.plusDays(30)));

        DataConceptAspect expected = new DataConceptAspect(coding("SHOULD_BE_FULFILLED"));
        expected.setContext(new Local(roster));
        expected.setEvidence(new Snapshot(reference(9)));
        expected.setEffective(new Period(now.withHour(17), now.withHour(20)));

        DataConceptAspect active = new DataConceptAspect(coding("IS_BEING_FULFILLED"));
        active.setContext(new Local(activity));
        active.setEvidence(new Snapshot(reference(3)));
        active.setEffective(new Period(now.minusMinutes(2), now));
        active.setAssessedAt(now);

        DataConceptAspect fulfilled = new DataConceptAspect(coding("WAS_FULFILLED"));
        fulfilled.setContext(new Local(completedAssignment));
        fulfilled.setEvidence(new Snapshot(reference(2)));
        fulfilled.setEffective(new Period(now.minusDays(1).withHour(8), now.minusDays(1).withHour(12)));
        fulfilled.setAssertedAt(now);

        element.addAspect(eligible);
        element.addAspect(expected);
        element.addAspect(active);
        element.addAspect(fulfilled);

        assertEquals(List.of("CAN_BE_FULFILLED", "SHOULD_BE_FULFILLED", "IS_BEING_FULFILLED", "WAS_FULFILLED"),
                element.aspects().stream().map(aspect -> aspect.meaning().code()).toList());
        assertEquals(new Local(qualification), eligible.context().orElseThrow());
        assertEquals(new Local(roster), expected.context().orElseThrow());
        assertEquals(now, active.assessedAt().orElseThrow());
        assertEquals(now, fulfilled.assertedAt().orElseThrow());
        assertEquals(8, element.aspects().stream().map(DataConceptAspect::references).mapToInt(List::size).sum());
        assertEquals(List.of(new Local(qualification), new Snapshot(reference(6)),
                        new Local(roster), new Snapshot(reference(9)),
                        new Local(activity), new Snapshot(reference(3)),
                        new Local(completedAssignment), new Snapshot(reference(2))),
                element.referencesInSubtree());
        element.validate();
    }

    @Test
    void inspectionPreservesReferenceOccurrenceOrderInAspectQualifications() {
        BusinessFixture element = new BusinessFixture();
        LocalIdentifier key = key("context");
        element.addLocalIdentifier(key);
        DataConceptAspect aspect = new DataConceptAspect(coding("classification"));
        Local reference = new Local(key);
        aspect.setContext(reference);
        aspect.setEvidence(reference);
        element.addAspect(aspect);

        assertEquals(List.of(reference, reference), aspect.references());
        assertEquals(List.of(reference, reference), element.internalReferences());
        element.validate();
    }

    private static Coding coding(String code) {
        return new Coding("urn:example:fulfilment", "1", code, code);
    }

    private static LocalIdentifier key(String value) {
        return new LocalIdentifier("role", "qualification", value);
    }

    private static net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference reference(
            long revision) {
        return new net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference(
                net.fhirfactory.harmonia.model.core.naming.Topic.builder()
                        .addEntry("System", "Harmonia").addEntry("Concept", "Evidence", "1").build(),
                java.util.UUID.fromString("a6d00c7f-8fd1-44ab-b57c-703abdb154ec"), revision);
    }

    private static class BusinessFixture extends CompositeBusinessElement {
    }
}