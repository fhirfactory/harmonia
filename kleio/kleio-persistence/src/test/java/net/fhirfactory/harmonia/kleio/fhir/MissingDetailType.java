/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.fhir;

import ca.uhn.fhir.context.FhirContext;

/** Reproduce loss of a required R5 field during serialization while preserving all Value bytes. */
public final class MissingDetailType {
    private MissingDetailType() { }

    /** Apply the fault after construction and before the actual mapper checks the encoded event. */
    public static AuditEventMapper mapper() {
        return new AuditEventMapper(event -> {
            event.getEntityFirstRep().getDetailFirstRep().setType(null);
            return FhirContext.forR5Cached().newJsonParser().encodeResourceToString(event);
        });
    }
}
