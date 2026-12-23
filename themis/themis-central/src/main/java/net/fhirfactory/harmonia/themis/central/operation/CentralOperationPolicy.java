/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation;

import java.time.Clock;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.central.distribution.valuesets.SatelliteControlOperation;
import net.fhirfactory.harmonia.themis.central.repository.factory.RepositoryOperationRequestFactory;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue.Definition;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

/**
 * Builds Central-owned policy requests exclusively from the governed infrastructure catalogue and wires their
 * registered trusted-fact boundary into Core adjudication. It supplies no grants; current repository content and the
 * operation's selected Role remain inputs to the common policy decision point.
 */
public final class CentralOperationPolicy implements RepositoryOperationRequestFactory {
    private final InfrastructureOperationCatalogue catalogue;
    private final Clock clock;
    private final String centralNodeId;
    private final Set<String> trustedLocations;
    private final PolicyAdjudicator adjudicator;

    /**
     * Registers release-owned operation contexts and creates one fail-closed adjudicator for Central operations.
     *
     * @param catalogue validated release operation inventory
     * @param policyValidator whole-repository policy validator
     * @param clock trusted timestamp source used to construct operation facts
     * @param centralNodeId configured Central location identifier
     * @param satelliteNodeIds configured node identities allowed as Satellite operation locations
     * @throws NullPointerException if a required input is absent
     * @throws IllegalArgumentException if the Central identity or a Satellite location is malformed
     */
    public CentralOperationPolicy(InfrastructureOperationCatalogue catalogue, PolicyValidator policyValidator,
                                  Clock clock, String centralNodeId, Set<String> satelliteNodeIds) {
        this.catalogue = Objects.requireNonNull(catalogue, "catalogue");
        Objects.requireNonNull(policyValidator, "policyValidator");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.centralNodeId = requireNodeId(centralNodeId);
        Objects.requireNonNull(satelliteNodeIds, "satelliteNodeIds");
        if (satelliteNodeIds.isEmpty() || satelliteNodeIds.stream().anyMatch(node -> !validNodeId(node))) {
            throw new IllegalArgumentException("satelliteNodeIds contains an invalid deployment identity");
        }
        HashSet<String> locations = new HashSet<>();
        locations.addAll(satelliteNodeIds);
        locations.add(this.centralNodeId);
        this.trustedLocations = Set.copyOf(locations);

        AuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        catalogue.registerContexts(registry);
        TrustedRequestContextFactsProvider contexts = new RegisteredRequestContextFactsProvider(registry,
                this::resolveTrustedFacts);
        RequestValidator requestValidator = new RequestValidator(reference -> {
            throw new IllegalStateException("infrastructure operation must not require InformationUnit facts");
        }, contexts);
        this.adjudicator = new PolicyAdjudicator(policyValidator, new RoleCompositionResolver(policyValidator),
                requestValidator, new CompleteItemAdjudicator(), clock);
    }

    /**
     * Returns the shared Core adjudicator wired to this release's registered infrastructure contexts.
     *
     * @return immutable adjudication service used by Central management and Satellite control
     */
    public PolicyAdjudicator adjudicator() {
        return adjudicator;
    }

    /**
     * Creates one Central-local request from a release-owned operation mapping.
     *
     * @param vocabularyId operation identifier present in the governed definition
     * @return request bound to this configured Central location
     * @throws IllegalArgumentException if no such release operation exists
     */
    public net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest centralRequest(
            String vocabularyId) {
        return catalogue.request(vocabularyId, UUID.randomUUID(), clock.instant(), centralNodeId);
    }

    /**
     * Constructs the release-governed request corresponding to one fixed repository operation.
     *
     * @param operation closed Central repository operation
     * @return one IU-less registered request bound to the Central node's trusted location
     * @throws NullPointerException if operation is {@code null}
     * @throws IllegalArgumentException if the release vocabulary omits the required mapping
     */
    @Override
    public net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest create(
            RepositoryOperation operation) {
        Objects.requireNonNull(operation, "operation");
        String vocabularyId = switch (operation) {
            case LOAD -> "repositoryPolicyLoad";
            case READ -> "repositorySnapshotRead";
            case ROLE_ASSIGN -> "roleEligibilityGrant";
            case ROLE_REVOKE -> "roleEligibilityRevoke";
        };
        return catalogue.request(vocabularyId, UUID.randomUUID(), clock.instant(), centralNodeId);
    }

    /**
     * Constructs a request for one authenticated Satellite operation after the caller validates its node binding.
     *
     * @param operation fixed control operation
     * @param satelliteNodeId configured Satellite location already authenticated by the transport caller
     * @return one IU-less release-derived request
     * @throws NullPointerException if operation is absent
     * @throws IllegalArgumentException if the location is not configured for this Central
     */
    public net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest satelliteRequest(
            SatelliteControlOperation operation, String satelliteNodeId) {
        Objects.requireNonNull(operation, "operation");
        if (!trustedLocations.contains(satelliteNodeId) || centralNodeId.equals(satelliteNodeId)) {
            throw new IllegalArgumentException("Satellite location is not configured as a trusted control member");
        }
        return catalogue.request(operation.vocabularyId(), UUID.randomUUID(), clock.instant(), satelliteNodeId);
    }

    private RequestContextFacts resolveTrustedFacts(String contextId, AuthorisationRequestItem request) {
        Definition definition = catalogue.findByContextId(contextId).orElse(null);
        if (definition == null || definition.informationUnitRequired() || request == null
                || !trustedLocations.contains(request.associatedLocation()) || request.targetIU() != null
                || !request.dataSecurityRequirements().isEmpty()
                || !sameTopic(definition.concept(), request.targetIUConcept())
                || !sameTopic(definition.function(), request.requestedFunction())) {
            return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null, false);
        }
        return new RequestContextFacts(FactsStatus.VERIFIED, definition.concept(), definition.function(),
                request.associatedInstant(), request.associatedLocation(), false);
    }

    private static boolean sameTopic(Topic left, Topic right) {
        return left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }

    private static String requireNodeId(String value) {
        if (!validNodeId(value)) {
            throw new IllegalArgumentException("deployment node identity is malformed");
        }
        return value;
    }

    private static boolean validNodeId(String value) {
        return value != null && value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
    }
}