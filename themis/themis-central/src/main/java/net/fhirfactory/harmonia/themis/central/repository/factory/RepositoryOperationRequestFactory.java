/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository.factory;

import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
/**
 * Host-owned mapping from fixed Central repository operation kinds to registered trusted authorisation requests.
 * The factory must return only the context already established for that operation; it cannot treat a missing IU
 * reference, fact producer or registration as a wildcard that grants management authority.
 */
@FunctionalInterface
public interface RepositoryOperationRequestFactory {
    /**
     * Builds the request envelope for a fixed operation; trusted request facts are resolved later by Core.
     *
     * @param operation closed Central management operation
     * @return request bound to the operation's host-registered context
     * @throws IllegalStateException if the operation has no registered trusted context
     */
    AuthorisationRequest create(RepositoryOperation operation);
}