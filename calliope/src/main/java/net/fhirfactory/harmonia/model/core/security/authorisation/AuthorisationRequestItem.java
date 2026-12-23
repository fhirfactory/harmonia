/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
/**
 * One operation's information, function, time, location, security-requirement and IU-reference facts.
 * Core validates these caller-supplied values against trusted producers before policy matching; a
 * supplied requirement list is not proof of the target IU's security classification. The IU reference
 * may be absent for an IU-less boundary, but absence supplies neither trusted facts nor policy scope.
 */
public record AuthorisationRequestItem(
        Topic targetIUConcept,
        List<Topic> dataSecurityRequirements,
        InformationUnitReference targetIU,
        Topic requestedFunction,
        Instant associatedInstant,
        String associatedLocation) {
    /**
     * Requires the concrete concept and requested function while preserving optional contextual facts.
     * Security requirements are defensively copied so subsequent caller mutation cannot alter the
     * evidence submitted for trusted fact binding.
     *
     * @param targetIUConcept concept of information addressed by the operation
     * @param dataSecurityRequirements caller-asserted requirements to compare with trusted IU facts
     * @param targetIU optional reference to the concrete InformationUnit
     * @param requestedFunction function the caller asks to perform
     * @param associatedInstant optional time fact used by a supported temporal boundary
     * @param associatedLocation optional location fact used by a supported location boundary
     * @throws NullPointerException if the concept, requirements list, or function is {@code null}
     */
    public AuthorisationRequestItem {
        Objects.requireNonNull(targetIUConcept, "targetIUConcept");
        dataSecurityRequirements = List.copyOf(
                Objects.requireNonNull(dataSecurityRequirements, "dataSecurityRequirements"));
        Objects.requireNonNull(requestedFunction, "requestedFunction");
    }
}