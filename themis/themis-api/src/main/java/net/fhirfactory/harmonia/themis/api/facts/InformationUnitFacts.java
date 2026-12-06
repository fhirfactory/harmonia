/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.facts;

import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;

import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
/** Trusted security metadata result bound to an exact IU reference. */
public record InformationUnitFacts(
        FactsStatus status,
        InformationUnitReference reference,
        List<Topic> securityRequirements) {
    /** Copies facts while preserving the distinction between empty and unavailable. */
    public InformationUnitFacts {
        Objects.requireNonNull(status, "status");
        securityRequirements = List.copyOf(Objects.requireNonNull(securityRequirements, "securityRequirements"));
        if (status == FactsStatus.VERIFIED) {
            Objects.requireNonNull(reference, "verified reference");
        }
    }
}