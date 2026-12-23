/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.OptionalLong;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.DigestEntry;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationCoordinates;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitDigest;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipRole;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;

/** Verifies Digest construction, same-UUID candidate revisions and successor inheritance. */
class InformationUnitDigestRevisionTest {
    private static final Topic QUALIFIER = Topic.fromCanonicalName("Characteristic=Feed");
    private static final Topic QUALIFIER_V2 = Topic.fromCanonicalNameWithVersion("Characteristic:2=Feed");
    private static final Topic VALUE = Topic.fromCanonicalName("Feed=Laboratory");
    private static final Topic REPLACEMENT = Topic.fromCanonicalName("Feed=Imaging");
    private static final DigestEntry ENTRY = DigestEntry.of(QUALIFIER, VALUE);
    private static final DigestEntry REPLACEMENT_ENTRY = DigestEntry.of(QUALIFIER, REPLACEMENT);

    @Test
    void buildersDefaultToAnEmptyDigestAndRejectNullDigestInputs() {
        InformationUnit omitted = InformationFixtures.unit();
        assertTrue(omitted.getDigest().isEmpty());
        assertEquals(omitted, InformationFixtures.builder().digest(InformationUnitDigest.empty()).build());
        assertThrows(InformationModelException.class,
                () -> InformationFixtures.builder().digest(null).build());

        InformationUnit source = InformationFixtures.builder()
                .digest(InformationUnitDigest.of(List.of(ENTRY))).build();
        MinimumMetadataSuccessorBuilder successor = minimumMetadataSuccessor(source);
        assertTrue(successor.build().getDigest().isEmpty());
        assertThrows(InformationModelException.class, () -> successor.digest(null).build());
    }

    @Test
    void effectiveDigestRevisionsKeepIdentityAndManagedRevisionWhileNoOpsReturnSource() {
        InformationUnitDigest initial = InformationUnitDigest.of(List.of(ENTRY));
        InformationUnit source = InformationFixtures.builder().digest(initial).build()
                .withPersistenceLifecycle(PersistenceLifecycleMetadata.notEstablished().withManagedRevision(7));
        InformationUnit replaced = source.reviseDigestWithEntry(REPLACEMENT_ENTRY);
        InformationUnit removed = replaced.reviseDigestWithoutEntry(QUALIFIER);

        assertEquals(source.getId(), replaced.getId());
        assertEquals(OptionalLong.of(7), replaced.getMetadata().getPersistenceLifecycle().getManagedRevision());
        assertEquals(OptionalLong.of(7), removed.getMetadata().getPersistenceLifecycle().getManagedRevision());
        assertEquals(VALUE, source.getDigest().getValue(QUALIFIER).orElseThrow());
        assertEquals(REPLACEMENT, replaced.getDigest().getValue(QUALIFIER).orElseThrow());
        assertTrue(removed.getDigest().isEmpty());
        assertSame(source, source.reviseDigestWithEntry(ENTRY));
        assertSame(source, source.reviseDigestWithoutEntry(QUALIFIER_V2));
        assertSame(source, source.reviseDigestEntries(List.of(ENTRY), List.of()));
        assertNotEquals(source, replaced);
        assertEquals(OptionalLong.empty(), InformationFixtures.builder().build().getMetadata()
                .getPersistenceLifecycle().getManagedRevision());
    }

    @Test
    void batchRevisionIsAtomicAndEffectiveBatchProducesOnlyOneCandidate() {
        InformationUnit source = InformationFixtures.builder()
                .digest(InformationUnitDigest.of(List.of(ENTRY))).build()
                .withPersistenceLifecycle(PersistenceLifecycleMetadata.notEstablished().withManagedRevision(7));
        DigestEntry second = DigestEntry.of(QUALIFIER_V2, REPLACEMENT);
        InformationUnit batch = source.reviseDigestEntries(List.of(second), List.of(QUALIFIER));

        assertEquals(source.getId(), batch.getId());
        assertEquals(1, batch.getDigest().getEntries().size());
        assertEquals(OptionalLong.of(7), batch.getMetadata().getPersistenceLifecycle().getManagedRevision());
        assertEquals(second, batch.getDigest().getEntry(QUALIFIER_V2).orElseThrow());
        assertSame(source, source.reviseDigestEntries(List.of(), List.of()));
        assertThrows(InformationModelException.class,
                () -> source.reviseDigestEntries(List.of(second), List.of(QUALIFIER_V2)));
        assertThrows(InformationModelException.class,
                () -> source.reviseDigestEntries(List.of(second,
                        DigestEntry.of(QUALIFIER_V2, VALUE)), List.of()));
        assertEquals(2, source.reviseDigestEntries(List.of(second), List.of()).getDigest().getEntries().size());
        assertEquals(1, source.getDigest().getEntries().size());
        assertEquals(ENTRY, source.getDigest().getEntry(QUALIFIER).orElseThrow());

        Topic valueVersionTwo = Topic.fromCanonicalNameWithVersion("Feed:2=Laboratory");
        InformationUnit withTwoEntries = source.reviseDigestWithEntry(second);
        InformationUnit versionOnlyReplacement = withTwoEntries.reviseDigestEntries(
                List.of(DigestEntry.of(QUALIFIER, valueVersionTwo)), List.of(QUALIFIER_V2));
        assertEquals(valueVersionTwo.getCanonicalNameWithVersion(), versionOnlyReplacement.getDigest()
                .getValue(QUALIFIER).orElseThrow().getCanonicalNameWithVersion());
        assertEquals(OptionalLong.of(7), versionOnlyReplacement.getMetadata().getPersistenceLifecycle()
                .getManagedRevision());
        assertEquals(VALUE, withTwoEntries.getDigest().getValue(QUALIFIER).orElseThrow());
    }

    @Test
    void otherSameIdentityRevisionsPreserveDigestAndCloneInheritsIt() {
        InformationUnit source = InformationFixtures.builder()
                .digest(InformationUnitDigest.of(List.of(ENTRY))).build();
        InformationUnit described = source.withDescription("Updated");
        InformationUnit located = described.reviseCoordinates(InformationCoordinates.of(
                null, null, InformationFixtures.topic("Location", "SiteB"), null));
        InformationUnit clone = located.deriveSuccessorAsClone(InformationFixtures.OTHER_ID,
                RelationshipRole.DERIVED_FROM);

        assertEquals(source.getDigest(), described.getDigest());
        assertEquals(source.getDigest(), located.getDigest());
        assertEquals(source.getId(), located.getId());
        assertEquals(InformationFixtures.OTHER_ID, clone.getId());
        assertSame(source.getDigest(), clone.getDigest());
        assertEquals(source.getId(), clone.getMetadata().getRelationships().getRelationships().getFirst()
                .getTargetInformationUnitId().orElseThrow());
        assertNotEquals(source, clone);
        InformationUnit cloneRevision = clone.reviseDigestWithEntry(REPLACEMENT_ENTRY);
        assertEquals(REPLACEMENT, cloneRevision.getDigest().getValue(QUALIFIER).orElseThrow());
        assertEquals(VALUE, source.getDigest().getValue(QUALIFIER).orElseThrow());
    }

    @Test
    void minimumMetadataSuccessorStartsEmptyAndCanReceiveItsOwnImmutableDigest() {
        InformationUnitDigest digest = InformationUnitDigest.of(List.of(ENTRY));
        InformationUnit source = InformationFixtures.builder().digest(digest).build();
        MinimumMetadataSuccessorBuilder builder = minimumMetadataSuccessor(source);
        InformationUnit empty = builder.build();
        InformationUnit successor = builder.digest(digest).build();

        assertTrue(empty.getDigest().isEmpty());
        assertEquals(InformationFixtures.OTHER_ID, successor.getId());
        assertEquals(digest, successor.getDigest());
        assertSame(digest, successor.getDigest());
        assertEquals(ENTRY, source.getDigest().getEntry(QUALIFIER).orElseThrow());
    }

    private static MinimumMetadataSuccessorBuilder minimumMetadataSuccessor(InformationUnit source) {
        return source.deriveSuccessorWithMinimumMetadata(InformationFixtures.OTHER_ID,
                        RelationshipRole.DERIVED_FROM)
                .informationConcept(InformationFixtures.concept()).description("Successor")
                .quality(InformationFixtures.quality()).informationAuthority(InformationFixtures.authority())
                .representation(InformationFixtures.representation());
    }
}