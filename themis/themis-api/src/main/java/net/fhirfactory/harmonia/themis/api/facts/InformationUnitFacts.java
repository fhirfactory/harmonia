/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.facts;

import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
/**
 * Result of resolving an InformationUnit's protected security metadata, bound to the exact reference revision.
 * A verified empty requirements list means the authoritative source established that there are no listed
 * requirements; it is deliberately different from unavailable or invalid facts and must never be treated as
 * permission to skip revision checks.
 */
public record InformationUnitFacts(
        FactsStatus status,
        InformationUnitReference reference,
        List<Topic> securityRequirements) {
    /**
     * Freezes the returned requirement facts and requires an exact reference whenever status is verified.
     *
     * @param status authority status of this result
     * @param reference exact IU reference resolved by the trusted source, required when verified
     * @param securityRequirements authoritative requirements; an empty verified list is meaningful
     * @throws NullPointerException if status or the requirements list is {@code null}, or if verified facts lack a reference
     */
    public InformationUnitFacts {
        Objects.requireNonNull(status, "status");
        securityRequirements = List.copyOf(Objects.requireNonNull(securityRequirements, "securityRequirements"));
        if (status == FactsStatus.VERIFIED) {
            Objects.requireNonNull(reference, "verified reference");
        }
    }
}