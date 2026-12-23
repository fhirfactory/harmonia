/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.authorisation;

import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.ScopedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

/**
 * Local authorisation contract for operations that need both a decision and its root-Role retrieval boundary. The
 * implementation must capture and verify authority once so decision, Role identity and scope cannot be mixed across
 * policy revisions. A consumer that requires Retrieval scope must reject a permit with no scope; a client filter or
 * caller-controlled field is never a substitute for this authority data.
 */
public interface ScopedLocalAuthoriser extends LocalAuthoriser {
    /**
     * Evaluates a request under the Passport's selected Role and returns that Role's scope only with a permit.
     * Implementations preserve the ordinary decision contract and must not consult a second revision to obtain scope.
     *
     * @param passport signed Passport evidence to verify against current local authority
     * @param request grouped operation request and caller-supplied facts
     * @return aggregate decision and optional scope from one verified snapshot; scope is absent for every non-permit
     * outcome and its absence cannot be interpreted as unrestricted access
     */
    ScopedAuthorisationDecision authoriseWithRetrievalScope(
            SignedPassport passport, AuthorisationRequest request);
}