/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.model.cim.Snapshot;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import org.junit.jupiter.api.Test;

class LaboratoryObservationFixtureTest {
    @Test
    void labFixturePreservesCodedMeaningComparatorOffsetAndExactHistoricalEvidence() {
        CodeableConcept concept = new CodeableConcept(List.of(
                new Coding("http://loinc.org", "2.77", "14749-6", "Glucose in serum or plasma [Moles/volume]"),
                new Coding("urn:lab:local", "2026-01", "GLU-S", "Serum glucose")), null);
        Reference subject = new Reference("Patient/not-yet-resolved", null, null, "specimen subject");
        Quantity result = new Quantity(new BigDecimal("5.00"), QuantityComparator.LESS_THAN,
                "millimoles per litre", "http://unitsofmeasure.org", "mmol/L");
        FhirDateTime effective = new FhirDateTime("2026-03-31T14:40:00.120-05:00");
        CodeableConcept interpretation = new CodeableConcept(List.of(
                new Coding("http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation",
                        null, "L", "low")), null);
        Snapshot evidence = new Snapshot(new InformationUnitReference(
                Topic.builder().addEntry("System", "Harmonia")
                        .addEntry("Concept", "Observation", "2.2").build(),
                UUID.fromString("a6d00c7f-8fd1-44ab-b57c-703abdb154ec"), 7));
        LaboratoryObservation fixture = new LaboratoryObservation(concept, subject,
                new ObservationValue(result), effective, new PrimitiveValue(PrimitiveType.CODE, "final"),
                interpretation, evidence);

        assertEquals(List.of("http://loinc.org", "urn:lab:local"),
                fixture.code().coding().stream().map(Coding::system).toList());
        assertEquals("14749-6", fixture.code().coding().getFirst().code());
        assertTrue(fixture.code().coding().getFirst().display().contains("Moles/volume"));
        assertEquals("Patient/not-yet-resolved", fixture.subject().reference());
        assertEquals(QuantityComparator.LESS_THAN, fixture.value().quantity().comparator());
        assertEquals(new BigDecimal("5.00"), fixture.value().quantity().value());
        assertEquals("mmol/L", fixture.value().quantity().code());
        assertEquals("http://unitsofmeasure.org", fixture.value().quantity().system());
        assertEquals("2026-03-31T14:40:00.120-05:00", fixture.effective().value());
        assertEquals("final", fixture.status().lexicalValue());
        assertEquals("L", fixture.interpretation().coding().getFirst().code());
        assertEquals(7, fixture.evidence().target().managedRevision());
        assertTrue(new ObservationValue(new CodeableConcept(List.of(), "non-coded observation result"))
                .value() instanceof CodeableConcept);
        assertThrows(IllegalArgumentException.class,
                () -> new ObservationValue(new PrimitiveValue(PrimitiveType.DECIMAL, "5.0")));
    }

    private record LaboratoryObservation(CodeableConcept code, Reference subject, ObservationValue value,
            FhirDateTime effective, PrimitiveValue status, CodeableConcept interpretation, Snapshot evidence) {
    }

    private record ObservationValue(DataValue value) {
        private ObservationValue {
            if (!(value instanceof Quantity || value instanceof CodeableConcept || value instanceof Range
                    || value instanceof Ratio || value instanceof Period || value instanceof FhirDateTime
                    || value instanceof FhirTime || value instanceof PrimitiveValue primitive
                    && List.of(PrimitiveType.STRING, PrimitiveType.BOOLEAN, PrimitiveType.INTEGER)
                            .contains(primitive.type()))) {
                throw new IllegalArgumentException("Unsupported Observation.value[x] choice in this fixture");
            }
        }

        private Quantity quantity() {
            if (value instanceof Quantity quantity) {
                return quantity;
            }
            throw new IllegalStateException("Fixture value is not a Quantity");
        }
    }
}