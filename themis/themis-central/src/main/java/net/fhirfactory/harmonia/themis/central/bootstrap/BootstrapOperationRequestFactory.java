/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

/**
 * Creates the only two Central-local operations exposed through the restricted Bootstrap Role. It registers their
 * trusted IU-less contexts and relies on `BootstrapAuthority` to adjudicate immutable Bootstrap policy; this factory
 * supplies request shape, not a grant or normal-operational permission.
 */
public final class BootstrapOperationRequestFactory {
    private static final String LOAD_CONTEXT = "bootstrap.initial.load";
    private static final String ROLE_GRANT_CONTEXT = "bootstrap.role.grant";
    private static final Topic REPOSITORY_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "System:1=Harmonia.Resource:1=PolicyRepository");
    private static final Topic ROLE_ELIGIBILITY_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.0=Themis.Concept:000\\.001=RoleEligibility");
    private static final Topic BOOTSTRAP_LOAD = Topic.fromCanonicalName("Function=BOOTSTRAP_LOAD");
    private static final Topic BOOTSTRAP_ROLE_GRANT = Topic.fromCanonicalName("Function=BOOTSTRAP_ROLE_GRANT");
    private final String centralNodeId;
    private final Clock clock;
    private final AuthorisationContextRegistry contexts;
    private final TrustedRequestContextFactsProvider requestFacts;

    /**
     * Registers fixed host contexts for bootstrap repository load and initial Role eligibility grants.
     *
     * @param centralNodeId trusted deployment location used in the generated request facts
     * @param clock trusted timestamp source used to construct bootstrap envelopes
     * @throws NullPointerException if a required argument is {@code null}
     * @throws IllegalArgumentException if the Central identity is malformed
     */
    public BootstrapOperationRequestFactory(String centralNodeId, Clock clock) {
        Objects.requireNonNull(centralNodeId, "centralNodeId");
        if (!centralNodeId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("centralNodeId is malformed");
        }
        this.centralNodeId = centralNodeId;
        this.clock = Objects.requireNonNull(clock, "clock");
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext(LOAD_CONTEXT, REPOSITORY_CONCEPT, BOOTSTRAP_LOAD, false));
        registry.register(new AuthorisationContext(ROLE_GRANT_CONTEXT, ROLE_ELIGIBILITY_CONCEPT,
                BOOTSTRAP_ROLE_GRANT, false));
        this.contexts = registry;
        this.requestFacts = new RegisteredRequestContextFactsProvider(registry, this::resolveTrustedFacts);
    }

    /**
     * Creates the Core policy adjudicator configured only with registered Bootstrap request contexts.
     *
     * @param policyValidator complete repository graph validator
     * @return adjudicator that evaluates caller-supplied policy; no bootstrap authority is granted here
     * @throws NullPointerException if policyValidator is {@code null}
     */
    public PolicyAdjudicator adjudicator(PolicyValidator policyValidator) {
        Objects.requireNonNull(policyValidator, "policyValidator");
        RequestValidator facts = new RequestValidator(reference -> {
            throw new IllegalStateException("Bootstrap operations are defined as IU-less host contexts");
        }, requestFacts);
        return new PolicyAdjudicator(policyValidator, new RoleCompositionResolver(policyValidator), facts,
                new CompleteItemAdjudicator(), clock);
    }

    /**
     * Builds the restricted initial repository-load envelope from the protected Central host context.
     *
     * @return a one-item IU-less request for immutable Bootstrap policy adjudication
     */
    public AuthorisationRequest initialRepositoryLoadRequest() {
        return request(LOAD_CONTEXT, REPOSITORY_CONCEPT, BOOTSTRAP_LOAD);
    }

    /**
     * Builds the restricted first Role-eligibility grant envelope from the protected Central host context.
     *
     * @return a one-item IU-less request for immutable Bootstrap policy adjudication
     */
    public AuthorisationRequest roleEligibilityGrantRequest() {
        return request(ROLE_GRANT_CONTEXT, ROLE_ELIGIBILITY_CONCEPT, BOOTSTRAP_ROLE_GRANT);
    }

    private AuthorisationRequest request(String contextId, Topic concept, Topic function) {
        AuthorisationRequestItem item = new AuthorisationRequestItem(concept, List.of(), null, function,
                clock.instant(), centralNodeId);
        return new AuthorisationRequest(UUID.randomUUID(), contextId, List.of(item));
    }

    private RequestContextFacts resolveTrustedFacts(String contextId, AuthorisationRequestItem request) {
        Topic expectedConcept = LOAD_CONTEXT.equals(contextId) ? REPOSITORY_CONCEPT
                : ROLE_GRANT_CONTEXT.equals(contextId) ? ROLE_ELIGIBILITY_CONCEPT : null;
        Topic expectedFunction = LOAD_CONTEXT.equals(contextId) ? BOOTSTRAP_LOAD
                : ROLE_GRANT_CONTEXT.equals(contextId) ? BOOTSTRAP_ROLE_GRANT : null;
        if (expectedConcept == null || request == null || request.targetIU() != null
                || !request.dataSecurityRequirements().isEmpty()
                || !sameTopic(expectedConcept, request.targetIUConcept())
                || !sameTopic(expectedFunction, request.requestedFunction())
                || !centralNodeId.equals(request.associatedLocation())) {
            return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null, false);
        }
        return new RequestContextFacts(FactsStatus.VERIFIED, expectedConcept, expectedFunction,
                request.associatedInstant(), centralNodeId, false);
    }

    private static boolean sameTopic(Topic left, Topic right) {
        return left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }
}