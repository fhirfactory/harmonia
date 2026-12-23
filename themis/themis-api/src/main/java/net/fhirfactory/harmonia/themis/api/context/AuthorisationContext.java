/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.context;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
/**
 * Immutable host-defined description of the concept and function expected for one named security question.
 * Registration lets Themis bind a request to known operation intent and explicitly state whether the host
 * operation addresses an InformationUnit; it grants no privilege and cannot be overridden by caller facts.
 */
public record AuthorisationContext(String id, Topic expectedConcept, Topic expectedFunction,
                                   boolean informationUnitRequired) {
    /**
     * Preserves the application-facing default that a registered context requires a concrete InformationUnit.
     *
     * @param id host-assigned context identifier referenced by an authorisation request
     * @param expectedConcept concept the host operation is permitted to address
     * @param expectedFunction function the host operation represents
     */
    public AuthorisationContext(String id, Topic expectedConcept, Topic expectedFunction) {
        this(id, expectedConcept, expectedFunction, true);
    }

    /**
     * Requires a stable identifier and explicit selectors; IU-less use is allowed only when the host registration says so.
     *
     * @param id host-assigned context identifier referenced by an authorisation request
     * @param expectedConcept concept the host operation is permitted to address
     * @param expectedFunction function the host operation represents
     * @param informationUnitRequired whether a concrete IU reference and trusted IU requirements are mandatory
     * @throws NullPointerException if any value is {@code null}
     * @throws IllegalArgumentException if the identifier is blank
     */
    public AuthorisationContext {
        Objects.requireNonNull(id, "id");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        Objects.requireNonNull(expectedConcept, "expectedConcept");
        Objects.requireNonNull(expectedFunction, "expectedFunction");
    }
}