/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.authorisation;

import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
/**
 * Application-facing contract for JVM-local authorisation against already established authority. The
 * Satellite implementation verifies Passport currency and local repository state before using Core's
 * common adjudicator; an individual call must not require a Central round trip. Authority uncertainty
 * remains an explicit non-permit result, not a local fallback grant.
 */
@FunctionalInterface
public interface LocalAuthoriser {
    /**
     * Evaluates every request item against the registered context, trusted facts, selected Role and current
     * local repository authority, returning one aggregate result that permits only when every item permits.
     *
     * @param passport signed Passport evidence to verify against current local authority
     * @param request grouped operation request and caller-supplied facts
     * @return per-item and aggregate outcome, including explicit failure reasons
     * @throws NullPointerException if an implementation receives a null Passport or request
     */
    GroupedAuthorisationDecision authorise(SignedPassport passport, AuthorisationRequest request);
}