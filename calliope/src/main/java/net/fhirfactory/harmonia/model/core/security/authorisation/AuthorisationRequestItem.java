/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;

/**
 * One request's six governed facts. The IU reference may be absent for an
 * IU-less boundary; that absence never supplies trusted facts or policy scope.
 */
public record AuthorisationRequestItem(
        Topic targetIUConcept,
        List<Topic> dataSecurityRequirements,
        InformationUnitReference targetIU,
        Topic requestedFunction,
        Instant associatedInstant,
        String associatedLocation) {
    /** Requires the concrete information and function facts and snapshots requirements. */
    public AuthorisationRequestItem {
        Objects.requireNonNull(targetIUConcept, "targetIUConcept");
        dataSecurityRequirements = List.copyOf(
                Objects.requireNonNull(dataSecurityRequirements, "dataSecurityRequirements"));
        Objects.requireNonNull(requestedFunction, "requestedFunction");
    }
}