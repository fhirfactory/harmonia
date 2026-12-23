/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.CacheLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationCoordinates;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.OriginMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.NamingXmlCodec;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.ActivityMetadata;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.DeltionMetadata;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.workflow.entity.Pragma;
import net.fhirfactory.harmonia.model.core.workflow.entity.PragmaAssembly;
import org.junit.jupiter.api.Test;

/** Uses the public operational API from a separate package against an existing IU fixture. */
class PragmaAdapterCompatibilityTest {
    @Test
    void anAdapterCanAssembleRestoreAndProjectAnExactReferenceUsingOnlyCalliopeAndJava() {
        var lifecycle = PersistenceLifecycleMetadata.notEstablished().withManagedRevision(42);
        InformationUnit iu = InformationFixtures.unit().withPersistenceLifecycle(lifecycle);
        var input = ref(iu);

        UUID occurrence = UUID.fromString("78e8d6d4-56ea-4fb3-a35f-04386b72deed");
        Topic role = Topic.builder().addEntry("OperationalRole", "Pragma", "1").build();
        Topic concept = Topic.builder().addEntry("Work", "Apply", "1").build();
        var whereFrom = new SoftwareComponentInstanceReference("Harmonia",
                Topic.builder().addEntry("Component", "Adapter", "2").build(), iu.getId());
        var metadata = new DeltionMetadata(OriginMetadata.unknown(), SecurityMetadata.none(),
                InformationCoordinates.unplaced(), lifecycle, CacheLifecycleMetadata.notCached(), ActivityMetadata.none());
        var assembler = new PragmaAssembly(role);
        var record = assembler.assemble(occurrence, concept, whereFrom, input, metadata);
        Pragma view = assembler.project(assembler.restore(occurrence, record.id(), record.role(),
                record.roleAttributeData(), record.metadata()));

        assertEquals(occurrence, view.id());
        assertEquals(concept.getEntries(), view.concept().getEntries());
        assertEquals(whereFrom, view.whereFrom());
        assertEquals(iu.getId(), view.input().id());
        assertEquals(42, view.input().managedRevision());
        assertEquals(iu.getInformationConcept().getEntries(), view.input().concept().getEntries());
        assertEquals("Harmonia.Observation", view.input().name());
        assertEquals("System:1=Harmonia.Concept:2\\.0=Observation.0f8fad5b-d9cb-469f-a165-70867728950e.42",
                record.roleAttributeData().get("input"));

        Topic decoded = NamingXmlCodec.readTopic(NamingXmlCodec.writeTopic(view.input().concept()));
        assertEquals(iu.getInformationConcept().getEntries(), decoded.getEntries());
        assertEquals(input, new InformationUnitReference(decoded, iu.getId(), 42));
    }

    @Test
    void rejectsExactReferenceCorrespondenceWhenSameIuUuidAndRevisionHaveDifferentConceptData() {
        var lifecycle = PersistenceLifecycleMetadata.notEstablished().withManagedRevision(42);
        InformationUnit iu = InformationFixtures.unit().withPersistenceLifecycle(lifecycle);
        var expected = ref(iu);
        var versionConflict = InformationFixtures.builder().informationConcept(
                Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Concept:2\\.1=Observation"))
                .build().withPersistenceLifecycle(lifecycle);
        var conceptConflict = InformationFixtures.builder().informationConcept(
                Topic.fromCanonicalName("System=Harmonia.Concept=Other"))
                .build().withPersistenceLifecycle(lifecycle);

        assertEquals(iu.getId(), versionConflict.getId());
        assertEquals(iu.getInformationConcept(), versionConflict.getInformationConcept());
        assertNotEquals(expected, ref(versionConflict));
        assertNotEquals(expected, ref(conceptConflict));
        assertNotEquals(expected, ref(iu.withPersistenceLifecycle(lifecycle.withManagedRevision(43))));
    }

    @Test
    void pragmaExposesExactlyTheFourAgreedPublicMethods() {
        Set<String> methods = Arrays.stream(Pragma.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .map(Method::getName)
                .collect(Collectors.toSet());
        assertEquals(Set.of("id", "concept", "whereFrom", "input"), methods);
        assertEquals(0, Pragma.class.getConstructors().length);
    }

    private static InformationUnitReference ref(InformationUnit unit) {
        return new InformationUnitReference(unit.getInformationConcept(), unit.getId(),
                unit.getMetadata().getPersistenceLifecycle().getManagedRevision().orElseThrow());
    }
}
