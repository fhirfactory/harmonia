/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.CacheLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationRepresentation;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitRelationship;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipRole;
import org.junit.jupiter.api.Test;

/** KLEIO-REP-0001.06–08. Native content, revision and active generation evolve independently. */
class SingleRepresentationTest {
    private static final String DOCUMENT = "{\"resourceType\":\"Observation\",\"meta\":{\"versionId\":\"v7\"}}";

    /** Use a real versioned Calliope fixture and an opaque synthetic native document. */
    private static InformationUnit original() {
        var template = InformationFixtures.representation();
        var representation = InformationRepresentation.of(template.getContainerMetadata(),
                template.getContentMetadata(), Content.inlineText(DOCUMENT));
        return InformationFixtures.builder().representation(representation).build()
                .withPersistenceLifecycle(PersistenceLifecycleMetadata.notEstablished().withManagedRevision(3))
                .withCacheLifecycle(CacheLifecycleMetadata.notCached().withActiveGeneration("generation-11"));
    }

    @Test
    void existingUnitDoesNotAdmitASecondRepresentation() {
        var unit = original();
        var before = unit.getRepresentation();
        assertTrue(Arrays.stream(InformationUnit.class.getMethods())
                .noneMatch(method -> List.of(method.getParameterTypes()).contains(InformationRepresentation.class)));
        assertEquals(1, Arrays.stream(InformationUnit.class.getDeclaredFields())
                .filter(field -> field.getType() == InformationRepresentation.class).count());
        assertSame(before, unit.getRepresentation());
    }

    @Test
    void advancingManagedRevisionDoesNotChangeNativeVersionOrActiveGeneration() {
        var first = original();
        var next = first.withPersistenceLifecycle(first.getMetadata().getPersistenceLifecycle().withManagedRevision(4));
        assertEquals(3, first.getMetadata().getPersistenceLifecycle().getManagedRevision().orElseThrow());
        assertEquals(4, next.getMetadata().getPersistenceLifecycle().getManagedRevision().orElseThrow());
        assertEquals("generation-11", next.getMetadata().getCacheLifecycle().getActiveGeneration().orElseThrow());
        assertEquals(first.getInformationConcept().getEntries(), next.getInformationConcept().getEntries());
        assertEquals(first.getRepresentation(), next.getRepresentation());
        assertArrayEquals(DOCUMENT.getBytes(StandardCharsets.UTF_8),
                next.getRepresentation().getContent().getData().orElseThrow());
    }

    @Test
    void transformingToASummaryCreatesADerivedUnitWithoutRewritingTheSource() {
        var source = original();
        var concept = InformationFixtures.topic("Concept", "Summary", "1");
        var summary = InformationRepresentation.of(
                net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata.of(
                        concept, concept, "text/plain"),
                ContentMetadata.of(concept, concept, "text/plain", ContentDetail.empty()),
                Content.inlineText("Observation"));
        var derived = source.deriveSuccessorWithMinimumMetadata(InformationFixtures.OTHER_ID, RelationshipRole.DERIVED_FROM)
                .informationConcept(concept).description("synthetic summary").quality(source.getQuality())
                .informationAuthority(InformationFixtures.authority()).coordinates(source.getMetadata().getCoordinates())
                .representation(summary).build();
        assertNotEquals(source.getId(), derived.getId());
        assertEquals(summary, derived.getRepresentation());
        assertEquals(List.of(InformationUnitRelationship.toInformationUnit(RelationshipRole.DERIVED_FROM, source.getId())),
                derived.getMetadata().getRelationships().getRelationships());
        assertEquals(original(), source);
    }
}
