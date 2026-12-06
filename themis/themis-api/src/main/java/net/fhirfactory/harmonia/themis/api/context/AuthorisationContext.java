/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.context;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Registered description of a security question; registration conveys no privilege. */
public record AuthorisationContext(String id, Topic expectedConcept, Topic expectedFunction) {
    /** Validates the registration identity and expected request selectors. */
    public AuthorisationContext {
        Objects.requireNonNull(id, "id");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        Objects.requireNonNull(expectedConcept, "expectedConcept");
        Objects.requireNonNull(expectedFunction, "expectedFunction");
    }
}