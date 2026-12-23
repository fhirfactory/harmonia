/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.security;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationAuthoriser;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;

/**
 * Uses the existing JVM-local Themis PEP/PDP, service Passport and release-governed IU-less operation inventory.
 * It creates no policy, Role or identity authority and treats every missing, denied or uncertain result as a stop.
 */
public final class ThemisOperationAuthoriser implements EchoOperationAuthoriser {
    private static final String LOCATION = "Harmonia.Echo";
    private final LocalAuthoriser localAuthoriser;
    private final SignedPassport servicePassport;
    private final InfrastructureOperationCatalogue operations;
    private final Clock clock;

    /**
     * Binds Echo operations to a host-provided Themis Satellite service and its Central-issued service Passport.
     *
     * @param localAuthoriser existing Themis Satellite local decision service
     * @param servicePassport signed service Passport provisioned by Themis Central
     * @param operations release-governed Themis infrastructure operation catalogue
     * @param clock trusted host clock for request time
     * @throws NullPointerException if a required security dependency is absent
     */
    public ThemisOperationAuthoriser(LocalAuthoriser localAuthoriser, SignedPassport servicePassport,
                                     InfrastructureOperationCatalogue operations, Clock clock) {
        this.localAuthoriser = Objects.requireNonNull(localAuthoriser, "localAuthoriser");
        this.servicePassport = Objects.requireNonNull(servicePassport, "servicePassport");
        this.operations = Objects.requireNonNull(operations, "operations");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Requires a complete aggregate Themis permit and discards all detailed denial data at the Echo boundary. */
    @Override
    public void requirePermit(String operationId) {
        try {
            var request = operations.request(Objects.requireNonNull(operationId, "operationId"),
                    UUID.randomUUID(), clock.instant(), LOCATION);
            GroupedAuthorisationDecision decision = localAuthoriser.authorise(servicePassport, request);
            if (decision == null || !decision.permits()) {
                throw new EchoOperationDeniedException();
            }
        } catch (EchoOperationDeniedException denied) {
            throw denied;
        } catch (RuntimeException unavailable) {
            throw new EchoOperationDeniedException();
        }
    }
}