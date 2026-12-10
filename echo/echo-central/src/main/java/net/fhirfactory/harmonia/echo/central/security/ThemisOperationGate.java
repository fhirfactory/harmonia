/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.security;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;

/** Existing Themis Satellite local PEP/PDP adapter for central event acceptance and operator retrieval. */
public final class ThemisOperationGate {
    private static final String LOCATION = "Harmonia.Echo";
    private final LocalAuthoriser localAuthoriser;
    private final InfrastructureOperationCatalogue operations;
    private final Clock clock;

    /** Binds current Themis local adjudication to the generated IU-less operation inventory and trusted clock. */
    public ThemisOperationGate(LocalAuthoriser localAuthoriser,
                               InfrastructureOperationCatalogue operations, Clock clock) {
        this.localAuthoriser = Objects.requireNonNull(localAuthoriser, "localAuthoriser");
        this.operations = Objects.requireNonNull(operations, "operations");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Requires a complete permit for the specified Central service or operator Passport. */
    public void requirePermit(SignedPassport passport, String operationId) {
        if (evaluate(passport, operationId) != Result.PERMITTED) {
            throw new EchoOperationDeniedException();
        }
    }

    /** Preserves explicit DENY separately from unavailable or indeterminate local authority. */
    public Result evaluate(SignedPassport passport, String operationId) {
        try {
            var request = operations.request(Objects.requireNonNull(operationId, "operationId"),
                    UUID.randomUUID(), clock.instant(), LOCATION);
            GroupedAuthorisationDecision decision = localAuthoriser.authorise(
                    Objects.requireNonNull(passport, "passport"), request);
            if (decision == null) {
                return Result.UNAVAILABLE;
            }
            if (decision.permits()) {
                return Result.PERMITTED;
            }
            return decision.outcome() == DecisionOutcome.DENY ? Result.DENIED : Result.UNAVAILABLE;
        } catch (RuntimeException unavailable) {
            return Result.UNAVAILABLE;
        }
    }

    /** Safe gate outcomes for HTTP classification; no identity or policy details are retained. */
    public enum Result {
        PERMITTED,
        DENIED,
        UNAVAILABLE
    }
}