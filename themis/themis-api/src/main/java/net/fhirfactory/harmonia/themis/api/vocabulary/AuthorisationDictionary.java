/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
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
 * Generated from the software-0.0.0 governed vocabulary definitions.
 *
 * <p>The helper creates a request envelope only. Themis still resolves trusted
 * request context and exact-revision IU facts before adjudication. ACCESS is a
 * Themis-native function Topic; its mapping to REST/CRUD/transport semantics is
 * explicitly unresolved and is not supplied here.</p>
 */
public final class AuthorisationDictionary {
    public static final String SOFTWARE_RELEASE = "software-0.0.0";
    public static final String FUNCTION_CORRESPONDENCE_STANDING = "UNRESOLVED_WITH_CRUD_OR_TRANSPORT";
    public static final String PATIENT_ACCESS_CONTEXT_ID = "patient.access.check";
    public static final String PATIENT_CHANGE_CONTEXT_ID = "patient.change.check";
    public static final Topic PATIENT_RECORD_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.Concept:000\\.001=PatientRecord");
    public static final Topic ACCESS_FUNCTION = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.Function:000\\.001=ACCESS");
    public static final Topic CHANGE_FUNCTION = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.Function:000\\.001=CHANGE");
    public static final Topic CONFIDENTIAL_REQUIREMENT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.SecurityRequirement:000\\.001=Confidential");
    public static final Topic FHIR_R4_PATIENT_CONTENT_SCHEMA =
            InformationVocabulary.fhirR4ResourceSchema(FhirR4ResourceType.Patient);

    private AuthorisationDictionary() {
    }

    /** Creates the release's typed Patient-information request using the exact target IU reference. */
    public static AuthorisationRequest patientInformationAccess(
            UUID requestId,
            InformationUnitReference targetIU,
            List<Topic> verifiedSecurityRequirements,
            Instant associatedInstant,
            String associatedLocation) {
        return request(requestId, targetIU, verifiedSecurityRequirements, associatedInstant,
                associatedLocation, ACCESS_FUNCTION, PATIENT_ACCESS_CONTEXT_ID);
    }

    /** Creates a typed Themis CHANGE request; no external CRUD mapping is implied. */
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