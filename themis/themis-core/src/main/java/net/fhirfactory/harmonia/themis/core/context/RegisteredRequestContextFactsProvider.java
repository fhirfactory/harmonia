/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.context;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
/**
 * Validates request intent against the immutable context registry and enriches it with host-owned trusted
 * time/location facts. It rejects a mismatch between the registered selectors, caller request and verified
 * source result; it never substitutes request claims for trusted facts and preserves provider failure as an
 * explicit unavailable status.
 */
public final class RegisteredRequestContextFactsProvider implements TrustedRequestContextFactsProvider {
    private final AuthorisationContextRegistry registry;
    private final AuthorisationContextFactsSource source;

    /**
     * Composes context registration and trusted fact-source collaborators for one JVM boundary.
     *
     * @param registry host registry of expected concept/function selectors
     * @param source trusted source for contextual facts such as operation time and location
     * @throws NullPointerException if either collaborator is {@code null}
     */
    public RegisteredRequestContextFactsProvider(AuthorisationContextRegistry registry,
                                                 AuthorisationContextFactsSource source) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.source = Objects.requireNonNull(source, "source");
    }

    /**
     * Resolves the registered intent and validates both source-provided facts and request claims against it.
     * Unknown context or missing request returns {@code null} for RequestValidator to classify; source
     * exceptions become unavailable facts, and verified mismatches become invalid facts.
     *
     * @param registeredContextId identifier of the host-defined operation context
     * @param request request item whose contextual claims are being checked
     * @return verified facts, an explicit source status, invalid facts for a mismatch, or null when context is unknown
     */
    @Override
    public RequestContextFacts resolve(String registeredContextId, AuthorisationRequestItem request) {
        AuthorisationContext context = registry.find(registeredContextId).orElse(null);
        if (context == null || request == null) {
            return null;
        }
        RequestContextFacts facts;
        try {
            facts = source.resolve(registeredContextId, request);
        } catch (RuntimeException unavailable) {
            return new RequestContextFacts(FactsStatus.UNAVAILABLE, null, null, null, null);
        }
        if (facts == null || facts.status() != FactsStatus.VERIFIED) {
            return facts;
        }
        if (facts.invocationContext() != null && !context.id().equals(facts.invocationContext())
                || !sameTopic(context.expectedConcept(), request.targetIUConcept())
                || context.informationUnitRequired() != (request.targetIU() != null)
                || !sameTopic(context.expectedFunction(), request.requestedFunction())
                || !sameTopic(context.expectedConcept(), facts.targetIUConcept())
                || !sameTopic(context.expectedFunction(), facts.requestedFunction())
                || !Objects.equals(request.associatedInstant(), facts.associatedInstant())
                || !Objects.equals(request.associatedLocation(), facts.associatedLocation())) {
            return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null);
        }
        return new RequestContextFacts(facts.status(), facts.targetIUConcept(), facts.requestedFunction(),
                facts.associatedInstant(), facts.associatedLocation(), context.informationUnitRequired(), facts.invocationContext());
    }

    private static boolean sameTopic(Topic left, Topic right) {
        return left != null && right != null
                && left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }
}