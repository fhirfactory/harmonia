/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.fhir;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.ValidationResult;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.hl7.fhir.r5.model.AuditEvent;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Focused R5 fidelity, source-label, exact-byte and independent-conformance tests for Kleio Increment 1. */
class AuditEventMapperTest {
    /** Stable synthetic identity shared by mapper scenarios. */
    private static final UUID IDENTIFIER = UUID.fromString("1f7e3c9b-e223-4bf8-9560-8d51604b9f08");
    /** Original capture instant kept separate from the persistence instant. */
    private static final Instant CAPTURED_AT = Instant.parse("2026-12-19T02:00:00.123456789Z");
    /** Persistence instant used to verify native recorded-time mapping. */
    private static final Instant PERSISTED_AT = Instant.parse("2026-12-19T02:00:02.987654321Z");
    /** Safe non-FHIR media type used for arbitrary binary payload bytes. */
    private static final String MEDIA_TYPE = "application/octet-stream";
    /** Includes invalid UTF-8 bytes to detect text conversion or base64 corruption. */
    private static final byte[] RAW_BYTES = {(byte) 0x41, (byte) 0xC3, (byte) 0xA9, (byte) 0x0A, 0, (byte) 0xFF};
    /** Shared native R5 parser and validator context. */
    private static final FhirContext FHIR_CONTEXT = FhirContext.forR5();

    /** Mapper under test; output is validated independently by the HAPI instance validator. */
    private final AuditEventMapper mapper = new AuditEventMapper();

    @Test
    @DisplayName("KLEIO-CONTEXT-0001.04 maps exact payload and accepted native capture facts")
    void mapsNativeCaptureAndExactPayload() {
        SoftwareComponentInstanceReference detector = component("capture-detector", 7);
        AuditParcel established = parcel(Content.inline(RAW_BYTES), Map.of()).established(PERSISTED_AT, observer());

        FhirAuditEventDocument document = mapper.map(established, detector);
        AuditEvent event = mapper.parseEvent(document.getAuditEventJson());

        assertEquals(IDENTIFIER.toString(), event.getIdElement().getIdPart());
        assertFalse(event.hasAction(), "the source assertion contains no subject action");
        assertCaptureCoding(event.getCode().getCodingFirstRep());
        assertEquals(CAPTURED_AT.toString(), event.getOccurredDateTimeType().primitiveValue());
        assertEquals(PERSISTED_AT.toString(), event.getRecordedElement().primitiveValue());
        assertDeviceReference(origin(), event.getAgentFirstRep().getWho());
        assertDeviceReference(detector, event.getSource().getObserver());
        assertFalse(event.hasPatient());
        assertFalse(event.hasEncounter());
        assertFalse(event.hasOutcome());
        assertEquals(1, event.getEntity().size());
        assertEquals(1, event.getEntityFirstRep().getDetail().size());
        assertEquals("urn:harmonia:calliope:audit-evidence",
                event.getEntityFirstRep().getDetailFirstRep().getType().getCodingFirstRep().getSystem());
        assertEquals("000.001", event.getEntityFirstRep().getDetailFirstRep().getType()
                .getCodingFirstRep().getVersion());
        assertEquals("CapturedContent", event.getEntityFirstRep().getDetailFirstRep().getType()
                .getCodingFirstRep().getCode());
        assertArrayEquals(RAW_BYTES, ((Base64BinaryType) event.getEntityFirstRep().getDetailFirstRep().getValue())
                .getValue());
        assertEquals(1, event.getMeta().getSecurity().size());
        assertEquals("AuditCompartment", event.getMeta().getSecurityFirstRep().getCode());
        assertTrue(document.getSourceSecurityLabelJson().isEmpty());
        assertValidR5(event);
        mapper.verify(document.getAuditEventJson(), established, detector);

        event.getEntityFirstRep().getDetailFirstRep().setType(null);
        String missingType = FHIR_CONTEXT.newJsonParser().encodeResourceToString(event);
        assertThrows(IllegalArgumentException.class, () -> mapper.verify(missingType, established, detector));
    }

    @Test
    @DisplayName("KLEIO-CONTEXT-0001.04 keeps source labels on their entity, separate from parcel compartments")
    void preservesSourceSecurityMarkingsIndependently() {
        Coding sourceLabel = new Coding().setSystem("urn:source:security").setVersion("7")
                .setCode("restricted").setDisplay("Source restricted");
        sourceLabel.addExtension("urn:test:source:handling", new CodeType("local-only"));
        Patient source = new Patient();
        source.getMeta().addSecurity(sourceLabel.copy());
        byte[] sourceBytes = FHIR_CONTEXT.newJsonParser().encodeResourceToString(source)
                .getBytes(StandardCharsets.UTF_8);
        ContentMetadata fhirContentMetadata = contentMetadata("application/fhir+json");
        AuditParcelContent information = AuditParcelContent.of(container(), fhirContentMetadata,
                Content.inline(sourceBytes), AuditParcelContent.checksum(sourceBytes));
        SecurityMetadata parcelSecurity = SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic(),
                AuditParcel.assuranceCompartmentTopic()));
        AuditParcel established = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), classification(),
                parcelSecurity, information).established(PERSISTED_AT, observer());

        FhirAuditEventDocument document = mapper.map(established, component("capture-detector", 7));
        AuditEvent event = mapper.parseEvent(document.getAuditEventJson());

        assertEquals(2, event.getMeta().getSecurity().size());
        assertEquals("AuditCompartment", event.getMeta().getSecurity().get(0).getCode());
        assertEquals("AssuranceCompartment", event.getMeta().getSecurity().get(1).getCode());
        assertEquals(1, event.getEntityFirstRep().getSecurityLabel().size());
        assertEquals(sourceLabel.getSystem(), event.getEntityFirstRep().getSecurityLabelFirstRep()
                .getCodingFirstRep().getSystem());
        assertEquals(sourceLabel.getVersion(), event.getEntityFirstRep().getSecurityLabelFirstRep()
                .getCodingFirstRep().getVersion());
        assertEquals(sourceLabel.getCode(), event.getEntityFirstRep().getSecurityLabelFirstRep()
                .getCodingFirstRep().getCode());
        assertEquals("urn:test:source:handling", event.getEntityFirstRep().getSecurityLabelFirstRep()
                .getCodingFirstRep().getExtensionFirstRep().getUrl());
        assertEquals("local-only", event.getEntityFirstRep().getSecurityLabelFirstRep()
                .getCodingFirstRep().getExtensionFirstRep().getValue().primitiveValue());
        assertEquals(1, document.getSourceSecurityLabelJson().size());
        assertValidR5(event);
    }

    @Test
    @DisplayName("Supplemental assertion-equality regression excludes establishment facts")
    void assertionIdentityExcludesRouteAndPersistenceFacts() {
        Map<Integer, SoftwareComponentInstanceReference> firstRoute = Map.of(2, origin());
        Map<Integer, SoftwareComponentInstanceReference> secondRoute = Map.of(2, origin());
        AuditParcel first = parcel(Content.inline(RAW_BYTES), firstRoute).established(PERSISTED_AT, observer());
        SoftwareComponentInstanceReference anotherObserver = component("other-kleio", 6);
        AuditParcel second = parcel(Content.inline(RAW_BYTES), secondRoute)
                .established(PERSISTED_AT.plusSeconds(5), anotherObserver);

        assertEquals(first.getIdentifier(), second.getIdentifier());
        assertTrue(first.sameAssertion(second));
    }

    @Test
    @DisplayName("KLEIO-CONTEXT-0001.04/.11 requires establishment and keeps detector independent of writer")
    void requiresEstablishmentAndExplicitDetector() {
        AuditParcel captured = parcel(Content.inline(RAW_BYTES), Map.of());
        AuditParcel established = captured.established(PERSISTED_AT, observer());
        SoftwareComponentInstanceReference detector = component("capture-detector", 7);

        assertThrows(IllegalArgumentException.class, () -> mapper.map(captured, detector));
        assertEquals(detector.toCanonicalString(), mapper.parseEvent(mapper.map(established, detector)
                .getAuditEventJson()).getSource().getObserver().getIdentifier().getValue());
    }

    @Test
    @DisplayName("KLEIO-CONTEXT-0001.13 preserves an unverified reference without inventing bytes")
    void referenceCannotBeMistakenForVerifiedContent() {
        URI reference = URI.create("urn:source:protected-content");
        String referenceChecksum = "sha-256:" + "a".repeat(64);
        AuditParcelContent referenceContent = AuditParcelContent.of(container(), contentMetadata(),
                Content.reference(reference), referenceChecksum);
        AuditParcel established = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), classification(),
                parcelSecurity(), referenceContent).established(PERSISTED_AT, observer());

        assertEquals(referenceChecksum, established.getInformation().getAuditChecksum());
        assertThrows(IllegalArgumentException.class,
                () -> mapper.map(established, component("capture-detector", 7)));
    }

    @Test
    @DisplayName("KLEIO-MODEL-0001.01 preserves absence of optional classification")
    void classificationIsNotInventedWhenAbsent() {
        AuditParcel captured = AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), Map.of(), null,
                parcelSecurity(), AuditParcelContent.of(container(), contentMetadata(), Content.inline(RAW_BYTES),
                        AuditParcelContent.checksum(RAW_BYTES)));

        assertTrue(captured.getClassification().isEmpty());
    }

    /** Creates a captured parcel with required Audit marking and exact content checksum for mapper scenarios. */
    private static AuditParcel parcel(Content content, Map<Integer, SoftwareComponentInstanceReference> routing) {
        return AuditParcel.captured(IDENTIFIER, CAPTURED_AT, origin(), routing, classification(),
                parcelSecurity(), AuditParcelContent.of(container(), contentMetadata(), content,
                        AuditParcelContent.checksum(RAW_BYTES)));
    }

    /** Supplies the minimum accepted compartment set for synthetic source parcels. */
    private static SecurityMetadata parcelSecurity() {
        return SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic()));
    }

    /** Verifies the complete versioned native Coding rather than a code-only match. */
    private static void assertCaptureCoding(Coding coding) {
        assertEquals("urn:harmonia:calliope:audit-evidence", coding.getSystem());
        assertEquals("000.001", coding.getVersion());
        assertEquals("Capture", coding.getCode());
        assertEquals("Point-in-time capture", coding.getDisplay());
    }

    /** Checks that attribution is represented as a logical FHIR Device with the complete component identity. */
    private static void assertDeviceReference(SoftwareComponentInstanceReference component,
                                              org.hl7.fhir.r5.model.Reference reference) {
        assertEquals("http://hl7.org/fhir/StructureDefinition/Device", reference.getType());
        assertEquals(component.toCanonicalString(), reference.getIdentifier().getValue());
    }

    /** Runs the independent R5 instance validator over the emitted resource, including codings and payload detail. */
    private static void assertValidR5(AuditEvent event) {
        ValidationSupportChain support = new ValidationSupportChain(
                new DefaultProfileValidationSupport(FHIR_CONTEXT),
                new InMemoryTerminologyServerValidationSupport(FHIR_CONTEXT),
                new CommonCodeSystemsTerminologyService(FHIR_CONTEXT));
        FhirValidator validator = FHIR_CONTEXT.newValidator();
        validator.registerValidatorModule(new FhirInstanceValidator(support));
        ValidationResult result = validator.validateWithResult(event);
        assertTrue(result.isSuccessful(), () -> result.getMessages().toString());
    }

    /** Supplies a fixed complete classification Topic so mapper tests do not depend on host vocabulary state. */
    private static Topic classification() {
        return Topic.builder().addEntry("Domain", "Test").addEntry("Classification", "Capture", "1").build();
    }

    /** Supplies non-sensitive octet-stream container metadata. */
    private static ContainerMetadata container() {
        Topic topic = Topic.builder().addEntry("Domain", "Test").addEntry("Container", "Raw").build();
        return ContainerMetadata.of(topic, topic, MEDIA_TYPE);
    }

    /** Supplies the default raw-binary metadata used for exact-octet scenarios. */
    private static ContentMetadata contentMetadata() {
        return contentMetadata(MEDIA_TYPE);
    }

    /** Creates content metadata with a caller-selected media type for source-resource security tests. */
    private static ContentMetadata contentMetadata(String mediaType) {
        Topic topic = Topic.builder().addEntry("Domain", "Test").addEntry("Content", "Raw").build();
        return ContentMetadata.of(topic, topic, mediaType, ContentDetail.empty());
    }

    /** Returns the stable synthetic origin identity. */
    private static SoftwareComponentInstanceReference origin() {
        return component("capture-origin", 1);
    }

    /** Returns the final writer identity, intentionally distinct from the detector supplied to the mapper. */
    private static SoftwareComponentInstanceReference observer() {
        return component("kleio-central", 5);
    }

    /** Creates deterministic synthetic component identity for role-separation assertions. */
    private static SoftwareComponentInstanceReference component(String name, int id) {
        Topic topic = Topic.builder().addEntry("System", "Harmonia").addEntry("Component", name).build();
        return new SoftwareComponentInstanceReference("Harmonia", topic,
                UUID.nameUUIDFromBytes((name + id).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }

    /** Verify the native R5 structure independently for both historical evidence alternatives. */
    @Test
    void historicalReferencesPreserveNativeVersionOrImmutableIdentifierWithoutPayload() {
        var established = parcel(Content.inline(RAW_BYTES), Map.of()).established(PERSISTED_AT, observer());
        for (var text : List.of("https://history.example.org/Binary/1/_history/7",
                "urn:uuid:5b81afe4-8964-41f5-a8aa-28fc4c2a0011")) {
            var document = mapper.project(established, observer(), java.net.URI.create(text));
            var event = mapper.parseEvent(document.getAuditEventJson());
            assertValidR5(event);
            assertCaptureCoding(event.getCode().getCodingFirstRep());
            assertFalse(event.getEntityFirstRep().hasDetail());
            var what = event.getEntityFirstRep().getWhat();
            assertEquals(text, text.startsWith("urn") ? what.getIdentifier().getValue() : what.getReference());
        }
    }
}
