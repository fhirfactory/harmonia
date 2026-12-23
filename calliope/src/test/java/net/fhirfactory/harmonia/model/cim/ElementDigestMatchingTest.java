/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.DigestEntry;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.DigestMaskCriterion;
import net.fhirfactory.harmonia.model.core.information.entity.factory.InformationVocabulary;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import org.junit.jupiter.api.Test;

class ElementDigestMatchingTest {
    @Test
    void qualifierAndStructureMasksSelectMatchingEntriesInSequenceOrder() {
        ElementDigestEntry first = new ElementDigestEntry(10, qualifier("A"), structure("Json", null), "first");
        ElementDigestEntry second = new ElementDigestEntry(30, qualifier("B"), structure("FHIR-Date", "v1"), "second");
        ElementDigest digest = ElementDigest.of(second, first);

        assertEquals(List.of(first), digest.select(mask("Qualifier=A"), TopicMask.all()));
        assertEquals(List.of(second), digest.select(TopicMask.all(), structureMask("FHIR-Date", "v1")));
        assertEquals(List.of(first, second), digest.select(TopicMask.all(), TopicMask.all()));
    }

    @Test
    void qualifierAndStructureMustMatchTheSameOccurrence() {
        ElementDigest digest = ElementDigest.of(
                new ElementDigestEntry(2, qualifier("A"), structure("Json", null), "payload-a"),
                new ElementDigestEntry(7, qualifier("B"), structure("FHIR-Date", "v1"), "payload-b"));

        assertTrue(digest.select(mask("Qualifier=A"), structureMask("FHIR-Date", "v1")).isEmpty());
        assertFalse(digest.entries().get(0).matches(mask("Qualifier=A"), structureMask("FHIR-Date", "v1")));
    }

    @Test
    void masksRemainVersionSensitiveEvenThoughTopicPathEqualityIgnoresVersions() {
        Topic structureV1 = structure("FHIR-Date", "v1");
        Topic structureV2 = structure("FHIR-Date", "v2");
        TopicMask versionOne = structureMask("FHIR-Date", "v1");
        ElementDigest digest = ElementDigest.of(
                new ElementDigestEntry(10, qualifier("Date"), structureV1, "2026-12-14"),
                new ElementDigestEntry(20, qualifier("Date"), structureV2, "2026-12-14"));

        assertEquals(structureV1, structureV2);
        assertEquals(digest.entries().get(0), new ElementDigestEntry(10, qualifier("Date"), structureV2,
                "2026-12-14"));
        assertEquals(List.of(digest.entries().get(0)), digest.select(TopicMask.all(), versionOne));
        assertFalse(versionOne.matches(structureV2));
    }

    @Test
    void existingInformationUnitMaskPairingStillUsesItsExistingTopicContract() {
        DigestEntry iuEntry = DigestEntry.of(
                Topic.fromCanonicalName("Kind=Laboratory"),
                Topic.fromCanonicalName("Finding=Positive"));
        DigestMaskCriterion iuCriterion = DigestMaskCriterion.of(
                mask("Kind=Laboratory"), mask("Finding=Positive"));

        assertTrue(iuCriterion.matches(iuEntry));
        assertFalse(DigestMaskCriterion.of(mask("Kind=Imaging"), mask("Finding=Positive")).matches(iuEntry));
    }

    private static Topic qualifier(String value) {
        return Topic.builder().addEntry("Qualifier", value).build();
    }

    private static Topic structure(String value, String version) {
        // These are illustrative test bindings, not governed production identifiers.
        return InformationVocabulary.governingStandard("Test", "IllustrativeFixture", value, version);
    }

    private static TopicMask mask(String expression) {
        return TopicMask.fromCanonicalExpression(expression, false);
    }

    private static TopicMask structureMask(String value, String version) {
        String expression = "Domain=Test.Owner=IllustrativeFixture.Standard:" + version + "=" + value;
        return mask(expression);
    }
}