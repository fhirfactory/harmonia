/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.facts;

import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
/**
 * Host integration boundary for trusted request-context facts. Its source and trust policy remain owned by
 * the receiving boundary; caller-provided request values alone are not proof, and a failure to establish the
 * registered context must be represented explicitly rather than replaced with a broader default.
 */
@FunctionalInterface
public interface TrustedRequestContextFactsProvider {
    /**
     * Resolves context facts for a request already associated with a host-registered intent.
     *
     * @param registeredContextId identifier of the host-owned expected operation context
     * @param request caller request whose values must be checked against trusted context
     * @return verified context facts or a distinct unavailable/invalid status
     * @throws NullPointerException if an implementation receives a null context identifier or request
     */
    RequestContextFacts resolve(String registeredContextId, AuthorisationRequestItem request);
}