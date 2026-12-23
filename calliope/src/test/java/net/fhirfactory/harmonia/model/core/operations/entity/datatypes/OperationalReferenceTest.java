/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.operations.entity.datatypes;

import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.INVALID_INPUT;
import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.MISSING_INPUT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.COMPONENT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.COMPONENT_ID;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.COMPONENT_TEXT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.IU;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.IU_ID;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.IU_TEXT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.UNDERTAKING;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.componentReference;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.iuReference;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.rejection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Verifies canonical storage and complete value semantics for both reference kinds. */
class OperationalReferenceTest {
    @Test
    void componentReferenceUsesCanonicalQualifiedDataAndTheFriendlyFullName() {
        var encoded = componentReference();
        var restored = SoftwareComponentInstanceReference.fromCanonicalString(COMPONENT_TEXT);

        assertEquals(COMPONENT_TEXT, encoded.toCanonicalString());
        assertEquals(COMPONENT_TEXT, restored.toCanonicalString());
        assertEquals("Ponos.WorkflowGroup.AdmissionServices.AdmissionParser", restored.name());
        assertEquals("Harmonia", restored.solutionName());
        assertEquals(COMPONENT_ID, restored.id());
        assertEquals(COMPONENT.getEntries(), restored.concept().getEntries());
        assertEquals(encoded, restored);
        assertEquals(encoded.hashCode(), restored.hashCode());
        assertNotEquals(encoded.toCanonicalString(), encoded.toString());
    }

    @Test
    void iuReferencePreservesTheExactIuAssertionAndFriendlyFullName() {
        var encoded = iuReference();
        var restored = InformationUnitReference.fromCanonicalString(IU_TEXT);

        assertEquals(IU_TEXT, encoded.toCanonicalString());
        assertEquals(IU_TEXT, restored.toCanonicalString());
        assertEquals("Harmonia.Observation", restored.name());
        assertEquals(IU_ID, restored.id());
        assertEquals(42, restored.managedRevision());
        assertEquals(IU.getEntries(), restored.concept().getEntries());
        assertEquals(encoded, restored);
        assertEquals(encoded.hashCode(), restored.hashCode());
        assertNotEquals(encoded.toCanonicalString(), encoded.toString());
    }

    @Test
    void equalityAndHashingIncludeTopicVersionsAndAllOtherFields() {
        var producer = componentReference();
        Topic changedComponent = Topic.builder().addEntry("Component", "Ponos")
                .addEntry("Group", "WorkflowGroup").addEntry("Service", "AdmissionServices")
                .addEntry("Component", "AdmissionParser", "2.5").build();
        var producerVersion = new SoftwareComponentInstanceReference("Harmonia", changedComponent, COMPONENT_ID);
        assertEquals(producer.name(), producerVersion.name());
        assertEquals(producer.concept(), producerVersion.concept());
        assertNotEquals(producer, producerVersion);
        assertNotEquals(producer.hashCode(), producerVersion.hashCode());
        assertNotEquals(producer, new SoftwareComponentInstanceReference("harmonia", COMPONENT, COMPONENT_ID));
        assertNotEquals(producer, new SoftwareComponentInstanceReference("Harmonia", COMPONENT, IU_ID));

        var reference = iuReference();
        Topic changedIu = Topic.builder().addEntry("System", "Harmonia")
                .addEntry("Concept", "Observation", "2.2").build();
        var differingIuAssertion = new InformationUnitReference(changedIu, IU_ID, 42);
        assertEquals(reference.name(), differingIuAssertion.name());
        assertEquals(reference.concept(), differingIuAssertion.concept());
        assertNotEquals(reference, differingIuAssertion);
        assertNotEquals(reference.hashCode(), differingIuAssertion.hashCode());
        assertNotEquals(reference, new InformationUnitReference(IU, IU_ID, 43));
        assertNotEquals(reference, new InformationUnitReference(IU, COMPONENT_ID, 42));
        assertNotEquals(reference, new InformationUnitReference(UNDERTAKING, IU_ID, 42));
    }

    @Test
    void suffixParsingPreservesUnicodeAndFourEscapesIncludingAValueEndingInAPeriod() {
        Topic concept = Topic.builder().addEntry("Source:Name", "Clinique").addEntry("Name",
                "Séquence\\révision.", "v=1").build();
        String topicText = "Source\\:Name=Clinique.Name:v\\=1=Séquence\\\\révision\\.";
        String componentText = "Harmonia.EU-1:" + topicText + ".550e8400-e29b-41d4-a716-446655440000";
        String iuText = topicText + ".123e4567-e89b-12d3-a456-426614174000.1";

        var source = SoftwareComponentInstanceReference.fromCanonicalString(componentText);
        var input = InformationUnitReference.fromCanonicalString(iuText);
        assertEquals(concept.getEntries(), source.concept().getEntries());
        assertEquals(concept.getEntries(), input.concept().getEntries());
        assertEquals("Clinique.Séquence\\révision.", source.name());
        assertEquals(componentText, source.toCanonicalString());
        assertEquals(iuText, input.toCanonicalString());
    }

    @Test
    void acceptsBothPositiveRevisionBoundsAndTheLargestNamespace() {
        String iuPrefix = "System=Harmonia.Concept:2\\.1=Observation.123e4567-e89b-12d3-a456-426614174000.";
        assertEquals(1, InformationUnitReference.fromCanonicalString(iuPrefix + "1").managedRevision());
        assertEquals(Long.MAX_VALUE, InformationUnitReference.fromCanonicalString(
                iuPrefix + "9223372036854775807").managedRevision());

        String namespace = "H" + "a".repeat(63);
        var reference = new SoftwareComponentInstanceReference(namespace, COMPONENT, COMPONENT_ID);
        assertEquals(reference, SoftwareComponentInstanceReference.fromCanonicalString(reference.toCanonicalString()));
    }

    @Test
    void typedConstructionRejectsAbsentAndInvalidFields() {
        rejection(MISSING_INPUT, "solutionName", () -> new SoftwareComponentInstanceReference(null, COMPONENT, COMPONENT_ID));
        rejection(INVALID_INPUT, "solutionName", () -> new SoftwareComponentInstanceReference("1Harmonia", COMPONENT, COMPONENT_ID));
        rejection(MISSING_INPUT, "concept", () -> new SoftwareComponentInstanceReference("Harmonia", null, COMPONENT_ID));
        rejection(MISSING_INPUT, "id", () -> new SoftwareComponentInstanceReference("Harmonia", COMPONENT, null));
        rejection(MISSING_INPUT, "concept", () -> new InformationUnitReference(null, IU_ID, 42));
        rejection(MISSING_INPUT, "id", () -> new InformationUnitReference(IU, null, 42));
        rejection(INVALID_INPUT, "managedRevision", () -> new InformationUnitReference(IU, IU_ID, 0));
        rejection(INVALID_INPUT, "managedRevision", () -> new InformationUnitReference(IU, IU_ID, Long.MIN_VALUE));
        rejection(MISSING_INPUT, "reference", () -> InformationUnitReference.fromCanonicalString(null));
        rejection(MISSING_INPUT, "reference", () -> SoftwareComponentInstanceReference.fromCanonicalString(null));
    }

    static Stream<Arguments> malformedComponent() {
        String suffix = ":Component=Ponos.550e8400-e29b-41d4-a716-446655440000";
        return Stream.of(
                Arguments.of("Harmonia", "reference"),
                Arguments.of(suffix, "reference"),
                Arguments.of("Harmonia:.550e8400-e29b-41d4-a716-446655440000", "reference"),
                Arguments.of("Harmonia:Component=Ponos.", "id"),
                Arguments.of("Harmonia:Component=Ponos.550E8400-E29B-41D4-A716-446655440000", "id"),
                Arguments.of("Harmonia:Component=Ponos.1-1-1-1-1", "id"),
                Arguments.of("Harmonia:Component=Ponos..550e8400-e29b-41d4-a716-446655440000", "concept"),
                Arguments.of("Harmonia:Component=Ponos\\q.550e8400-e29b-41d4-a716-446655440000", "concept"),
                Arguments.of("Harmonia:Component:=Ponos.550e8400-e29b-41d4-a716-446655440000", "concept"),
                Arguments.of("Harmonia::Component=Ponos.550e8400-e29b-41d4-a716-446655440000", "concept"),
                Arguments.of("Harmonia " + suffix, "solutionName"),
                Arguments.of("Hårmonia" + suffix, "solutionName"),
                Arguments.of("H" + "a".repeat(64) + suffix, "solutionName"),
                Arguments.of("H".repeat(33_000) + suffix, "reference"));
    }

    @ParameterizedTest
    @MethodSource("malformedComponent")
    void rejectsMalformedComponentReferences(String text, String field) {
        rejection(INVALID_INPUT, field, () -> SoftwareComponentInstanceReference.fromCanonicalString(text));
    }

    static Stream<Arguments> malformedIu() {
        String prefix = "Concept=Observation.123e4567-e89b-12d3-a456-426614174000.";
        return Stream.concat(Stream.of(
                        Arguments.of("Concept=Observation", "reference"),
                        Arguments.of(".123e4567-e89b-12d3-a456-426614174000.42", "reference"),
                        Arguments.of("Concept=Observation..42", "id"),
                        Arguments.of("Concept=Observation.123E4567-E89B-12D3-A456-426614174000.42", "id"),
                        Arguments.of("Concept=Observation.123e4567e89b12d3a456426614174000.42", "id"),
                        Arguments.of("Concept=Observation..123e4567-e89b-12d3-a456-426614174000.42", "concept"),
                        Arguments.of("Concept=Observation.123e4567-e89b-12d3-a456-426614174000.42.9", "concept"),
                        Arguments.of("C".repeat(33_000) + prefix + "1", "reference")),
                Stream.of("", "0", "-1", "+1", "01", " 1", "1 ", "١", "9223372036854775808",
                        "10000000000000000000").map(revision -> Arguments.of(prefix + revision, "managedRevision")));
    }

    @ParameterizedTest
    @MethodSource("malformedIu")
    void rejectsMalformedIuReferences(String text, String field) {
        rejection(INVALID_INPUT, field, () -> InformationUnitReference.fromCanonicalString(text));
    }

    @Test
    void supportsAnyCanonicalUuidIncludingTheNilUuid() {
        UUID nil = new UUID(0, 0);
        assertEquals(nil, InformationUnitReference.fromCanonicalString(
                "Concept=Observation.00000000-0000-0000-0000-000000000000.1").id());
    }
}
