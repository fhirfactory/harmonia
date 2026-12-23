/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;

class ElementDigestTest {
    @Test
    void emptyDigestIsImmutableAndSupportsSequenceLookup() {
        ElementDigest empty = ElementDigest.empty();

        assertSame(empty, ElementDigest.empty());
        assertEquals(ElementDigest.of(List.of()), empty);
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());
        assertTrue(empty.entry(1).isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> empty.entries().add(entry(1, "value")));
    }

    @Test
    void duplicateSequencesAreRejectedRegardlessOfEntryContent() {
        ElementDigestEntry first = entry(4, "first");
        ElementDigestEntry identical = entry(4, "first");
        ElementDigestEntry different = entry(4, "different");

        ElementValidationException identicalFailure = assertThrows(ElementValidationException.class,
                () -> ElementDigest.of(first, identical));
        ElementValidationException differentFailure = assertThrows(ElementValidationException.class,
                () -> ElementDigest.of(first, different));
        assertEquals(ElementValidationException.Reason.DUPLICATE_DIGEST_SEQUENCE,
                identicalFailure.reason());
        assertEquals(ElementValidationException.Reason.DUPLICATE_DIGEST_SEQUENCE,
                differentFailure.reason());
    }

    @Test
    void gapsAndRepeatedContentAtDistinctSequencesArePreserved() {
        ElementDigestEntry first = entry(10, "same content");
        ElementDigestEntry second = entry(30, "same content");
        ElementDigest digest = ElementDigest.of(second, first);

        assertEquals(List.of(first, second), digest.entries());
        assertEquals(2, digest.size());
        assertEquals(first, digest.entry(10).orElseThrow());
        assertEquals(second, digest.entry(30).orElseThrow());
        ElementDigest reconstructed = ElementDigest.of(digest.entries());
        assertEquals(digest, reconstructed);
        assertEquals(List.of(10, 30), reconstructed.entries().stream()
                .map(ElementDigestEntry::sequence)
                .toList());
        assertFalse(digest.isEmpty());
        assertEquals(ElementDigest.of(first), ElementDigest.of(entry(10, "same content")));
    }

    @Test
    void orderIsDerivedFromSequenceAndControlsEqualityAndHashing() {
        ElementDigestEntry first = entry(10, "first");
        ElementDigestEntry second = entry(40, "second");
        ElementDigest suppliedInReverseOrder = ElementDigest.of(second, first);
        ElementDigest suppliedInSequenceOrder = ElementDigest.of(first, second);

        assertEquals(List.of(first, second), suppliedInReverseOrder.entries());
        assertEquals(suppliedInSequenceOrder, suppliedInReverseOrder);
        assertEquals(suppliedInSequenceOrder.hashCode(), suppliedInReverseOrder.hashCode());
        assertFalse(suppliedInSequenceOrder.equals(ElementDigest.of(first, entry(41, "second"))));
    }

    @Test
    void collectionConstructionTakesAnImmutableSnapshotAndIndependentDigestsMayReuseNumbers() {
        ElementDigestEntry first = entry(2, "first");
        List<ElementDigestEntry> source = new ArrayList<>(List.of(first));
        ElementDigest digest = ElementDigest.of(source);
        source.clear();

        assertEquals(List.of(first), digest.entries());
        assertThrows(UnsupportedOperationException.class, () -> digest.entries().clear());
        ElementDigest independent = ElementDigest.of(entry(2, "another digest"));
        assertNotEquals(digest, independent);
        assertEquals(2, independent.entry(2).orElseThrow().sequence());
        assertEquals(1, digest.size());
    }

    private static ElementDigestEntry entry(int sequence, String value) {
        Topic qualifier = Topic.builder().addEntry("FixtureQualifier", "Example").build();
        Topic structure = Topic.builder().addEntry("FixtureStructure", "Example").build();
        return new ElementDigestEntry(sequence, qualifier, structure, value);
    }
}