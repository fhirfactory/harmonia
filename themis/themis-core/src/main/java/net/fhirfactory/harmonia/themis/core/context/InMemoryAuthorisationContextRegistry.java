/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.context;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
/**
 * Thread-safe in-memory host registry for immutable authorisation contexts. Concurrent map operations make
 * registration and lookup safe across request threads; a repeated exact registration is harmless, while
 * binding an existing identifier to different selectors fails instead of changing the meaning of in-flight
 * requests. This registry is process-local configuration, not durable authority or policy storage.
 */
public final class InMemoryAuthorisationContextRegistry implements AuthorisationContextRegistry {
    private final ConcurrentMap<String, AuthorisationContext> contexts = new ConcurrentHashMap<>();

    /**
     * Adds the first definition for an identifier or accepts an exact duplicate without changing its meaning.
     *
     * @param context expected operation context to register
     * @throws NullPointerException if context is {@code null}
     * @throws IllegalStateException if the identifier is already bound to different concept/function values
     */
    @Override
    public void register(AuthorisationContext context) {
        Objects.requireNonNull(context, "context");
        contexts.compute(context.id(), (id, current) -> {
            if (current == null || sameExactContext(current, context)) {
                return context;
            }
            throw new IllegalStateException("authorisation context identifier is already registered differently");
        });
    }

    /**
     * Looks up one immutable context; blank and unknown identifiers are represented as absent.
     *
     * @param contextId host registration identifier
     * @return the registered context, or empty for null, blank or unknown identifiers
     */
    @Override
    public Optional<AuthorisationContext> find(String contextId) {
        if (contextId == null || contextId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(contexts.get(contextId));
    }

    private static boolean sameExactContext(AuthorisationContext left, AuthorisationContext right) {
        return left.id().equals(right.id())
                && sameTopic(left.expectedConcept(), right.expectedConcept())
                && sameTopic(left.expectedFunction(), right.expectedFunction())
                && left.informationUnitRequired() == right.informationUnitRequired();
    }

    private static boolean sameTopic(Topic left, Topic right) {
        return left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }
}