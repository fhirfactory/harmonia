/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.DigestEntry;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitDigest;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationUnitDigestEntryNames;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import org.junit.jupiter.api.Test;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
/** Verifies immutable version-qualified Digest entries, construction, lookup, selection and updates. */
class InformationUnitDigestTest {
    private static final Topic INGRESS_KEY = Topic.fromCanonicalNameWithVersion(
            "System=Harmonia.Scope=Ingress.DigestEntry:1=Interface");
    private static final Topic INGRESS_KEY_V2 = Topic.fromCanonicalNameWithVersion(
            "System=Harmonia.Scope=Ingress.DigestEntry:2=Interface");
    private static final Topic ADAPTER = Topic.fromCanonicalNameWithVersion(
            "System=Harmonia.Component:3=MLLPReceiver");
    private static final Topic ADAPTER_V2 = Topic.fromCanonicalNameWithVersion(
            "System=Harmonia.Component:4=MLLPReceiver");
    private static final Topic OTHER_QUALIFIER = Topic.fromCanonicalName("System=Harmonia.Scope=Other");
    private static final Topic OTHER_VALUE = Topic.fromCanonicalName("System=Harmonia.Component=Other");

    @Test
    void constructionIsDefensiveAndRetainsMultipleQualifierVersions() {
        List<DigestEntry> supplied = new ArrayList<>(List.of(
                DigestEntry.of(INGRESS_KEY, ADAPTER), DigestEntry.of(INGRESS_KEY_V2, ADAPTER_V2)));
        InformationUnitDigest digest = InformationUnitDigest.of(supplied);
        supplied.clear();

        assertEquals(2, digest.getEntries().size());
        assertEquals(ADAPTER, digest.getValue(INGRESS_KEY).orElseThrow());
        assertEquals(ADAPTER_V2, digest.getValue(INGRESS_KEY_V2).orElseThrow());
        assertEquals(ADAPTER_V2.getCanonicalNameWithVersion(), digest.getValue(INGRESS_KEY_V2).orElseThrow()
                .getCanonicalNameWithVersion());
        assertEquals(INGRESS_KEY.getCanonicalNameWithVersion(), digest.getEntries().get(
                INGRESS_KEY.getCanonicalNameWithVersion()).qualifier().getCanonicalNameWithVersion());
        assertThrows(UnsupportedOperationException.class, () -> digest.getEntries().clear());
        assertThrows(UnsupportedOperationException.class, () -> digest.toReadableMap().clear());
    }

    @Test
    void duplicateExactQualifiersAndNullConstructionInputsAreRejected() {
        DigestEntry first = DigestEntry.of(INGRESS_KEY, ADAPTER);
        DigestEntry duplicate = DigestEntry.of(INGRESS_KEY, ADAPTER_V2);
        InformationModelException duplicateFailure = assertThrows(InformationModelException.class,
                () -> InformationUnitDigest.of(List.of(first, duplicate)));

        assertEquals(InformationFailureCategory.INCONSISTENT_INPUT, duplicateFailure.getCategory());
        assertThrows(InformationModelException.class, () -> InformationUnitDigest.of(null));
        List<DigestEntry> invalid = new ArrayList<>();
        invalid.add(first);
        invalid.add(null);
        assertThrows(InformationModelException.class, () -> InformationUnitDigest.of(invalid));
        assertThrows(InformationModelException.class, () -> DigestEntry.of(null, ADAPTER));
        assertThrows(InformationModelException.class, () -> DigestEntry.of(INGRESS_KEY, null));
    }

    @Test
    void entryAndDigestEqualityIncludeVersionsButIgnoreEntryOrder() {
        DigestEntry entry = DigestEntry.of(INGRESS_KEY, ADAPTER);
        assertEquals(entry, DigestEntry.of(INGRESS_KEY, ADAPTER));
        assertEquals(entry.hashCode(), DigestEntry.of(INGRESS_KEY, ADAPTER).hashCode());
        assertNotEquals(entry, DigestEntry.of(INGRESS_KEY_V2, ADAPTER));
        assertNotEquals(entry, DigestEntry.of(INGRESS_KEY, ADAPTER_V2));

        InformationUnitDigest left = InformationUnitDigest.of(List.of(entry,
                DigestEntry.of(OTHER_QUALIFIER, OTHER_VALUE)));
        InformationUnitDigest right = InformationUnitDigest.of(List.of(
                DigestEntry.of(OTHER_QUALIFIER, OTHER_VALUE), entry));
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        assertNotEquals(left, InformationUnitDigest.of(List.of(
                DigestEntry.of(INGRESS_KEY_V2, ADAPTER), DigestEntry.of(OTHER_QUALIFIER, OTHER_VALUE))));
    }

    @Test
    void standardBindingAndLookupsAreExactAndVersionSensitive() {
        Topic bound = DigestEntry.standardQualifier(InformationUnitDigestEntryNames.INGRESS_INTERFACE);
        DigestEntry entry = DigestEntry.of(INGRESS_KEY, ADAPTER);
        InformationUnitDigest digest = InformationUnitDigest.of(List.of(entry));

        assertEquals("Harmonia.Ingress.Interface",
                InformationUnitDigestEntryNames.INGRESS_INTERFACE.getName());
        assertEquals("System=Harmonia.Scope=Ingress.DigestEntry:1=Interface",
                InformationUnitDigestEntryNames.INGRESS_INTERFACE.getCanonicalNameWithVersion());
        assertEquals("Harmonia.Ingress.Interface", bound.getName());
        assertEquals(INGRESS_KEY.getCanonicalNameWithVersion(), bound.getCanonicalNameWithVersion());
        assertEquals(entry, digest.getEntry(InformationUnitDigestEntryNames.INGRESS_INTERFACE).orElseThrow());
        assertEquals(ADAPTER, digest.getValue(InformationUnitDigestEntryNames.INGRESS_INTERFACE).orElseThrow());
        assertEquals(ADAPTER.getCanonicalNameWithVersion(),
                digest.getValue(InformationUnitDigestEntryNames.INGRESS_INTERFACE).orElseThrow()
                        .getCanonicalNameWithVersion());
        assertTrue(digest.getEntry(INGRESS_KEY_V2).isEmpty());
        InformationUnitDigest versionTwoOnly = InformationUnitDigest.of(
                List.of(DigestEntry.of(INGRESS_KEY_V2, ADAPTER)));
        assertTrue(versionTwoOnly.getEntry(InformationUnitDigestEntryNames.INGRESS_INTERFACE).isEmpty());
        assertTrue(versionTwoOnly.getValue(InformationUnitDigestEntryNames.INGRESS_INTERFACE).isEmpty());
        assertTrue(digest.getValue(OTHER_QUALIFIER).isEmpty());
        assertTrue(InformationUnitDigest.empty().getEntry(INGRESS_KEY).isEmpty());
        assertThrows(InformationModelException.class, () -> digest.getEntry((Topic) null));
        assertThrows(InformationModelException.class,
                () -> digest.getValue((InformationUnitDigestEntryNames) null));
        assertThrows(InformationModelException.class, () -> DigestEntry.standardQualifier(null));
    }

    @Test
    void topicMasksFilterQualifierAndValueWithoutLosingVersions() {
        DigestEntry ingress = DigestEntry.of(INGRESS_KEY, ADAPTER);
        DigestEntry other = DigestEntry.of(OTHER_QUALIFIER, OTHER_VALUE);
        InformationUnitDigest digest = InformationUnitDigest.of(List.of(ingress, other));
        TopicMask ingressMask = TopicMask.fromCanonicalExpression(
                "System=Harmonia.Scope=Ingress.DigestEntry:1=Interface", false);
        TopicMask adapterMask = TopicMask.fromCanonicalExpression("System=Harmonia.Component:3=MLLPReceiver", false);

        assertEquals(Map.of(INGRESS_KEY.getCanonicalNameWithVersion(), ingress),
                digest.getEntriesByMask(ingressMask));
        assertEquals(Map.of(INGRESS_KEY.getCanonicalNameWithVersion(), ingress),
                digest.getEntriesByValueMask(adapterMask));
        assertTrue(digest.getEntriesByMask(TopicMask.fromCanonicalExpression("Role=Missing", false)).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> digest.getEntriesByMask(ingressMask).clear());
        assertThrows(UnsupportedOperationException.class, () -> digest.getEntriesByValueMask(adapterMask).clear());
        assertThrows(InformationModelException.class, () -> digest.getEntriesByMask(null));
        assertThrows(InformationModelException.class, () -> digest.getEntriesByValueMask(null));
    }

    @Test
    void addRemoveAndBatchEditsAreAtomicAndPreserveNoOpIdentity() {
        DigestEntry original = DigestEntry.of(INGRESS_KEY, ADAPTER);
        DigestEntry replacement = DigestEntry.of(INGRESS_KEY, ADAPTER_V2);
        InformationUnitDigest digest = InformationUnitDigest.of(List.of(original));
        InformationUnitDigest updated = digest.add(replacement);

        assertNotSame(digest, updated);
        assertSame(digest, digest.add(original));
        assertSame(digest, digest.remove(INGRESS_KEY_V2));
        assertEquals(ADAPTER, digest.getValue(INGRESS_KEY).orElseThrow());
        assertEquals(ADAPTER_V2, updated.getValue(INGRESS_KEY).orElseThrow());
        assertEquals(ADAPTER_V2.getCanonicalNameWithVersion(), updated.getValue(INGRESS_KEY).orElseThrow()
                .getCanonicalNameWithVersion());
        assertEquals(2, digest.add(DigestEntry.of(INGRESS_KEY_V2, ADAPTER_V2)).getEntries().size());
        assertTrue(updated.remove(INGRESS_KEY).isEmpty());

        List<DigestEntry> duplicateTargets = new ArrayList<>(List.of(replacement));
        duplicateTargets.add(original);
        assertThrows(InformationModelException.class, () -> digest.edit(duplicateTargets, List.of()));
        assertThrows(InformationModelException.class, () -> digest.edit(List.of(replacement), List.of(INGRESS_KEY)));
        List<DigestEntry> invalidAfterValid = new ArrayList<>();
        invalidAfterValid.add(DigestEntry.of(OTHER_QUALIFIER, OTHER_VALUE));
        invalidAfterValid.add(null);
        assertThrows(InformationModelException.class, () -> digest.edit(invalidAfterValid, List.of()));
        assertSame(digest, digest.edit(List.of(), List.of()));
        assertSame(digest, digest.edit(List.of(original), List.of()));
        assertThrows(InformationModelException.class, () -> digest.edit(null, List.of()));
        assertThrows(InformationModelException.class, () -> digest.remove(null));
    }

    @Test
    void readableValuesAreExplicitWhileDiagnosticsRemainRedacted() {
        Topic sensitiveValue = Topic.fromCanonicalName("Patient=PrivatePatientName");
        DigestEntry entry = DigestEntry.of(INGRESS_KEY, sensitiveValue);
        InformationUnitDigest digest = InformationUnitDigest.of(List.of(entry));

        assertEquals(sensitiveValue.getCanonicalNameWithVersion(),
                digest.toReadableMap().get(INGRESS_KEY.getCanonicalNameWithVersion()));
        assertTrue(entry.toString().contains("redacted"));
        assertTrue(digest.toString().contains("redacted"));
        assertTrue(!entry.toString().contains("PrivatePatientName"));
        assertTrue(!digest.toString().contains("PrivatePatientName"));
    }
}
