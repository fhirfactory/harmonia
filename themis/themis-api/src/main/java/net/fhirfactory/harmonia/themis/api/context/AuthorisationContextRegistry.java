/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.context;

import java.util.Optional;
/**
 * Host-owned registry of immutable operation-intent contexts used to bind request identifiers to expected
 * concept/function selectors. Implementations should establish contexts before governed work is exposed;
 * unknown identifiers must remain distinguishable so authorisation can fail closed.
 */
public interface AuthorisationContextRegistry {
    /**
     * Registers a host-defined context for subsequent request validation. Implementations must not silently
     * substitute a different context under an existing identifier.
     *
     * @param context immutable expected operation context to register
     * @throws NullPointerException if the context is {@code null}
     * @throws IllegalStateException if the identifier is already bound to different context facts
     */
    void register(AuthorisationContext context);

    /**
     * Resolves the context that the host registered for a request identifier.
     *
     * @param contextId identifier supplied by the request envelope
     * @return registered context, or empty when no context is known
     */
    Optional<AuthorisationContext> find(String contextId);
}