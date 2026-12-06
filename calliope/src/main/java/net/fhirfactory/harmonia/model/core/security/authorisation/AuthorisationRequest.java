/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Immutable grouped request; every member must independently receive PERMIT under a registered check. */
public record AuthorisationRequest(UUID requestId, String authorisationContextId, List<AuthorisationRequestItem> items) {
    /** Captures the supplied request items without granting empty requests authority. */
    public AuthorisationRequest {
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(authorisationContextId, "authorisationContextId");
        if (authorisationContextId.isBlank()) {
            throw new IllegalArgumentException("authorisationContextId must not be blank");
        }
        items = List.copyOf(Objects.requireNonNull(items, "items"));
    }
}