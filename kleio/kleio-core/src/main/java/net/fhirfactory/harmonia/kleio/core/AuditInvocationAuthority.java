/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;

/**
 * Host-local Themis integration. Only the trusted invocation site selects the
 * purpose. A caller supplying an equivalent request object has no invocation
 * evidence. Bind this source to the same synchronous Satellite used for decisions.
 * An aggregate permit remains subject to producer, destination, evidence, marking
 * and operational checks. Never infer exceptional eligibility from non-permit.
 */
public final class AuditInvocationAuthority implements AuthorisationContextFactsSource {
    /** Exact release operations. Receipt, retry and internal persistence have no separate registration. */
    public enum Purpose {
        SUBMISSION("kleioSubmit"), JOURNAL_IMPORT("kleioJournalImport"),
        METADATA("kleioReadMetadata"), DIGEST("kleioReadDigest"), VALUE("kleioReadValue"),
        REFERENCE("kleioReadReference"), DISCLOSURE("kleioDisclose");

        private final String key;
        Purpose(String key) { this.key = key; }
    }

    /** Scope the facts to one actual request item and remove them on all exits. */
    private record Invocation(AuthorisationRequestItem item, RequestContextFacts facts) { }

    private final InfrastructureOperationCatalogue catalogue;
    private final Clock clock;
    private final String location;
    private final ThreadLocal<Invocation> active = new ThreadLocal<>();

    /** The location belongs to the authenticated host. Never substitute a request field for it. */
    public AuditInvocationAuthority(InfrastructureOperationCatalogue catalogue, Clock clock, String location) {
        this.catalogue = Objects.requireNonNull(catalogue);
        this.clock = Objects.requireNonNull(clock);
        if (location == null || location.isBlank()) throw new IllegalArgumentException("Missing host location");
        this.location = location;
    }

    /** Install only Kleio definitions before the local Satellite begins accepting requests. */
    public void register(AuthorisationContextRegistry registry) {
        for (Purpose purpose : Purpose.values()) {
            var definition = catalogue.find(purpose.key).orElseThrow();
            if (definition.informationUnitRequired()) throw new IllegalStateException("Unexpected IU requirement");
            registry.register(new AuthorisationContext(definition.contextId(), definition.concept(),
                    definition.function(), false));
        }
    }

    /** Call the current Satellite synchronously, checking response correlation before releasing the decision. */
    public GroupedAuthorisationDecision decide(LocalAuthoriser satellite, SignedPassport passport, Purpose purpose) {
        if (active.get() != null) throw new SecurityException("Nested audit adjudication");
        var now = clock.instant();
        var definition = catalogue.find(purpose.key).orElseThrow();
        var request = catalogue.request(purpose.key, UUID.randomUUID(), now, location);
        var facts = new RequestContextFacts(FactsStatus.VERIFIED, definition.concept(), definition.function(),
                now, location, false, definition.contextId());
        active.set(new Invocation(request.items().getFirst(), facts));
        try {
            var decision = satellite.authorise(Objects.requireNonNull(passport), request);
            if (!request.requestId().equals(decision.requestId())) throw new SecurityException("Uncorrelated decision");
            return decision;
        } finally {
            active.remove();
        }
    }

    /** Unbound, cross-purpose and substituted items fail before privilege matching. */
    @Override public RequestContextFacts resolve(String contextId, AuthorisationRequestItem item) {
        var scope = active.get();
        if (scope == null || scope.item() != item || !scope.facts().invocationContext().equals(contextId)) {
            return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null);
        }
        return scope.facts();
    }
}
