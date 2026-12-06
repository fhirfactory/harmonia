/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.context;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
/**
 * Immutable host-defined description of the concept and function expected for one named security question.
 * Registration lets Themis bind a request to known operation intent; it grants no privilege, cannot be
 * overridden by caller-selected facts, and must be matched before the policy engine evaluates a request.
 */
public record AuthorisationContext(String id, Topic expectedConcept, Topic expectedFunction) {
    /**
     * Requires a stable identifier and explicit expected concept/function selectors.
     *
     * @param id host-assigned context identifier referenced by an authorisation request
     * @param expectedConcept concept the host operation is permitted to address
     * @param expectedFunction function the host operation represents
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