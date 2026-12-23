/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.workflow.entity;

import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.IMMUTABILITY_VIOLATION;
import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.INCONSISTENT_INPUT;
import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.INVALID_INPUT;
import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.MISSING_INPUT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ASSEMBLY;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ATTRIBUTES;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.COMPONENT_ID;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.COMPONENT_TEXT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.CONCEPT_TEXT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.IU_ID;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.IU_TEXT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.PRAGMA_ID;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ROLE;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.UNDERTAKING;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.assemble;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.componentReference;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.iuReference;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.metadata;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.rejection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.Deltion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Exercises independently assembled, restored and projected Pragma representations. */
class PragmaAssemblyTest {
    @Test
    void assemblesIndependentVersionedRoleAndUndertakingTopics() {
        Deltion value = assemble();
        Pragma pragma = ASSEMBLY.project(value);

        assertEquals(ROLE.getEntries(), value.role().getEntries());
        assertEquals(UNDERTAKING.getEntries(), pragma.concept().getEntries());
        assertNotEquals(value.role(), pragma.concept());
        assertEquals(ATTRIBUTES, value.roleAttributeData());
        assertEquals(PRAGMA_ID, pragma.id());
        assertEquals(componentReference(), pragma.whereFrom());
        assertEquals(iuReference(), pragma.input());
    }

    @Test
    void differentUuidsRemainDistinctOccurrencesWithIdenticalOtherProperties() {
        Pragma first = ASSEMBLY.project(assemble());
        UUID secondId = UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950f");
        Pragma second = ASSEMBLY.project(ASSEMBLY.assemble(secondId, UNDERTAKING, componentReference(),
                iuReference(), metadata()));

        assertEquals(secondId, second.id());
        assertNotEquals(first.id(), second.id());
        assertEquals(first.concept().getEntries(), second.concept().getEntries());
        assertEquals(first.whereFrom(), second.whereFrom());
        assertEquals(first.input(), second.input());
    }

    @Test
    void restoresExactIdentityAndCopiesAttributesIndependentlyOfMapOrder() {
        Map<String, String> supplied = new LinkedHashMap<>();
        supplied.put("input", IU_TEXT);
        supplied.put("whereFrom", COMPONENT_TEXT);
        supplied.put("concept", CONCEPT_TEXT);

        Deltion restored = ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, supplied, metadata());
        Pragma projected = ASSEMBLY.project(restored);
        supplied.put("concept", "Entity=Replacement");
        supplied.clear();

        assertEquals(PRAGMA_ID, restored.id());
        assertEquals(ROLE.getEntries(), restored.role().getEntries());
        assertEquals(ATTRIBUTES, restored.roleAttributeData());
        assertEquals(UNDERTAKING.getEntries(), projected.concept().getEntries());
        assertEquals(COMPONENT_TEXT, projected.whereFrom().toCanonicalString());
        assertEquals(IU_TEXT, projected.input().toCanonicalString());
        assertThrows(UnsupportedOperationException.class, () -> restored.roleAttributeData().put("concept", "changed"));
        assertThrows(UnsupportedOperationException.class, () -> restored.roleAttributeData().entrySet()
                .iterator().next().setValue("changed"));
    }

    @Test
    void restoresVersionedUnicodeConceptsWithEscapesInAllAttributes() {
        String topicText = "N\\:1:v\\=1=Révision\\.";
        var attributes = Map.of("concept", topicText,
                "whereFrom", "Harmonia:" + topicText + ".550e8400-e29b-41d4-a716-446655440000",
                "input", topicText + ".123e4567-e89b-12d3-a456-426614174000.9223372036854775807");
        Topic expected = Topic.builder().addEntry("N:1", "Révision.", "v=1").build();

        Deltion value = ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, attributes, metadata());
        Pragma projection = ASSEMBLY.project(value);
        assertEquals(attributes, value.roleAttributeData());
        assertEquals(expected.getEntries(), projection.concept().getEntries());
        assertEquals(expected.getEntries(), projection.whereFrom().concept().getEntries());
        assertEquals(expected.getEntries(), projection.input().concept().getEntries());
        assertEquals(Long.MAX_VALUE, projection.input().managedRevision());
    }

    @Test
    void rejectsMissingFieldsAndWrongRequestedIdentity() {
        rejection(MISSING_INPUT, "role", () -> new PragmaAssembly(null));
        rejection(MISSING_INPUT, "id", () -> ASSEMBLY.assemble(null, UNDERTAKING, componentReference(), iuReference(), metadata()));
        rejection(MISSING_INPUT, "concept", () -> ASSEMBLY.assemble(PRAGMA_ID, null, componentReference(), iuReference(), metadata()));
        rejection(MISSING_INPUT, "whereFrom", () -> ASSEMBLY.assemble(PRAGMA_ID, UNDERTAKING, null, iuReference(), metadata()));
        rejection(MISSING_INPUT, "input", () -> ASSEMBLY.assemble(PRAGMA_ID, UNDERTAKING, componentReference(), null, metadata()));
        rejection(MISSING_INPUT, "metadata", () -> ASSEMBLY.assemble(PRAGMA_ID, UNDERTAKING, componentReference(), iuReference(), null));
        rejection(MISSING_INPUT, "restore.expectedId", () -> ASSEMBLY.restore(null, PRAGMA_ID, ROLE, ATTRIBUTES, metadata()));
        rejection(MISSING_INPUT, "restore.id", () -> ASSEMBLY.restore(PRAGMA_ID, null, ROLE, ATTRIBUTES, metadata()));
        rejection(MISSING_INPUT, "restore.role", () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, null, ATTRIBUTES, metadata()));
        rejection(MISSING_INPUT, "restore.metadata", () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, ATTRIBUTES, null));
        rejection(MISSING_INPUT, "restore.roleAttributeData", () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, null, metadata()));
        rejection(INCONSISTENT_INPUT, "restore.id", () -> ASSEMBLY.restore(PRAGMA_ID, IU_ID, ROLE, ATTRIBUTES, metadata()));
        rejection(MISSING_INPUT, "deltion", () -> ASSEMBLY.project(null));
    }

    @Test
    void rejectsAStoredRoleWithDifferentClassificationOrOnlyDifferentVersion() {
        Topic differentRole = Topic.builder().addEntry("OperationalRole", "AnotherRole", "1").build();
        Topic differentVersion = Topic.builder().addEntry("OperationalRole", "Pragma", "2").build();
        assertEquals(ROLE, differentVersion, "plain Topic equality would miss this change");
        for (Topic wrongRole : new Topic[] { differentRole, differentVersion }) {
            rejection(INCONSISTENT_INPUT, "restore.role",
                    () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, wrongRole, ATTRIBUTES, metadata()));
            Deltion foreign = new PragmaAssembly(wrongRole).assemble(PRAGMA_ID, UNDERTAKING,
                    componentReference(), iuReference(), metadata());
            rejection(INCONSISTENT_INPUT, "role", () -> ASSEMBLY.project(foreign));
            rejection(IMMUTABILITY_VIOLATION, "role", () -> ASSEMBLY.validateTransition(assemble(), foreign));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"concept", "whereFrom", "input"})
    void rejectsEachMissingAttributeOrIncorrectlyCasedKey(String key) {
        Map<String, String> attributes = new HashMap<>(ATTRIBUTES);
        String value = attributes.remove(key);
        rejection(MISSING_INPUT, "restore.roleAttributeData." + key,
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, attributes, metadata()));

        attributes.put(key.toUpperCase(java.util.Locale.ROOT), value);
        rejection(MISSING_INPUT, "restore.roleAttributeData." + key,
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, attributes, metadata()));
    }

    @Test
    void rejectsUnexpectedKeysAndNonStringOrNullAttributesWithoutEchoingSuppliedData() {
        Map<String, String> attributes = new HashMap<>(ATTRIBUTES);
        attributes.put("sensitive-extra-key", "sensitive-value");
        rejection(INVALID_INPUT, "restore.roleAttributeData",
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, attributes, metadata()));

        Map<String, String> nullValue = new HashMap<>(ATTRIBUTES);
        nullValue.put("input", null);
        rejection(MISSING_INPUT, "restore.roleAttributeData.value",
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, nullValue, metadata()));

        Map<String, String> blankKey = Map.of(" ", COMPONENT_TEXT);
        rejection(INVALID_INPUT, "restore.roleAttributeData.key",
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, blankKey, metadata()));

        Map<String, String> nullKey = new HashMap<>();
        nullKey.put(null, CONCEPT_TEXT);
        rejection(MISSING_INPUT, "restore.roleAttributeData.key",
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, nullKey, metadata()));
        rejection(INVALID_INPUT, "restore.roleAttributeData.value",
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, uncheckedMap(Map.of("input", 42)), metadata()));
        rejection(INVALID_INPUT, "restore.roleAttributeData.key",
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, uncheckedMap(Map.of(42, "raw")), metadata()));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> uncheckedMap(Map<?, ?> attributes) {
        return (Map<String, String>) attributes;
    }

    static Stream<Arguments> malformedAttributes() {
        return Stream.of(
                Arguments.of("concept", "Concept=Sensitive\\q", "concept"),
                Arguments.of("whereFrom", "Sensitive", "whereFrom"),
                Arguments.of("whereFrom", "Sensitive:Component=Ponos.1-1-1-1-1", "whereFrom.id"),
                Arguments.of("input", "Concept=Sensitive.123e4567-e89b-12d3-a456-426614174000.0", "input.managedRevision"),
                Arguments.of("input", "", "input"));
    }

    @ParameterizedTest
    @MethodSource("malformedAttributes")
    void rejectsMalformedStoredAttributesWithOperationAndField(String key, String invalid, String field) {
        Map<String, String> attributes = new HashMap<>(ATTRIBUTES);
        attributes.put(key, invalid);
        rejection(INVALID_INPUT, "restore.roleAttributeData." + field,
                () -> ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, attributes, metadata()));

        Pragma unchanged = ASSEMBLY.project(assemble());
        assertEquals(COMPONENT_TEXT, unchanged.whereFrom().toCanonicalString());
        assertEquals(IU_TEXT, unchanged.input().toCanonicalString());
    }

    static Stream<Arguments> successorChanges() {
        return Stream.of(
                Arguments.of("concept", "Domain=ICT.Scope:2\\.0=Undertakings.Entity=AdmissionReview"),
                Arguments.of("concept", "Domain=ICT.Scope:1\\.0=Undertakings.Entity=Different"),
                Arguments.of("whereFrom", COMPONENT_TEXT.replace("Harmonia:", "AnotherSolution:")),
                Arguments.of("whereFrom", COMPONENT_TEXT.replace("2\\.4", "2\\.5")),
                Arguments.of("whereFrom", COMPONENT_TEXT.replace("AdmissionParser", "DifferentParser")),
                Arguments.of("whereFrom", COMPONENT_TEXT.replace(COMPONENT_ID.toString(), PRAGMA_ID.toString())),
                Arguments.of("input", IU_TEXT.replace("Observation", "DifferentConcept")),
                Arguments.of("input", IU_TEXT.replace("2\\.1", "2\\.2")),
                Arguments.of("input", IU_TEXT.replace(IU_ID.toString(), PRAGMA_ID.toString())),
                Arguments.of("input", "System=Harmonia.Concept:2\\.1=Observation.123e4567-e89b-12d3-a456-426614174000.43"));
    }

    @ParameterizedTest
    @MethodSource("successorChanges")
    void rejectsEveryChangedWorkPropertyInAnIndependentlyValidSameIdentityCandidate(String key, String changed) {
        Deltion current = assemble();
        Map<String, String> attributes = new HashMap<>(ATTRIBUTES);
        attributes.put(key, changed);
        Deltion proposed = ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, attributes, metadata());
        assertNotEquals(current.roleAttributeData(), proposed.roleAttributeData());
        rejection(IMMUTABILITY_VIOLATION, "roleAttributeData", () -> ASSEMBLY.validateTransition(current, proposed));
        assertEquals(ATTRIBUTES, current.roleAttributeData());
        assertEquals(PRAGMA_ID, ASSEMBLY.project(current).id());
    }

    @Test
    void rejectsChangedOccurrenceIdentityAndInvalidUnboundCandidates() {
        Deltion current = assemble();
        Deltion other = ASSEMBLY.assemble(IU_ID, UNDERTAKING, componentReference(), iuReference(), metadata());
        rejection(IMMUTABILITY_VIOLATION, "id", () -> ASSEMBLY.validateTransition(current, other));
        Deltion malformed = Deltion.of(PRAGMA_ID, ROLE, metadata(), Map.of("concept", "Concept=Work"));
        rejection(MISSING_INPUT, "roleAttributeData.whereFrom", () -> ASSEMBLY.project(malformed));
        rejection(MISSING_INPUT, "roleAttributeData.whereFrom", () -> ASSEMBLY.validateTransition(current, malformed));
        rejection(MISSING_INPUT, "proposed", () -> ASSEMBLY.validateTransition(current, null));
        rejection(MISSING_INPUT, "current", () -> ASSEMBLY.validateTransition(null, current));
        rejection(MISSING_INPUT, "current", () -> ASSEMBLY.replaceMetadata(null, metadata()));
        rejection(MISSING_INPUT, "metadata", () -> ASSEMBLY.replaceMetadata(current, null));
    }
}
