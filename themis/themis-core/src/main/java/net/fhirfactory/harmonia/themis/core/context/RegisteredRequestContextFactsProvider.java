/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.context;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;

/** Combines immutable registered selectors with a host-owned source of trusted time/location facts. */
public final class RegisteredRequestContextFactsProvider implements TrustedRequestContextFactsProvider {
    private final AuthorisationContextRegistry registry;
    private final AuthorisationContextFactsSource source;

    public RegisteredRequestContextFactsProvider(AuthorisationContextRegistry registry,
                                                 AuthorisationContextFactsSource source) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.source = Objects.requireNonNull(source, "source");
    }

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
        if (!sameTopic(context.expectedConcept(), request.targetIUConcept())
                || !sameTopic(context.expectedFunction(), request.requestedFunction())
                || !sameTopic(context.expectedConcept(), facts.targetIUConcept())
                || !sameTopic(context.expectedFunction(), facts.requestedFunction())
                || !Objects.equals(request.associatedInstant(), facts.associatedInstant())
                || !Objects.equals(request.associatedLocation(), facts.associatedLocation())) {
            return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null);
        }
        return facts;
    }

    private static boolean sameTopic(Topic left, Topic right) {
        return left != null && right != null
                && left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }
}