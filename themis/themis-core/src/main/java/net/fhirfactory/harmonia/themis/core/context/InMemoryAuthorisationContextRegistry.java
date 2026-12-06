/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.context;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;

/** Thread-safe immutable-after-registration context registry for one JVM host. */
public final class InMemoryAuthorisationContextRegistry implements AuthorisationContextRegistry {
    private final ConcurrentMap<String, AuthorisationContext> contexts = new ConcurrentHashMap<>();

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
                && sameTopic(left.expectedFunction(), right.expectedFunction());
    }

    private static boolean sameTopic(Topic left, Topic right) {
        return left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }
}