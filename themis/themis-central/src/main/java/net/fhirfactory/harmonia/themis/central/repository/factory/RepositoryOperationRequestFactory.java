/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository.factory;

import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;

import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
/** Host-owned source for registered, trusted repository-operation facts. */
@FunctionalInterface
public interface RepositoryOperationRequestFactory {
    /** Builds only a registered local check; missing IU facts must remain fail-closed. */
    AuthorisationRequest create(RepositoryOperation operation);
}