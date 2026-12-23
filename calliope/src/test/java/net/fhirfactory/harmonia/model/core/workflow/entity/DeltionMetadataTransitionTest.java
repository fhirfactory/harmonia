/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.workflow.entity;

import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.IMMUTABILITY_VIOLATION;
import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.INCONSISTENT_INPUT;
import static net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory.MISSING_INPUT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ACTOR;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ASSEMBLY;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ATTRIBUTES;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.EVENT_INSTANT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.IU_TEXT;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ORIGIN;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.PRAGMA_ID;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.ROLE;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.SECURITY;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.assemble;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.metadata;
import static net.fhirfactory.harmonia.model.core.workflow.entity.OperationalFixtures.rejection;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.model.core.operations.entity.Deltion;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.ActivityMetadata;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.DeltionMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.CacheLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationCoordinates;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.OriginMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Verifies common lifecycle invariants and role-specific preservation of Pragma properties. */
class DeltionMetadataTransitionTest {
    @Test
    void validSuccessorChangesMetadataWhileKeepingAllPragmaProperties() {
        Deltion before = assemble();
        DeltionMetadata prior = before.metadata();
        Topic entry = Topic.builder().addEntry("Endpoint", "Admission").build();
        OriginMetadata origin = prior.origin().establishEntryComponent(entry);
        InformationCoordinates coordinates = InformationCoordinates.of(null, null,
                Topic.builder().addEntry("Site", "FixtureB").build(), null);
        var lifecycle = prior.persistenceLifecycle().withManagedRevision(4).withLegalHold(true);
        var activity = new ActivityMetadata(Optional.of(EVENT_INSTANT),
                Optional.of(EVENT_INSTANT.plusSeconds(10)), Optional.of(ACTOR));
        var proposedMetadata = new DeltionMetadata(origin, SecurityMetadata.of(Set.of(SECURITY)), coordinates,
                lifecycle, CacheLifecycleMetadata.notCached().withActiveGeneration("generation-2"), activity);

        Deltion after = ASSEMBLY.replaceMetadata(before, proposedMetadata);
        assertDoesNotThrow(() -> ASSEMBLY.validateTransition(before, after));
        assertSame(proposedMetadata, after.metadata());
        assertEquals(3, before.metadata().persistenceLifecycle().getManagedRevision().orElseThrow());
        assertEquals(4, after.metadata().persistenceLifecycle().getManagedRevision().orElseThrow());
        assertEquals(ROLE.getEntries(), after.role().getEntries());
        assertEquals(ATTRIBUTES, after.roleAttributeData());

        Pragma first = ASSEMBLY.project(before);
        Pragma second = ASSEMBLY.project(after);
        assertEquals(first.id(), second.id());
        assertEquals(first.concept().getEntries(), second.concept().getEntries());
        assertEquals(first.whereFrom(), second.whereFrom());
        assertEquals(first.input(), second.input());
        assertEquals(42, second.input().managedRevision());
    }

    @Test
    void cacheManifestationReplacementAndRestorePreserveBusinessActivityAndRevision() {
        Deltion original = assemble();
        DeltionMetadata current = original.metadata();
        var replaced = new DeltionMetadata(current.origin(), current.security(), current.coordinates(),
                current.persistenceLifecycle(), CacheLifecycleMetadata.notCached(), current.lastActivity());
        Deltion uncached = ASSEMBLY.replaceMetadata(original, replaced);
        Deltion restored = ASSEMBLY.restore(PRAGMA_ID, PRAGMA_ID, ROLE, ATTRIBUTES, uncached.metadata());

        assertTrue(restored.metadata().cacheLifecycle().getActiveGeneration().isEmpty());
        assertEquals(current.lastActivity(), restored.metadata().lastActivity());
        assertEquals(current.persistenceLifecycle(), restored.metadata().persistenceLifecycle());
        assertEquals(IU_TEXT, ASSEMBLY.project(restored).input().toCanonicalString());
    }

    @Test
    void rejectsVersionChangesAndRemovalOfEstablishedOrigin() {
        Deltion before = assemble();
        DeltionMetadata metadata = before.metadata();
        var changedOrigin = OriginMetadata.unknown()
                .establishSourceSystem(Topic.builder().addEntry("System", "Harmonia", "2").build());
        for (OriginMetadata proposed : new OriginMetadata[] { changedOrigin, OriginMetadata.unknown() }) {
            var candidate = new DeltionMetadata(proposed, metadata.security(), metadata.coordinates(),
                    metadata.persistenceLifecycle(), metadata.cacheLifecycle(), metadata.lastActivity());
            rejection(IMMUTABILITY_VIOLATION, "origin.sourceSystem", () -> ASSEMBLY.replaceMetadata(before, candidate));
        }
        assertEquals(ORIGIN.getEntries(), before.metadata().origin().getSourceSystem().orElseThrow().getEntries());
    }

    @Test
    void rejectsRemovalAndRegressionOfEstablishedManagedRevision() {
        Deltion before = assemble();
        DeltionMetadata metadata = before.metadata();
        var emptyLifecycle = PersistenceLifecycleMetadata.notEstablished();
        for (PersistenceLifecycleMetadata proposed : new PersistenceLifecycleMetadata[] {
                emptyLifecycle, emptyLifecycle.withManagedRevision(2) }) {
            var candidate = new DeltionMetadata(metadata.origin(), metadata.security(), metadata.coordinates(),
                    proposed, metadata.cacheLifecycle(), metadata.lastActivity());
            rejection(IMMUTABILITY_VIOLATION, "persistence.managedRevision", () -> ASSEMBLY.replaceMetadata(before, candidate));
        }
        assertEquals(3, before.metadata().persistenceLifecycle().getManagedRevision().orElseThrow());
    }

    @Test
    void rejectsPragmaSecurityReplacementEvenWhenOnlyAVersionChanges() {
        Deltion before = assemble();
        DeltionMetadata metadata = before.metadata();
        Topic versionTwo = Topic.builder().addEntry("Policy", "Restricted", "2").build();
        assertEquals(SECURITY, versionTwo);
        for (SecurityMetadata proposed : new SecurityMetadata[] {
                SecurityMetadata.of(Set.of(versionTwo)), SecurityMetadata.none() }) {
            var candidate = new DeltionMetadata(metadata.origin(), proposed, metadata.coordinates(),
                    metadata.persistenceLifecycle(), metadata.cacheLifecycle(), metadata.lastActivity());
            rejection(IMMUTABILITY_VIOLATION, "security.requirements", () -> ASSEMBLY.replaceMetadata(before, candidate));
        }
        assertEquals(Set.of(SECURITY), before.metadata().security().getRequirements());
        assertThrows(UnsupportedOperationException.class,
                () -> before.metadata().security().getRequirements().clear());
    }

    @Test
    void commonDeltionTransitionSupportsDifferentRoleSpecificChanges() {
        Topic testRole = Topic.builder().addEntry("OperationalRole", "Counter").build();
        Deltion before = Deltion.of(PRAGMA_ID, testRole, metadata(), Map.of("count", "1"));
        Deltion after = Deltion.of(PRAGMA_ID, testRole, metadata(), Map.of("count", "2"));

        assertDoesNotThrow(() -> before.requireSuccessor(after));
        assertEquals("1", before.roleAttributeData().get("count"));
        assertEquals("2", after.roleAttributeData().get("count"));
        rejection(INCONSISTENT_INPUT, "role", () -> ASSEMBLY.project(after));
    }

    static Stream<Arguments> missingMetadataSlots() {
        DeltionMetadata m = metadata();
        return Stream.of(
                Arguments.of("origin", null, m.security(), m.coordinates(), m.persistenceLifecycle(), m.cacheLifecycle(), m.lastActivity()),
                Arguments.of("security", m.origin(), null, m.coordinates(), m.persistenceLifecycle(), m.cacheLifecycle(), m.lastActivity()),
                Arguments.of("coordinates", m.origin(), m.security(), null, m.persistenceLifecycle(), m.cacheLifecycle(), m.lastActivity()),
                Arguments.of("persistenceLifecycle", m.origin(), m.security(), m.coordinates(), null, m.cacheLifecycle(), m.lastActivity()),
                Arguments.of("cacheLifecycle", m.origin(), m.security(), m.coordinates(), m.persistenceLifecycle(), null, m.lastActivity()),
                Arguments.of("lastActivity", m.origin(), m.security(), m.coordinates(), m.persistenceLifecycle(), m.cacheLifecycle(), null));
    }

    @ParameterizedTest
    @MethodSource("missingMetadataSlots")
    void requiresEveryMetadataSlot(String field, OriginMetadata origin, SecurityMetadata security,
                                   InformationCoordinates coordinates, PersistenceLifecycleMetadata persistence,
                                   CacheLifecycleMetadata cache, ActivityMetadata activity) {
        rejection(MISSING_INPUT, "metadata." + field,
                () -> new DeltionMetadata(origin, security, coordinates, persistence, cache, activity));
    }

    @Test
    void activityRequiresExplicitMatchingAttributionAndPreservesActorVersion() {
        assertEquals(Optional.empty(), ActivityMetadata.none().actor());
        var check = new ActivityMetadata(Optional.of(EVENT_INSTANT), Optional.empty(), Optional.of(ACTOR));
        var update = new ActivityMetadata(Optional.empty(), Optional.of(EVENT_INSTANT), Optional.of(ACTOR));
        assertEquals(Optional.of(EVENT_INSTANT), check.lastCheckInstant());
        assertEquals(Optional.of(EVENT_INSTANT), update.lastUpdateInstant());

        Topic versionChange = Topic.builder().addEntry("Component", "AdmissionParser", "2.5").build();
        var changed = new ActivityMetadata(Optional.of(EVENT_INSTANT), Optional.empty(), Optional.of(versionChange));
        assertNotEquals(check, changed);
        assertEquals(check.hashCode(), new ActivityMetadata(Optional.of(EVENT_INSTANT), Optional.empty(), Optional.of(ACTOR)).hashCode());

        rejection(INCONSISTENT_INPUT, "lastActivity.actor",
                () -> new ActivityMetadata(Optional.of(EVENT_INSTANT), Optional.empty(), Optional.empty()));
        rejection(INCONSISTENT_INPUT, "lastActivity.actor",
                () -> new ActivityMetadata(Optional.empty(), Optional.empty(), Optional.of(ACTOR)));
        rejection(MISSING_INPUT, "lastActivity.lastCheckInstant",
                () -> new ActivityMetadata(null, Optional.empty(), Optional.empty()));
        rejection(MISSING_INPUT, "lastActivity.lastUpdateInstant",
                () -> new ActivityMetadata(Optional.empty(), null, Optional.empty()));
        rejection(MISSING_INPUT, "lastActivity.actor",
                () -> new ActivityMetadata(Optional.empty(), Optional.empty(), null));
    }
}
