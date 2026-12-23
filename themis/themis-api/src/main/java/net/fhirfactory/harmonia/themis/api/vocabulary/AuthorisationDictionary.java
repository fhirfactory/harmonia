/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.vocabulary;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.factory.InformationVocabulary;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.FhirR4ResourceType;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
/**
 * Generated application helper for the release-specific Themis vocabulary. The constants identify
 * governed Patient and Echo information, infrastructure operation contexts and native function Topics;
 * they are vocabulary values, not external CRUD mappings or policy grants.
 *
 * <p>Each helper creates a typed request envelope only. The receiving boundary must still
 * establish trusted context and exact-revision IU facts before Core adjudicates it. ACCESS
 * and CHANGE are Themis-native function Topics; their correspondence to REST/CRUD/transport
 * operations remains explicitly unresolved and is not supplied by this class.</p>
 */
public final class AuthorisationDictionary {
    public static final String SOFTWARE_RELEASE = "software-0.0.3";
    public static final String FUNCTION_CORRESPONDENCE_STANDING = "UNRESOLVED_WITH_CRUD_OR_TRANSPORT";
    public static final String PATIENT_ACCESS_CONTEXT_ID = "patient.access.check";
    public static final String PATIENT_CHANGE_CONTEXT_ID = "patient.change.check";
    public static final Topic PATIENT_RECORD_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.Concept:000\\.001=PatientRecord");
    public static final Topic ACCESS_FUNCTION = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.Function:000\\.001=ACCESS");
    public static final Topic CHANGE_FUNCTION = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.Function:000\\.001=CHANGE");
    public static final Topic FORWARD_FUNCTION = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.3=Themis.Function:000\\.001=FORWARD");
    public static final Topic CONFIDENTIAL_REQUIREMENT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.SecurityRequirement:000\\.001=Confidential");
    public static final Topic FHIR_R4_PATIENT_CONTENT_SCHEMA =
            InformationVocabulary.fhirR4ResourceSchema(FhirR4ResourceType.Patient);
    public static final Topic ECHO_OPERATIONAL_EVENT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.1=Themis.Concept:000\\.001=EchoOperationalEvent");
    public static final String ECHO_SYNC_ADMISSION_OPERATION = "echoSyncAdmission";
    public static final String ECHO_SYNC_ADMISSION_CONTEXT_ID = "echo.logging.sync-admission";
    public static final String ECHO_ASYNC_ADMISSION_OPERATION = "echoAsyncAdmission";
    public static final String ECHO_ASYNC_ADMISSION_CONTEXT_ID = "echo.logging.async-admission";
    public static final String ECHO_ACKNOWLEDGEMENT_OPERATION = "echoAcknowledgement";
    public static final String ECHO_ACKNOWLEDGEMENT_CONTEXT_ID = "echo.logging.acknowledgement";
    public static final String ECHO_RETRIEVAL_OPERATION = "echoRetrieval";
    public static final String ECHO_RETRIEVAL_CONTEXT_ID = "echo.logging.retrieval";

    private AuthorisationDictionary() {
    }

    /**
     * Creates a Patient-information access request bound to the exact supplied IU reference.
     * Trusted requirement facts and host context must still be established by the receiving boundary.
     *
     * @param requestId identifier used to correlate this grouped request
     * @param targetIU exact Patient InformationUnit identity and revision
     * @param verifiedSecurityRequirements requirements asserted in the request and later checked
     *        against trusted facts for this exact revision
     * @param associatedInstant operation time to be compared with trusted host context
     * @param associatedLocation operation location to be compared with trusted host context
     * @return one-item request using the release's Patient concept, ACCESS function and access context
     * @throws NullPointerException if a required request field or target IU is absent
     * @throws IllegalArgumentException if the IU concept is not the governed Patient concept
     */
    public static AuthorisationRequest patientInformationAccess(
            UUID requestId,
            InformationUnitReference targetIU,
            List<Topic> verifiedSecurityRequirements,
            Instant associatedInstant,
            String associatedLocation) {
        return request(requestId, targetIU, verifiedSecurityRequirements, associatedInstant,
                associatedLocation, ACCESS_FUNCTION, PATIENT_ACCESS_CONTEXT_ID);
    }

    /**
     * Creates a Patient-information CHANGE request without asserting an external operation mapping.
     * The receiving boundary must establish trusted requirement and context facts before adjudication.
     *
     * @param requestId identifier used to correlate this grouped request
     * @param targetIU exact Patient InformationUnit identity and revision
     * @param verifiedSecurityRequirements requirements asserted in the request and later checked
     *        against trusted facts for this exact revision
     * @param associatedInstant operation time to be compared with trusted host context
     * @param associatedLocation operation location to be compared with trusted host context
     * @return one-item request using the release's Patient concept, CHANGE function and change context
     * @throws NullPointerException if a required request field or target IU is absent
     * @throws IllegalArgumentException if the IU concept is not the governed Patient concept
     */
    public static AuthorisationRequest patientInformationChange(
            UUID requestId,
            InformationUnitReference targetIU,
            List<Topic> verifiedSecurityRequirements,
            Instant associatedInstant,
            String associatedLocation) {
        return request(requestId, targetIU, verifiedSecurityRequirements, associatedInstant,
                associatedLocation, CHANGE_FUNCTION, PATIENT_CHANGE_CONTEXT_ID);
    }

    private static AuthorisationRequest request(
            UUID requestId,
            InformationUnitReference targetIU,
            List<Topic> verifiedSecurityRequirements,
            Instant associatedInstant,
            String associatedLocation,
            Topic function,
            String contextId) {
        Objects.requireNonNull(targetIU, "targetIU");
        if (!PATIENT_RECORD_CONCEPT.getCanonicalNameWithVersion()
                .equals(targetIU.concept().getCanonicalNameWithVersion())) {
            throw new IllegalArgumentException("target IU does not match the governed Patient-record concept");
        }
        AuthorisationRequestItem item = new AuthorisationRequestItem(PATIENT_RECORD_CONCEPT,
                verifiedSecurityRequirements, targetIU, function, associatedInstant, associatedLocation);
        return new AuthorisationRequest(requestId, contextId, List.of(item));
    }
}