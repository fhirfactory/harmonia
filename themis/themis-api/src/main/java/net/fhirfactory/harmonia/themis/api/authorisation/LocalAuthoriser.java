/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.authorisation;

import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

/** Performs JVM-local authorisation; implementations must not require a Central round trip per decision. */
@FunctionalInterface
public interface LocalAuthoriser {
    /** Evaluates the request against locally established current authority. */
    GroupedAuthorisationDecision authorise(SignedPassport passport, AuthorisationRequest request);
}