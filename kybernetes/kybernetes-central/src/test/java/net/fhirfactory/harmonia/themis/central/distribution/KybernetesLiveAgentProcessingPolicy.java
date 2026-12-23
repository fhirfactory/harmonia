/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.agent.control.KybernetesAgentProcessingPolicy;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import net.fhirfactory.harmonia.kybernetes.central.security.HostLocalThemisAuthorisationLiveIT;

/** Test-host-owned processing context reused from the existing Themis live authorization integration. */
public final class KybernetesLiveAgentProcessingPolicy implements KybernetesAgentProcessingPolicy {
    private static final String CONTEXT = HostLocalThemisAuthorisationLiveIT.HOSTED_WORK_CONTEXT;
    private static final Topic CONCEPT = HostLocalThemisAuthorisationLiveIT.HOSTED_WORK_CONCEPT;
    private static final String ECHO_LOCATION = "Harmonia.Echo";

    /** Registers existing host and release-governed infrastructure contexts before the test Satellite starts. */
    @Override
    public void registerContexts(AuthorisationContextRegistry registry) {
        infrastructureOperations().registerContexts(registry);
        registry.register(new AuthorisationContext(CONTEXT, CONCEPT,
                AuthorisationDictionary.CHANGE_FUNCTION, false));
    }

    /** Supplies independently checked source facts for exact release-governed Echo infrastructure operations. */
    @Override
    public AuthorisationContextFactsSource additionalRequestFacts() {
        return new InfrastructureOperationFacts(infrastructureOperations(), Clock.systemUTC(),
                Duration.ofSeconds(15));
    }

    /** Returns the existing release-governed Themis infrastructure operation catalogue for Echo integration. */
    public static InfrastructureOperationCatalogue infrastructureOperations() {
        CanonicalJsonCodec jsonCodec = new CanonicalJsonCodec();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(jsonCodec);
        PolicyValidator validator = new PolicyValidator();
        return new InfrastructureOperationCatalogue(new AuthorisationDictionaryGenerator(
                jsonCodec, repositoryCodec, validator));
    }

    /** Adds one test-only Role for the three exact Echo admission and acknowledgement operations. */
    public static PolicyRepositoryContent candidate(PolicyRepositoryContent foundation) {
        java.util.Objects.requireNonNull(foundation, "foundation");
        PolicyRepositoryContent kybernetes = HostLocalThemisAuthorisationLiveIT.policy();
        TemporalBoundary time = TemporalBoundary.universal();
        LocationBoundary location = LocationBoundary.universal();
        List<AuthorisationConcern> concerns = new java.util.ArrayList<>();
        List<AuthorisationPrivilege> privileges = new java.util.ArrayList<>();
        for (String operationId : List.of(AuthorisationDictionary.ECHO_SYNC_ADMISSION_OPERATION,
                AuthorisationDictionary.ECHO_ASYNC_ADMISSION_OPERATION,
                AuthorisationDictionary.ECHO_ACKNOWLEDGEMENT_OPERATION)) {
            var operation = infrastructureOperations().find(operationId).orElseThrow();
            TopicMask concept = TopicMask.fromCanonicalExpression(operation.concept().getCanonicalNameWithVersion(),
                    false);
            TopicMask function = TopicMask.fromCanonicalExpression(operation.function().getCanonicalNameWithVersion(),
                    false);
            concerns.add(new AuthorisationConcern(List.of(concept), List.of(function), time, location,
                    List.of(TopicMask.all())));
            privileges.add(new AuthorisationPrivilege(List.of(concept), List.of(function), time, location));
        }
        AuthorisationProfileItem item = new AuthorisationProfileItem("echo-ack-live-test",
                "Echo sender admission and Central acknowledgement integration test", concerns, privileges,
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        AuthorisationProfile profile = new AuthorisationProfile("echo-ack-live-test-profile",
                "Echo acknowledgement integration test", List.of(item.id()), List.of());

        Map<String, NamedPolicy> policies = new HashMap<>(foundation.policies());
        policies.putAll(kybernetes.policies());
        policies.put("echo-ack-live-test-policy", new NamedPolicy("echo-ack-live-test-policy",
                "Echo acknowledgement integration test"));
        Map<String, AuthorisationProfileItem> items = new HashMap<>(foundation.profileItems());
        items.putAll(kybernetes.profileItems());
        items.put(item.id(), item);
        Map<String, AuthorisationProfile> profiles = new HashMap<>(foundation.profiles());
        profiles.putAll(kybernetes.profiles());
        profiles.put(profile.id(), profile);
        Map<String, Role> roles = new HashMap<>(foundation.roles());
        roles.putAll(kybernetes.roles());
        roles.put("role.echo-operator", new Role("role.echo-operator", "Echo acknowledgement test service",
                List.of(item.id()), List.of(profile.id())));
        Map<String, net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope> retrievalScopes =
                new HashMap<>(foundation.roleRetrievalScopes());
        retrievalScopes.putAll(kybernetes.roleRetrievalScopes());
        return new PolicyRepositoryContent(kybernetes.softwareRelease(), policies, items, profiles, roles,
                retrievalScopes);
    }

    /** Builds the same governed host-work request for normal and startup-ingress work classes. */
    @Override
    public AuthorisationRequest request(ProcessingWorkClass workClass, Instant evaluatedAt) {
        if (workClass != ProcessingWorkClass.NORMAL && workClass != ProcessingWorkClass.INGRESS) {
            throw new IllegalArgumentException("test provider permits only normal or ingress work");
        }
        AuthorisationRequestItem item = new AuthorisationRequestItem(CONCEPT, List.of(), null,
                AuthorisationDictionary.CHANGE_FUNCTION, evaluatedAt, KybernetesOperationCatalogue.hostLocation());
        return new AuthorisationRequest(UUID.randomUUID(), CONTEXT, List.of(item));
    }

    private static final class InfrastructureOperationFacts implements AuthorisationContextFactsSource {
        private final InfrastructureOperationCatalogue operations;
        private final Clock clock;
        private final Duration maximumRequestAge;

        private InfrastructureOperationFacts(InfrastructureOperationCatalogue operations, Clock clock,
                                             Duration maximumRequestAge) {
            this.operations = operations;
            this.clock = clock;
            this.maximumRequestAge = maximumRequestAge;
        }

        @Override
        public RequestContextFacts resolve(String registeredContextId, AuthorisationRequestItem request) {
            if (registeredContextId == null || request == null || request.associatedInstant() == null) {
                return invalidFacts();
            }
            Instant requestedAt = request.associatedInstant();
            if (Duration.between(requestedAt, clock.instant()).abs().compareTo(maximumRequestAge) > 0) {
                return invalidFacts();
            }
            if (registeredContextId.equals(CONTEXT)) {
                if (!KybernetesOperationCatalogue.hostLocation().equals(request.associatedLocation())) {
                    return invalidFacts();
                }
                return new RequestContextFacts(FactsStatus.VERIFIED, CONCEPT,
                        AuthorisationDictionary.CHANGE_FUNCTION, requestedAt,
                        KybernetesOperationCatalogue.hostLocation(), false);
            }
            var definition = operations.findByContextId(registeredContextId).orElse(null);
            if (definition == null || !ECHO_LOCATION.equals(request.associatedLocation())) {
                return invalidFacts();
            }
            return new RequestContextFacts(FactsStatus.VERIFIED, definition.concept(), definition.function(),
                    requestedAt, ECHO_LOCATION, definition.informationUnitRequired());
        }

        private static RequestContextFacts invalidFacts() {
            return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null);
        }
    }
}