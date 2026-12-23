/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.fhir;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import ca.uhn.fhir.context.FhirContext;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.hl7.fhir.r5.model.AuditEvent;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.Identifier;
import org.hl7.fhir.r5.model.InstantType;
import org.hl7.fhir.r5.model.Parameters;
import org.hl7.fhir.r5.model.Reference;
import org.hl7.fhir.r5.model.Resource;

/**
 * Maps an established AuditParcel to its native FHIR R5 AuditEvent projection.
 *
 * <p>The event attests to capture, not to an action on the captured subject. The origin is the authenticated
 * participating software instance; the caller supplies the detector independently of routing and the final Kleio
 * hop. Capture and persistence instants retain their distinct meanings. Whole-parcel compartments and original
 * source-entity security labels are projected separately.</p>
 *
 * <p>Inline content is emitted as exact {@code valueBase64Binary} bytes in one {@code CapturedContent} detail.
 * The mapped JSON is a transient native representation; persistence stores the decoded bytes only in Value.</p>
 */
public final class AuditEventMapper {
    /** Accepted version-qualified CodeSystem for the native capture and captured-content codings. */
    private static final String AUDIT_EVIDENCE_SYSTEM = "urn:harmonia:calliope:audit-evidence";
    /** Accepted CodeSystem for the parcel compartment labels projected to AuditEvent.meta.security. */
    private static final String COMPARTMENTS_SYSTEM = "urn:harmonia:calliope:information-compartments";
    /** Coding version matching the accepted Calliope vocabulary Topics. */
    private static final String CODING_VERSION = "000.001";
    /** Event code describes capture itself; it does not assert an action on the captured subject. */
    private static final String CAPTURE_CODE = "Capture";
    /** Human-readable display paired with the accepted Capture event code. */
    private static final String CAPTURE_DISPLAY = "Point-in-time capture";
    /** Entity detail code used for the sole current captured-payload detail. */
    private static final String CAPTURED_CONTENT_CODE = "CapturedContent";
    /** Human-readable display paired with the accepted CapturedContent detail code. */
    private static final String CAPTURED_CONTENT_DISPLAY = "Exact captured content";
    /** Reused context keeps all parsed and emitted resources on the native FHIR R5 model. */
    private static final FhirContext FHIR_CONTEXT = FhirContext.forR5();

    /** Encode each projected event once. Validate the actual wire representation before disclosure. */
    private final java.util.function.Function<AuditEvent, String> eventEncoder;

    /** Resolve the native R5 types before the writer enters its first transaction budget. */
    public AuditEventMapper() {
        this(AuditEventMapper::encode);
    }

    /** Keep serialization local to the mapper so loss of a required element can be tested before release. */
    AuditEventMapper(java.util.function.Function<AuditEvent, String> eventEncoder) {
        this.eventEncoder = Objects.requireNonNull(eventEncoder);
        FHIR_CONTEXT.getResourceDefinition(AuditEvent.class);
        FHIR_CONTEXT.newJsonParser();
    }

    /**
     * Maps an established parcel, preserving detector attribution independently of its route and final writer.
     *
     * @param parcel established immutable assertion
     * @param detector authenticated software instance that actually detected the capture
     * @return immutable native event snapshot and independently retained source labels
     * @throws IllegalArgumentException when persistence/route facts are absent, content is only an unverified
     *         reference, or a security requirement lacks an approved mapping
     * @throws ca.uhn.fhir.parser.DataFormatException when inline FHIR source bytes are not a valid R5 resource
     * @throws NullPointerException when parcel or detector is absent
     */
    public FhirAuditEventDocument map(AuditParcel parcel,
                                      SoftwareComponentInstanceReference detector) {
        return project(parcel, detector, null);
    }

    /**
     * Project independently resolved and verified bytes as a reference, retaining
     * their source markings without emitting any payload detail. Caller verifies
     * the exact historical target and authorisation before projection.
     */
    public FhirAuditEventDocument project(AuditParcel parcel, SoftwareComponentInstanceReference detector,
                                          java.net.URI historicalTarget) {
        AuditParcel established = Objects.requireNonNull(parcel, "parcel");
        SoftwareComponentInstanceReference actualDetector = Objects.requireNonNull(detector, "detector");
        Instant persistedAt = established.getTimePersisted()
                .orElseThrow(() -> new IllegalArgumentException("An AuditEvent requires a persistence time"));
        if (established.getRouting().isEmpty()) {
            throw new IllegalArgumentException("An established AuditEvent requires its establishing route");
        }
        if (!established.getInformation().getContent().isInline()) {
            throw new IllegalArgumentException("Projection requires verified evidence bytes");
        }
        validateSecurityRequirements(established);
        AuditEvent event = auditEvent(established, actualDetector, persistedAt);
        if (historicalTarget != null) {
            var entity = event.getEntityFirstRep();
            entity.getDetail().clear();
            var reference = new Reference();
            if ("urn".equals(historicalTarget.getScheme())) {
                reference.setIdentifier(new Identifier().setSystem("urn:ietf:rfc:3986")
                        .setValue(historicalTarget.toString()));
            } else {
                reference.setReference(historicalTarget.toString());
            }
            entity.setWhat(reference);
            String json = eventEncoder.apply(event);
            var emitted = parseEvent(json).getEntityFirstRep();
            if (emitted.hasDetail() || !reference.equalsDeep(emitted.getWhat())) {
                throw new IllegalArgumentException("Historical reference was altered during serialization");
            }
            return new FhirAuditEventDocument(established.getIdentifier(), json, sourceSecurityLabelJson(established));
        }
        // HAPI may omit an empty primitive. A Java value alone cannot establish R5 detail.value[x].
        String json = eventEncoder.apply(event);
        AuditEvent emitted = parseEvent(json);
        if (emitted.getEntity().size() != 1 || emitted.getEntityFirstRep().getDetail().size() != 1
                || !new CodeableConcept().addCoding(capturedContentCoding()).equalsDeep(
                        emitted.getEntityFirstRep().getDetailFirstRep().getType())
                || !(emitted.getEntityFirstRep().getDetailFirstRep().getValue() instanceof Base64BinaryType value)
                || value.isEmpty() || !java.util.Arrays.equals(value.getValue(),
                        established.getInformation().getContent().getData().orElseThrow())) {
            throw new IllegalArgumentException("Native captured evidence cannot be represented exactly");
        }
        return new FhirAuditEventDocument(established.getIdentifier(), json,
                sourceSecurityLabelJson(established));
    }

    /**
     * Parses a native R5 AuditEvent without converting it into a Harmonia persistence representation.
     *
     * @param auditEventJson compact or pretty-printed FHIR R5 JSON
     * @return HAPI's native R5 AuditEvent model
     * @throws ca.uhn.fhir.parser.DataFormatException when the JSON is not a valid R5 AuditEvent instance
     */
    public AuditEvent parseEvent(String auditEventJson) {
        return FHIR_CONTEXT.newJsonParser().setParserErrorHandler(new ca.uhn.fhir.parser.StrictErrorHandler())
                .parseResource(AuditEvent.class,
                Objects.requireNonNull(auditEventJson, "auditEventJson"));
    }

    /**
     * Verifies that a native event is the exact projection of its Context, Value and detector attribution.
     *
     * @param auditEventJson native R5 event JSON reconstructed from Context and Value
     * @param parcel established immutable Context with verified payload bytes
     * @param detector independently established capture detector
     * @throws IllegalArgumentException when the native event differs from its authoritative constituents
     *         or its parcel cannot be projected under the current R1 binding
     * @throws ca.uhn.fhir.parser.DataFormatException when input is not a native R5 AuditEvent document
     */
    public void verify(String auditEventJson, AuditParcel parcel, SoftwareComponentInstanceReference detector) {
        String actual = encode(parseEvent(auditEventJson));
        String expected = map(parcel, detector).getAuditEventJson();
        if (!expected.equals(actual)) {
            throw new IllegalArgumentException("Native AuditEvent differs from its authoritative Context and Value");
        }
    }

    /**
     * Constructs the R5 resource from approved source facts, keeping detector, origin and writer roles distinct.
     *
     * @param parcel established assertion with inline bytes and final writer route
     * @param detector independently supplied capture detector; not inferred from the route
     * @param persistedAt database-confirmed persistence time
     * @return complete native AuditEvent projection; payload is represented only as one base64Binary detail
     */
    private static AuditEvent auditEvent(AuditParcel parcel, SoftwareComponentInstanceReference detector,
                                         Instant persistedAt) {
        AuditEvent event = new AuditEvent();
        event.setId(parcel.getIdentifier().toString());
        Coding coding = captureCoding();
        event.setCode(new CodeableConcept().addCoding(coding.copy()));
        event.setOccurred(new DateTimeType(parcel.getTimeCaptured().toString()));
        event.setRecordedElement(new InstantType(persistedAt.toString()));
        event.addAgent().setWho(componentReference(parcel.getOrigin()));
        event.setSource(new AuditEvent.AuditEventSourceComponent().setObserver(componentReference(detector)));
        AuditEvent.AuditEventEntityComponent entity = event.addEntity();
        Content content = parcel.getInformation().getContent();
        entity.addDetail().setType(new CodeableConcept().addCoding(capturedContentCoding()))
                .setValue(new Base64BinaryType(content.getData().orElseThrow()));
        sourceSecurityLabels(parcel).forEach(label -> entity.addSecurityLabel().addCoding(label.copy()));
        if (hasRequirement(parcel.getSecurityMetadata().getRequirements(), AuditParcel.auditCompartmentTopic())) {
            event.getMeta().addSecurity(compartmentCoding("AuditCompartment", "Audit compartment"));
        }
        if (hasRequirement(parcel.getSecurityMetadata().getRequirements(), AuditParcel.assuranceCompartmentTopic())) {
            event.getMeta().addSecurity(compartmentCoding("AssuranceCompartment", "Assurance compartment"));
        }
        return event;
    }

    /** Creates the approved capture event Coding without assigning a subject-action category. */
    private static Coding captureCoding() {
        return new Coding().setSystem(AUDIT_EVIDENCE_SYSTEM).setVersion(CODING_VERSION)
                .setCode(CAPTURE_CODE).setDisplay(CAPTURE_DISPLAY);
    }

    /** Creates the approved native detail Coding for the exact local Value bytes. */
    private static Coding capturedContentCoding() {
        return new Coding().setSystem(AUDIT_EVIDENCE_SYSTEM).setVersion(CODING_VERSION)
                .setCode(CAPTURED_CONTENT_CODE).setDisplay(CAPTURED_CONTENT_DISPLAY);
    }

    /** Creates one accepted parcel compartment Coding for AuditEvent.meta.security. */
    private static Coding compartmentCoding(String code, String display) {
        return new Coding().setSystem(COMPARTMENTS_SYSTEM).setVersion(CODING_VERSION)
                .setCode(code).setDisplay(display);
    }

    /** Compares canonical Topic names including version because Topic equality alone is not version-sensitive. */
    private static boolean isExact(Topic actual, Topic expected) {
        return actual.equals(expected)
                && actual.getCanonicalNameWithVersion().equals(expected.getCanonicalNameWithVersion());
    }

    /** Finds the complete accepted Topic identity in the immutable parcel requirement set. */
    private static boolean hasRequirement(Set<Topic> requirements, Topic expected) {
        return requirements.stream().anyMatch(requirement -> isExact(requirement, expected));
    }

    /** Fails closed instead of silently dropping a requirement without an approved native FHIR coding. */
    private static void validateSecurityRequirements(AuditParcel parcel) {
        for (Topic requirement : parcel.getSecurityMetadata().getRequirements()) {
            if (!isExact(requirement, AuditParcel.auditCompartmentTopic())
                    && !isExact(requirement, AuditParcel.assuranceCompartmentTopic())) {
                throw new IllegalArgumentException("A required parcel security marking has no approved R5 mapping");
            }
        }
    }

    /**
     * Extracts source-resource labels from exact inline FHIR R5 bytes, preserving Coding extensions through copies.
     *
     * @param parcel verified inline source parcel
     * @return ordered original Resource.meta.security Codings, or empty for non-FHIR content without labels
     */
    private static List<Coding> sourceSecurityLabels(AuditParcel parcel) {
        Content content = parcel.getInformation().getContent();
        if (!content.isInline()) {
            return List.of();
        }
        String mediaType = parcel.getInformation().getContentMetadata().getContentMediaType()
                .toLowerCase(java.util.Locale.ROOT);
        int parameterSeparator = mediaType.indexOf(';');
        String baseMediaType = parameterSeparator < 0 ? mediaType : mediaType.substring(0, parameterSeparator).trim();
        if (!"application/fhir+json".equals(baseMediaType) && !"application/fhir+xml".equals(baseMediaType)) {
            return List.of();
        }
        String sourceBytes = new String(content.getData().orElseThrow(), StandardCharsets.UTF_8);
        Resource source = (Resource) ("application/fhir+xml".equals(baseMediaType)
                ? FHIR_CONTEXT.newXmlParser().parseResource(sourceBytes)
                : FHIR_CONTEXT.newJsonParser().parseResource(sourceBytes));
        return source.getMeta().getSecurity().stream().map(Coding::copy).toList();
    }

    /**
     * Serializes each source Coding as a standalone Parameters value so Context rows retain it independently.
     *
     * <p>The Parameters wrapper gives the primitive Coding a valid native R5 JSON envelope. PostgreSQL `json`
     * validates that envelope while preserving the exact text used by the Context fingerprint; JSONB normalization
     * would change that fingerprint representation.</p>
     *
     * @param parcel inline source parcel whose FHIR security markings are to be snapshotted
     * @return ordered compact JSON wrappers, each preserving one complete native Coding and its extensions
     */
    private static List<String> sourceSecurityLabelJson(AuditParcel parcel) {
        return sourceSecurityLabels(parcel).stream().map(coding -> {
            Parameters wrapper = new Parameters();
            wrapper.addParameter().setName("sourceSecurityLabel").setValue(coding.copy());
            return encode(wrapper);
        }).toList();
    }
    /**
     * Projects the canonical logical identity as a typed FHIR Device reference without inventing a Device resource.
     *
     * @param component complete version-qualified software-component instance
     * @return logical Device reference carrying the complete canonical identifier
     */
    private static Reference componentReference(SoftwareComponentInstanceReference component) {
        return new Reference().setType("http://hl7.org/fhir/StructureDefinition/Device")
                .setIdentifier(new Identifier().setValue(component.toCanonicalString()));
    }
    /**
     * Emits compact transient R5 JSON; persistence stores Context and Value separately instead.
     *
     * @param resource complete native FHIR R5 resource
     * @return compact R5 JSON serialization
     */
    private static String encode(Resource resource) {
        return FHIR_CONTEXT.newJsonParser().setStripVersionsFromReferences(false)
                .setPrettyPrint(false).encodeResourceToString(resource);
    }
}