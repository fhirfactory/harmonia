/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite.authority;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.GovernedOperationEnforcer;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;

/**
 * Test-scope application host representing a real effect boundary: it requests one local decision, then invokes its
 * synthetic effect only through the governed enforcer. The counter makes denied-path side effects observable.
 */
final class RepresentativeGovernedHost {
    private final SatelliteLocalAuthoriser authoriser;
    private final GovernedOperationEnforcer enforcer = new GovernedOperationEnforcer();
    private final AtomicInteger sideEffects = new AtomicInteger();

    RepresentativeGovernedHost(SatelliteLocalAuthoriser authoriser) {
        this.authoriser = Objects.requireNonNull(authoriser, "authoriser");
    }

    /**
     * Evaluates one request and runs the synthetic host effect only for a complete PERMIT.
     *
     * @param passport signed current Passport presented to the local PEP/PDP boundary
     * @param request grouped request registered by this host
     * @return the aggregate decision when its effect executes
     * @throws net.fhirfactory.harmonia.themis.api.authorisation.OperationNotPermittedException for every non-permit
     */
    GroupedAuthorisationDecision execute(SignedPassport passport, AuthorisationRequest request) throws Exception {
        GroupedAuthorisationDecision decision = authoriser.authorise(passport, request);
        return executeDecision(decision);
    }

    /** Applies the same host guard to a decision supplied by a test-scope real Core PDP fixture. */
    GroupedAuthorisationDecision executeDecision(GroupedAuthorisationDecision decision) throws Exception {
        enforcer.execute(Objects.requireNonNull(decision, "decision"), sideEffects::incrementAndGet);
        return decision;
    }

    /** @return number of host effects executed after a PERMIT */
    int sideEffectCount() {
        return sideEffects.get();
    }
}