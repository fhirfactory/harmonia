/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.vocabulary;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;

/**
 * Exposes release-governed infrastructure operations as host contexts and request envelopes. The catalogue has no
 * policy decision authority: Core still validates trusted context facts and adjudicates the current repository.
 */
public final class InfrastructureOperationCatalogue {
    private final Map<String, Definition> operations;

    /**
     * Captures the immutable operation inventory parsed and validated with the software-release vocabulary.
     *
     * @param generator governed definition parser and repository validator
     * @throws NullPointerException if the generator is {@code null}
     * @throws IllegalArgumentException if the governed inventory is malformed or incomplete
     */
    public InfrastructureOperationCatalogue(AuthorisationDictionaryGenerator generator) {
        Objects.requireNonNull(generator, "generator");
        this.operations = Collections.unmodifiableMap(new TreeMap<>(generator.loadDefaultInfrastructureOperations()));
        if (operations.isEmpty()) {
            throw new IllegalArgumentException("infrastructure operation inventory is empty");
        }
    }

    /**
     * Returns the release's operation definitions without allowing callers to mutate the governed inventory.
     *
     * @return immutable operation map keyed by the stable definition identifier
     */
    public Map<String, Definition> definitions() {
        return operations;
    }

    /**
     * Registers every operation's expected facts with the host's immutable context registry.
     *
     * @param registry host registry receiving the release-derived context definitions
     * @throws NullPointerException if the registry is {@code null}
     * @throws IllegalStateException if an identifier is already registered with different operation semantics
     */
    public void registerContexts(AuthorisationContextRegistry registry) {
        Objects.requireNonNull(registry, "registry");
        operations.values().forEach(operation -> registry.register(new AuthorisationContext(
                operation.contextId(), operation.concept(), operation.function(),
                operation.informationUnitRequired())));
    }

    /**
     * Creates an IU-less operation request using its governed concept, function and registered context.
     *
     * @param operationId stable operation identifier from the loaded release inventory
     * @param requestId request correlation identifier
     * @param at operation instant later compared with trusted host facts
     * @param location operation location later compared with trusted host facts
     * @return one-item request that contains no caller-supplied IU security labels
     * @throws NullPointerException if the request id, instant or location is absent
     * @throws IllegalArgumentException if the operation is unknown, IU-required, or location is blank
     */
    public AuthorisationRequest request(String operationId, UUID requestId, Instant at, String location) {
        Definition operation = operations.get(operationId);
        if (operation == null) {
            throw new IllegalArgumentException("operation is not present in the governed vocabulary");
        }
        if (operation.informationUnitRequired()) {
            throw new IllegalArgumentException("IU-required operation needs an explicit IU request builder");
        }
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(location, "location");
        if (location.isBlank()) {
            throw new IllegalArgumentException("location must not be blank");
        }
        AuthorisationRequestItem item = new AuthorisationRequestItem(
                operation.concept(), List.of(), null, operation.function(), at, location);
        return new AuthorisationRequest(requestId, operation.contextId(), List.of(item));
    }

    /**
     * Returns one release definition when present; unknown identifiers remain explicitly absent.
     *
     * @param operationId stable operation identifier
     * @return the matching definition, or empty for null, blank or unknown identifiers
     */
    public Optional<Definition> find(String operationId) {
        return operationId == null || operationId.isBlank()
                ? Optional.empty() : Optional.ofNullable(operations.get(operationId));
    }

    /**
     * Resolves one host context identifier back to its release-owned operation mapping.
     *
     * @param contextId registered application-context identifier
     * @return the matching definition, or empty for null, blank or unknown identifiers
     */
    public Optional<Definition> findByContextId(String contextId) {
        return contextId == null || contextId.isBlank() ? Optional.empty()
                : operations.values().stream().filter(operation -> operation.contextId().equals(contextId)).findFirst();
    }

    /** Immutable correspondence from a management operation to its governed Themis facts and source. */
    public record Definition(String id, String contextId, Topic concept, Topic function,
                             boolean informationUnitRequired, String source) {
        /**
         * Validates the operation identity and the release-owned fact mapping.
         *
         * @param id stable definition identifier
         * @param contextId host registration identity used by generated requests
         * @param concept governed Themis concept Topic
         * @param function governed Themis function Topic
         * @param informationUnitRequired whether a concrete IU must accompany the operation
         * @param source requirement or architectural source for the definition
         * @throws NullPointerException if a required value is absent
         * @throws IllegalArgumentException if an identifier or source is blank or malformed
         */
        public Definition {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(contextId, "contextId");
            Objects.requireNonNull(concept, "concept");
            Objects.requireNonNull(function, "function");
            Objects.requireNonNull(source, "source");
            if (!id.matches("[a-z][A-Za-z0-9]{0,63}")
                    || !contextId.matches("[a-z][A-Za-z0-9._-]{0,127}")
                    || source.isBlank()) {
                throw new IllegalArgumentException("infrastructure operation definition is malformed");
            }
        }
    }
}