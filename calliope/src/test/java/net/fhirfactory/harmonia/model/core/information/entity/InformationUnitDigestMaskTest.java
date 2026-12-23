/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.DigestEntry;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.DigestMaskCriterion;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitDigest;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitDigestMask;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import org.junit.jupiter.api.Test;

/** Verifies paired named-mask construction, union selection and immutable updates. */
class InformationUnitDigestMaskTest {
    private static final Topic LAB_QUALIFIER = Topic.fromCanonicalName("Kind=Laboratory");
    private static final Topic LAB_QUALIFIER_V2 = Topic.fromCanonicalNameWithVersion("Kind:2=Laboratory");
    private static final Topic IMAGE_QUALIFIER = Topic.fromCanonicalName("Kind=Imaging");
    private static final Topic POSITIVE_VALUE = Topic.fromCanonicalName("Finding=Positive");
    private static final Topic NEGATIVE_VALUE = Topic.fromCanonicalName("Finding=Negative");
    private static final DigestEntry LAB_POSITIVE = DigestEntry.of(LAB_QUALIFIER, POSITIVE_VALUE);
    private static final DigestEntry LAB_NEGATIVE = DigestEntry.of(LAB_QUALIFIER_V2, NEGATIVE_VALUE);
    private static final DigestEntry IMAGE_POSITIVE = DigestEntry.of(IMAGE_QUALIFIER, POSITIVE_VALUE);

    @Test
    void criteriaRequireBothMasksToMatchOneAndTheSameEntry() {
        DigestMaskCriterion paired = criterion("Kind=Laboratory", "Finding=Positive");
        InformationUnitDigest splitMatches = InformationUnitDigest.of(List.of(LAB_POSITIVE,
                DigestEntry.of(IMAGE_QUALIFIER, NEGATIVE_VALUE)));

        assertTrue(paired.matches(LAB_POSITIVE));
        assertFalse(paired.matches(LAB_NEGATIVE));
        assertFalse(paired.matches(IMAGE_POSITIVE));
        DigestMaskCriterion crossEntryOnly = criterion("Kind=Laboratory", "Finding=Negative");
        InformationUnitDigestMask crossEntryMask = InformationUnitDigestMask.of(
                Map.of("crossEntry", crossEntryOnly));
        assertFalse(crossEntryMask.matches(splitMatches));
        assertTrue(crossEntryMask.filter(splitMatches).isEmpty());
        assertThrows(InformationModelException.class, () -> paired.matches(null));
        assertThrows(InformationModelException.class, () -> DigestMaskCriterion.of(null, TopicMask.all()));
        assertThrows(InformationModelException.class, () -> DigestMaskCriterion.of(TopicMask.all(), null));
        assertEquals(paired, criterion("Kind=Laboratory", "Finding=Positive"));
        assertEquals(paired.hashCode(), criterion("Kind=Laboratory", "Finding=Positive").hashCode());
        assertTrue(paired.toString().contains("redacted"));
    }

    @Test
    void namedConstructionIsDefensiveAndCollectionConstructionRejectsDuplicateNames() {
        DigestMaskCriterion positive = criterion("Kind=Laboratory", "Finding=Positive");
        DigestMaskCriterion negative = criterion("Kind=Laboratory", "Finding=Negative");
        Map<String, DigestMaskCriterion> supplied = new HashMap<>();
        supplied.put("positive", positive);
        supplied.put("negative", negative);
        InformationUnitDigestMask mask = InformationUnitDigestMask.of(supplied);
        supplied.clear();

        assertEquals(2, mask.getCriteria().size());
        assertEquals(positive, mask.getCriterion("positive").orElseThrow());
        assertTrue(mask.getCriterion("absent").isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> mask.getCriteria().clear());
        assertThrows(InformationModelException.class, () -> InformationUnitDigestMask.of((Map<String,
                DigestMaskCriterion>) null));
        assertThrows(InformationModelException.class, () -> mask.getCriterion(null));
        assertThrows(InformationModelException.class, () -> mask.getCriterion("  "));

        InformationModelException duplicate = assertThrows(InformationModelException.class,
                () -> InformationUnitDigestMask.of(List.of(Map.entry("same", positive),
                        Map.entry("same", negative))));
        assertEquals("digestMask.name", duplicate.getField());
        Map<String, DigestMaskCriterion> invalid = new HashMap<>();
        invalid.put("valid", positive);
        invalid.put("", negative);
        assertThrows(InformationModelException.class, () -> InformationUnitDigestMask.of(invalid));

        Map<String, DigestMaskCriterion> referenceKeys = new IdentityHashMap<>();
        referenceKeys.put(new String("same"), positive);
        referenceKeys.put(new String("same"), negative);
        assertEquals(2, referenceKeys.size());
        InformationModelException referenceKeyFailure = assertThrows(InformationModelException.class,
                () -> InformationUnitDigestMask.of(referenceKeys));
        assertEquals("digestMask.name", referenceKeyFailure.getField());
        invalid.clear();
        invalid.put("null", null);
        assertThrows(InformationModelException.class, () -> InformationUnitDigestMask.of(invalid));
    }

    @Test
    void namedCriteriaAreOredAndFilteringReturnsIndependentUnionResults() {
        InformationUnitDigest digest = InformationUnitDigest.of(List.of(LAB_POSITIVE, LAB_NEGATIVE, IMAGE_POSITIVE));
        DigestMaskCriterion positives = criterion("*", "Finding=Positive");
        DigestMaskCriterion laboratory = criterion("Kind=Laboratory", "*");
        InformationUnitDigestMask mask = InformationUnitDigestMask.empty()
                .add("positive", positives).add("laboratory", laboratory);
        InformationUnitDigest selected = mask.filter(digest);

        assertTrue(mask.matches(digest));
        assertEquals(3, selected.getEntries().size());
        assertEquals(digest, selected);
        assertNotSame(digest, selected);
        assertEquals(mask, InformationUnitDigestMask.of(Map.of(
                "laboratory", laboratory, "positive", positives)));
        assertEquals(selected, digest.filter(mask));
        assertTrue(InformationUnitDigestMask.empty().isEmpty());
        assertFalse(InformationUnitDigestMask.empty().matches(digest));
        assertTrue(InformationUnitDigestMask.empty().filter(digest).isEmpty());

        InformationUnitDigest noMatch = InformationUnitDigest.of(List.of(IMAGE_POSITIVE));
        InformationUnitDigestMask noMatchMask = InformationUnitDigestMask.of(
                Map.of("negative", criterion("Kind=Laboratory", "Finding=Negative")));
        InformationUnitDigest emptyResult = noMatchMask.filter(noMatch);
        assertFalse(noMatchMask.matches(noMatch));
        assertTrue(emptyResult.isEmpty());
        assertNotSame(noMatch, emptyResult);
        assertEquals(noMatchMask.matches(noMatch), !noMatchMask.filter(noMatch).isEmpty());
        assertEquals(mask.matches(digest), !mask.filter(digest).isEmpty());
        assertThrows(InformationModelException.class, () -> mask.matches(null));
        assertThrows(InformationModelException.class, () -> mask.filter(null));
    }

    @Test
    void universalAndExplicitPairSelectionPreserveRolesAndIgnoreReceiverCriteria() {
        InformationUnitDigest digest = InformationUnitDigest.of(List.of(LAB_POSITIVE, IMAGE_POSITIVE));
        DigestMaskCriterion universal = DigestMaskCriterion.of(TopicMask.all(), TopicMask.all());
        InformationUnitDigestMask all = InformationUnitDigestMask.of(Map.of("all", universal));
        InformationUnitDigest allSelected = all.filter(digest);
        InformationUnitDigest emptyDigest = InformationUnitDigest.empty();
        InformationUnitDigest emptySelected = all.filter(emptyDigest);
        InformationUnitDigestMask opposingReceiver = InformationUnitDigestMask.of(Map.of("opposing",
                criterion("Kind=Imaging", "Finding=Negative")));
        InformationUnitDigest explicitPair = opposingReceiver.filter(
                digest, exact("Kind=Laboratory"), TopicMask.all());
        Map<String, Map<String, String>> readable = InformationUnitDigestMask.of(Map.of("readable",
                DigestMaskCriterion.of(TopicMask.all(), TopicMask.fromCanonicalExpression("Finding=*", true))))
                .toReadableMap();

        assertTrue(all.matches(digest));
        assertEquals(digest, allSelected);
        assertNotSame(digest, allSelected);
        assertFalse(all.matches(InformationUnitDigest.empty()));
        assertTrue(emptySelected.isEmpty());
        assertNotSame(emptyDigest, emptySelected);
        InformationUnitDigest qualifierUniversal = InformationUnitDigestMask.of(Map.of("qualifierUniversal",
                DigestMaskCriterion.of(TopicMask.all(), exact("Finding=Positive")))).filter(digest);
        InformationUnitDigest valueUniversal = InformationUnitDigestMask.of(Map.of("valueUniversal",
                DigestMaskCriterion.of(exact("Kind=Laboratory"), TopicMask.all()))).filter(digest);
        assertEquals(2, qualifierUniversal.getEntries().size());
        assertEquals(1, valueUniversal.getEntries().size());
        assertEquals(LAB_POSITIVE, valueUniversal.getEntry(LAB_QUALIFIER).orElseThrow());
        assertEquals(1, explicitPair.getEntries().size());
        assertEquals(LAB_POSITIVE, explicitPair.getEntry(LAB_QUALIFIER).orElseThrow());
        assertTrue(opposingReceiver.filter(digest).isEmpty());
        assertEquals("universal", readable.get("readable").get("qualifier"));
        assertTrue(readable.get("readable").get("value").contains("includeContainedElements=true"));
        assertThrows(UnsupportedOperationException.class, () -> readable.clear());
        assertThrows(UnsupportedOperationException.class, () -> readable.get("readable").clear());
        assertTrue(all.toString().contains("redacted"));
        assertThrows(InformationModelException.class, () -> all.filter(digest, null, TopicMask.all()));

        TopicMask contained = TopicMask.fromCanonicalExpression("Finding=*", true);
        TopicMask notContained = TopicMask.fromCanonicalExpression("Finding=*", false);
        InformationUnitDigestMask containmentModes = InformationUnitDigestMask.of(Map.of(
                "contained", DigestMaskCriterion.of(TopicMask.all(), contained),
                "exact", DigestMaskCriterion.of(TopicMask.all(), notContained),
                "versioned", DigestMaskCriterion.of(exact("Kind:2=Laboratory"), TopicMask.all())));
        Map<String, Map<String, String>> containmentReadable = containmentModes.toReadableMap();
        assertNotEquals(contained, notContained);
        assertTrue(containmentReadable.get("contained").get("value").contains("includeContainedElements=true"));
        assertTrue(containmentReadable.get("exact").get("value").contains("includeContainedElements=false"));
        assertTrue(containmentReadable.get("versioned").get("qualifier").contains("Kind:2=Laboratory"));
        assertFalse(containmentModes.toString().contains("versioned"));
        assertFalse(containmentModes.toString().contains("Kind:2=Laboratory"));
    }

    @Test
    void updatesUseUpsertDefaultsStrictPreconditionsAndAtomicBatches() {
        DigestMaskCriterion positive = criterion("Kind=Laboratory", "Finding=Positive");
        DigestMaskCriterion negative = criterion("Kind=Laboratory", "Finding=Negative");
        InformationUnitDigestMask empty = InformationUnitDigestMask.empty();
        InformationUnitDigestMask first = empty.add("lab", positive);

        assertSame(empty, empty.add(Map.of()));
        assertSame(first, first.add("lab", positive));
        assertSame(first, first.replace("lab", positive));
        assertSame(first, first.remove("missing"));
        assertSame(first, first.remove(Set.of()));
        assertThrows(InformationModelException.class, () -> first.add("lab", positive, false));
        assertThrows(InformationModelException.class, () -> empty.replace("lab", positive, true));
        assertEquals(negative, first.add("lab", negative).getCriterion("lab").orElseThrow());
        assertEquals(negative, first.replace("lab", negative, true).getCriterion("lab").orElseThrow());
        assertTrue(first.remove("lab").isEmpty());
        assertTrue(empty.replace("inserted", positive).getCriterion("inserted").isPresent());
        assertTrue(empty.add("one", positive).replace("one", negative).remove("one").isEmpty());

        Map<String, DigestMaskCriterion> invalidAfterValid = new LinkedHashMap<>();
        invalidAfterValid.put("another", negative);
        invalidAfterValid.put(" ", positive);
        assertThrows(InformationModelException.class, () -> first.add(invalidAfterValid));
        assertEquals(Map.of("lab", positive), first.getCriteria());
        Map<String, DigestMaskCriterion> referenceKeys = new IdentityHashMap<>();
        referenceKeys.put(new String("same"), positive);
        referenceKeys.put(new String("same"), negative);
        assertThrows(InformationModelException.class, () -> first.add(referenceKeys));
        assertThrows(InformationModelException.class, () -> first.replace(referenceKeys));
        assertEquals(Map.of("lab", positive), first.getCriteria());
        assertThrows(InformationModelException.class, () -> first.replace((Map<String,
                DigestMaskCriterion>) null));
        assertThrows(InformationModelException.class, () -> first.remove(Set.of("lab", "")));
        assertEquals(Map.of("lab", positive), first.getCriteria());
        assertNotSame(first, first.add(Map.of("lab", negative, "other", positive)));
        assertEquals(2, first.replace(Map.of("another", negative)).getCriteria().size());
    }

    @Test
    void collectionConstructionAllowsDifferentNamesToShareOneCriterion() {
        DigestMaskCriterion criterion = criterion("Kind=Laboratory", "Finding=Positive");
        List<Map.Entry<String, DigestMaskCriterion>> entries = new ArrayList<>(List.of(
                Map.entry("first", criterion), Map.entry("second", criterion)));
        InformationUnitDigestMask mask = InformationUnitDigestMask.of(entries);
        entries.clear();

        assertEquals(2, mask.getCriteria().size());
        assertEquals(criterion, mask.getCriterion("first").orElseThrow());
        assertEquals(criterion, mask.getCriterion("second").orElseThrow());
        assertEquals(mask.toReadableMap().get("first"), mask.toReadableMap().get("second"));
        assertThrows(UnsupportedOperationException.class, () -> mask.toReadableMap().clear());
        assertEquals(mask.hashCode(), InformationUnitDigestMask.of(Map.of(
                "second", criterion, "first", criterion)).hashCode());
    }

    private static DigestMaskCriterion criterion(String qualifierExpression, String valueExpression) {
        return DigestMaskCriterion.of(exact(qualifierExpression), exact(valueExpression));
    }

    private static TopicMask exact(String expression) {
        return expression.equals("*") ? TopicMask.fromCanonicalExpression("*=*", false)
                : TopicMask.fromCanonicalExpression(expression, false);
    }
}