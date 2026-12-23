/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.authorisation;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
/**
 * Immutable batch of authorisation items bound to one host-registered context and request identity.
 * The application-facing authoriser evaluates every item independently and permits the group only
 * when all items permit; the value object deliberately does not interpret an empty list as authority.
 * Its copied list prevents later caller mutation from changing the request being adjudicated.
 */
public record AuthorisationRequest(UUID requestId, String authorisationContextId, List<AuthorisationRequestItem> items) {
    /**
     * Creates a stable request envelope and rejects missing identity or context before adjudication.
     *
     * @param requestId identifier used to correlate this request without carrying clinical data
     * @param authorisationContextId identifier of a context registered by the host
     * @param items request facts to be checked as one all-items-required operation
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if the context identifier is blank
     */
    public AuthorisationRequest {
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(authorisationContextId, "authorisationContextId");
        if (authorisationContextId.isBlank()) {
            throw new IllegalArgumentException("authorisationContextId must not be blank");
        }
        items = List.copyOf(Objects.requireNonNull(items, "items"));
    }
}