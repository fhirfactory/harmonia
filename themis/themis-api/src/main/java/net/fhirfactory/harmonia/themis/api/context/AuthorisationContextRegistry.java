/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.context;

import java.util.Optional;

/** Registers and resolves expected host-owned authorisation questions. */
public interface AuthorisationContextRegistry {
    /** Adds a context before governed operations become available. */
    void register(AuthorisationContext context);

    /** Finds the immutable registered context by identifier. */
    Optional<AuthorisationContext> find(String contextId);
}