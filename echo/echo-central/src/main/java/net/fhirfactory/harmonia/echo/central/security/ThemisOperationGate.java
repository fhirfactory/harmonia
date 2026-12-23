/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.security;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.authorisation.ScopedLocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;

/**
 * Echo's local Themis enforcement adapter for service event acceptance and operator retrieval. It builds requests
 * from the generated operation inventory and a trusted clock, leaving Passport verification, policy currency and
 * adjudication to the Satellite authority. Retrieval uses the scoped contract and distinguishes an explicit denial
 * from missing, stale or unverifiable authority; a permit without a verified Role scope is never usable for querying.
 */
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

    /**
     * Evaluates Retrieval and accepts only a permit carrying a scope from the same verified Role authority.
     *
     * <p>Explicit Themis denial remains a denial. Unsupported scoped authorisers, indeterminate decisions, absent
     * scope/revision, a Role mismatch, or runtime authority uncertainty become unavailable rather than an implicit
     * grant. This method returns only a bounded outcome and the scope needed by the caller; it does not persist or
     * disclose Passport or policy details.
     *
     * @param passport signed operator Passport to evaluate locally
     * @param operationId generated Themis operation identifier
     * @return permitted with exactly one Role scope, denied, or unavailable
     */
    public ScopedEvaluation evaluateScoped(SignedPassport passport, String operationId) {
        try {
            if (!(localAuthoriser instanceof ScopedLocalAuthoriser scopedAuthoriser)) {
                return ScopedEvaluation.unavailable();
            }
            var request = operations.request(Objects.requireNonNull(operationId, "operationId"),
                    UUID.randomUUID(), clock.instant(), LOCATION);
            var result = scopedAuthoriser.authoriseWithRetrievalScope(
                    Objects.requireNonNull(passport, "passport"), request);
            if (result == null || result.decision() == null) {
                return ScopedEvaluation.unavailable();
            }
            var decision = result.decision();
            if (decision.outcome() == DecisionOutcome.DENY) {
                return ScopedEvaluation.denied();
            }
            if (!decision.permits() || result.retrievalScope().isEmpty()
                    || decision.repositoryRevision() == null
                    || !Objects.equals(decision.selectedRoleId(), passport.passport().selectedRoleId())) {
                return ScopedEvaluation.unavailable();
            }
            return ScopedEvaluation.permitted(result.retrievalScope().orElseThrow());
        } catch (RuntimeException unavailable) {
            return ScopedEvaluation.unavailable();
        }
    }

    /** Safe gate outcomes for HTTP classification; no identity or policy details are retained. */
    public enum Result {
        PERMITTED,
        DENIED,
        UNAVAILABLE
    }

    /** Safe Retrieval outcomes; a permitted value cannot exist without exactly one Role scope. */
    public record ScopedEvaluation(Result result, RoleRetrievalScope scope) {
        /** Prevents callers from constructing a permit without a boundary or attaching scope to another outcome. */
        public ScopedEvaluation {
            Objects.requireNonNull(result, "result");
            if ((result == Result.PERMITTED) != (scope != null)) {
                throw new IllegalArgumentException("permitted retrieval requires exactly one Role scope");
            }
        }

        private static ScopedEvaluation permitted(RoleRetrievalScope scope) {
            return new ScopedEvaluation(Result.PERMITTED, scope);
        }

        private static ScopedEvaluation denied() {
            return new ScopedEvaluation(Result.DENIED, null);
        }

        private static ScopedEvaluation unavailable() {
            return new ScopedEvaluation(Result.UNAVAILABLE, null);
        }
    }
}