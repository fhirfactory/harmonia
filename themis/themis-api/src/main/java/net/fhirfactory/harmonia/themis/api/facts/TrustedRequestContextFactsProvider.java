/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.facts;

import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;

/**
 * Host integration boundary for trusted request-context facts. Its source and
 * trust policy remain owned by the receiving boundary; a request alone is not proof.
 */
@FunctionalInterface
public interface TrustedRequestContextFactsProvider {
    /** Resolves authoritative request-context facts or an explicit failure status. */
    RequestContextFacts resolve(String registeredContextId, AuthorisationRequestItem request);
}