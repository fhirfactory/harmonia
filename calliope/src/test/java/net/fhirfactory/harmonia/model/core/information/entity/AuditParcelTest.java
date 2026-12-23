/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Focused Calliope audit parcel value tests for KLEIO-MODEL-0001. */
class AuditParcelTest {
    private static final UUID IDENTIFIER = UUID.fromString("b5a9a870-b490-4fc6-9cd4-e334bf90b9e8");
    private static final Instant CAPTURED_AT = Instant.parse("2026-12-19T02:00:00Z");
    private static final Instant PERSISTED_AT = Instant.parse("2026-12-19T02:00:02Z");

    @Test
    @DisplayName("KLEIO-MODEL-0001.01 and .03 preserve capture identity and reject a missing time")
    void capturedParcelRequiresItsOriginalFacts() {
        AuditParcel parcel = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), null,
                parcelSecurity(), content());

        assertEquals(IDENTIFIER, parcel.getIdentifier());
        assertEquals(CAPTURED_AT, parcel.getTimeCaptured());
        assertTrue(parcel.getTimePersisted().isEmpty());
        assertTrue(parcel.getRouting().isEmpty());
        assertTrue(parcel.getClassification().isEmpty());
        assertTrue(parcel.getSecurityMetadata().getRequirements().contains(AuditParcel.auditCompartmentTopic()));
        assertThrows(InformationModelException.class, () -> AuditParcel.captured(
                IDENTIFIER, null, origin(), Map.of(), classification(), parcelSecurity(), content()));
        assertThrows(InformationModelException.class, () -> AuditParcel.captured(
                IDENTIFIER, CAPTURED_AT, origin(), Map.of(), classification(), SecurityMetadata.none(), content()));
    }

    @Test
    @DisplayName("KLEIO-MODEL-0001.02/.04/.11 rejects missing identity, origin instance and information")
    void capturedParcelRejectsIncompleteRequiredConstituents() {
        assertThrows(InformationModelException.class, () -> AuditParcel.captured(
                null, CAPTURED_AT, origin(), Map.of(), classification(), parcelSecurity(), content()));
        Topic componentTopic = Topic.builder().addEntry("System", "Harmonia")
                .addEntry("Component", "capture-origin", "000.001").build();
        assertThrows(InformationModelException.class, () -> new SoftwareComponentInstanceReference(
                "Harmonia", componentTopic, null));
        assertThrows(InformationModelException.class, () -> AuditParcel.captured(
                IDENTIFIER, CAPTURED_AT, origin(), Map.of(), classification(), parcelSecurity(), null));
    }

    @Test
    @DisplayName("KLEIO-CONTEXT-0001.01/.02 requires exact Audit membership and copies security requirements")
    void securityRequirementsAreExactImmutableAndPartOfAssertionIdentity() {
        Topic assurance = AuditParcel.assuranceCompartmentTopic();
        Set<Topic> supplied = new HashSet<>(List.of(AuditParcel.auditCompartmentTopic(), assurance));
        SecurityMetadata security = SecurityMetadata.of(supplied);
        AuditParcel parcel = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), classification(),
                security, content());
        int initialHash = parcel.hashCode();
        supplied.clear();

        AuditParcel equivalent = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), classification(),
                SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic(), assurance)), content());
        AuditParcel auditOnly = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), classification(),
                parcelSecurity(), content());

        assertEquals(2, parcel.getSecurityMetadata().getRequirements().size());
        assertEquals(initialHash, parcel.hashCode());
        assertEquals(parcel, equivalent);
        assertTrue(parcel.sameAssertion(equivalent));
        assertTrue(new HashSet<>(List.of(parcel, equivalent)).size() == 1);
        assertFalse(parcel.sameAssertion(auditOnly));
        assertThrows(InformationModelException.class, () -> AuditParcel.captured(IDENTIFIER, CAPTURED_AT,
                origin(), Map.of(), classification(), SecurityMetadata.of(List.of(wrongVersionAuditTopic())), content()));
    }

    @Test
    @DisplayName("Empty inline Content remains an exact immutable model value")
    void emptyInlineContentIsNotRewrittenOrRejected() {
        var representation = InformationFixtures.representation();
        byte[] emptyBytes = new byte[0];
        AuditParcelContent information = AuditParcelContent.of(representation.getContainerMetadata(),
                representation.getContentMetadata(), Content.inline(emptyBytes),
                AuditParcelContent.checksum(emptyBytes));

        assertEquals(0, information.getContent().getData().orElseThrow().length);
        assertEquals(OptionalInt.of(0), information.getContent().getInlineByteLength());
        assertEquals(AuditParcelContent.checksum(emptyBytes), information.getAuditChecksum());
        assertTrue(Content.reference(URI.create("urn:test:content")).getInlineByteLength().isEmpty());
    }

    @Test
    @DisplayName("KLEIO-MODEL-0001.05 orders route hops by numeric sequence")
    void routingIsCopiedAndNumericallyOrdered() {
        SoftwareComponentInstanceReference first = reference("route-1", 1);
        SoftwareComponentInstanceReference middle = reference("route-2", 2);
        Map<Integer, SoftwareComponentInstanceReference> supplied = new LinkedHashMap<>();
        supplied.put(10, first);
        supplied.put(2, first);
        supplied.put(7, middle);

        AuditParcel parcel = parcel(supplied);
        supplied.clear();

        assertEquals(List.of(first, middle, first), List.copyOf(parcel.getRouting().values()));
        assertThrows(UnsupportedOperationException.class, () -> parcel.getRouting().clear());
    }

    @Test
    @DisplayName("Supplemental model regression: establishment leaves the submitted value unchanged")
    void establishmentAddsTheKleioHopAndPersistenceTimeImmutably() {
        AuditParcel submitted = parcel(Map.of(4, reference("earlier", 4)));
        SoftwareComponentInstanceReference kleio = reference("kleio-central", 5);

        AuditParcel established = submitted.established(PERSISTED_AT, kleio);

        assertTrue(submitted.getTimePersisted().isEmpty());
        assertEquals(PERSISTED_AT, established.getTimePersisted().orElseThrow());
        assertEquals(kleio, established.getRouting().get(5));
        assertTrue(submitted.sameAssertion(established));
        assertNotEquals(submitted, established);
        assertThrows(InformationModelException.class, () -> established.established(PERSISTED_AT, kleio));
    }

    @Test
    @DisplayName("KLEIO-MODEL-0001.14 and .15 retain classification versions and complete assertion identity")
    void assertionEqualityIncludesVersionedClassificationAndContent() {
        Topic firstClassification = Topic.builder().addEntry("Domain", "Test")
                .addEntry("Classification", "Audit", "1").build();
        Topic secondClassification = Topic.builder().addEntry("Domain", "Test")
                .addEntry("Classification", "Audit", "2").build();
        AuditParcel first = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), firstClassification,
                parcelSecurity(), content());
        AuditParcel second = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), secondClassification,
                parcelSecurity(), content());

        assertFalse(first.sameAssertion(second));
        assertNotEquals(first, second);
    }

    @Test
    @DisplayName("KLEIO-MODEL-0001.09 retains component Topic versions in assertion identity")
    void componentTopicVersionIsPartOfOriginIdentity() {
        SoftwareComponentInstanceReference versionOne = referenceWithVersion("origin", 0, "000.001");
        SoftwareComponentInstanceReference versionTwo = referenceWithVersion("origin", 0, "000.002");
        AuditParcel first = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, versionOne, Map.of(), classification(),
                parcelSecurity(), content());
        AuditParcel second = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, versionTwo, Map.of(), classification(),
                parcelSecurity(), content());

        assertNotEquals(first.getOrigin(), second.getOrigin());
        assertFalse(first.sameAssertion(second));
    }

    private static AuditParcel parcel(Map<Integer, SoftwareComponentInstanceReference> routing) {
        return AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), routing, classification(),
                parcelSecurity(), content());
    }

    private static SecurityMetadata parcelSecurity() {
        return SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic()));
    }

    private static Topic wrongVersionAuditTopic() {
        return Topic.builder().addEntry("Domain", "Health").addEntry("Owner", "Harmonia")
                .addEntry("Standard", "Calliope", "000.002")
                .addEntry("Information", "Compartment", "000.001")
                .addEntry("SecurityRequirement", "AuditCompartment", "000.001").build();
    }

    private static Topic classification() {
        return Topic.builder().addEntry("Domain", "Test").addEntry("Classification", "Capture", "1").build();
    }

    private static AuditParcelContent content() {
        var representation = InformationFixtures.representation();
        byte[] bytes = representation.getContent().getData().orElseThrow();
        return AuditParcelContent.of(representation.getContainerMetadata(), representation.getContentMetadata(),
                Content.inline(bytes), AuditParcelContent.checksum(bytes));
    }

    private static SoftwareComponentInstanceReference origin() {
        return reference("origin", 0);
    }

    private static SoftwareComponentInstanceReference reference(String name, int id) {
        return referenceWithVersion(name, id, "000.001");
    }

    private static SoftwareComponentInstanceReference referenceWithVersion(String name, int id, String version) {
        Topic concept = Topic.builder().addEntry("System", "Harmonia")
                .addEntry("Component", name, version).build();
        return new SoftwareComponentInstanceReference("Harmonia", concept,
                UUID.nameUUIDFromBytes((name + id).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
}