/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.operations.entity;

import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.IMMUTABILITY_VIOLATION;
import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.INVALID_INPUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.CacheLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationCoordinates;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.OriginMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.ActivityMetadata;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.DeltionMetadata;
import org.junit.jupiter.api.Test;

/** Verifies Deltion's common structural checks, defensive ownership and rejection safety. */
class DeltionContractTest {
    private static final UUID ID = UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e");
    private static final Topic ROLE = Topic.builder().addEntry("OperationalRole", "Test").build();

    @Test
    void copiesAttributeInputAndExposesAnImmutableSnapshot() {
        Map<String, String> supplied = new HashMap<>();
        supplied.put("attribute", "original");

        Deltion value = Deltion.of(ID, ROLE, metadata(), supplied);
        supplied.put("attribute", "changed");
        supplied.put("added", "later");

        assertEquals(Map.of("attribute", "original"), value.roleAttributeData());
        assertThrows(UnsupportedOperationException.class,
                () -> value.roleAttributeData().put("attribute", "changed"));
        assertThrows(UnsupportedOperationException.class,
                () -> value.roleAttributeData().entrySet().iterator().next().setValue("changed"));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void rejectsNonStringAndBlankKeysWithoutDisclosingAttributeValues() {
        Map nonStringKey = new HashMap();
        nonStringKey.put(42, "sensitive-value");
        assertInvalidKey(nonStringKey);

        Map blankKey = new HashMap();
        blankKey.put(" ", "sensitive-value");
        assertInvalidKey(blankKey);
    }

    @Test
    void rejectedSuccessorDoesNotAlterThePredecessor() {
        Deltion predecessor = Deltion.of(ID, ROLE, metadata(), Map.of("attribute", "unchanged"));
        UUID differentId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        Deltion proposed = Deltion.of(differentId, ROLE, metadata(), Map.of("attribute", "replacement"));

        InformationModelException rejected = assertThrows(InformationModelException.class,
                () -> predecessor.requireSuccessor(proposed));

        assertEquals(IMMUTABILITY_VIOLATION, rejected.getCategory());
        assertEquals("id", rejected.getField());
        assertEquals(ID, predecessor.id());
        assertEquals(Map.of("attribute", "unchanged"), predecessor.roleAttributeData());
    }

    @SuppressWarnings("unchecked")
    private static void assertInvalidKey(Map<?, ?> attributes) {
        InformationModelException rejected = assertThrows(InformationModelException.class,
                () -> Deltion.of(ID, ROLE, metadata(), (Map<String, String>) attributes));

        assertEquals(INVALID_INPUT, rejected.getCategory());
        assertEquals("roleAttributeData.key", rejected.getField());
        assertFalse(rejected.getMessage().contains("sensitive-value"));
    }

    private static DeltionMetadata metadata() {
        return new DeltionMetadata(OriginMetadata.unknown(), SecurityMetadata.none(), InformationCoordinates.unplaced(),
                PersistenceLifecycleMetadata.notEstablished(), CacheLifecycleMetadata.notCached(),
                ActivityMetadata.none());
    }
}