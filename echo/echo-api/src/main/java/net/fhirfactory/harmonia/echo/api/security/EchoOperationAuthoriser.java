/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.security;

/** Host-facing boundary for requiring an existing Themis operation permit before an Echo action. */
@FunctionalInterface
public interface EchoOperationAuthoriser {
    /**
     * Requires an aggregate permit for the exact release-governed operation identifier.
     *
     * @param operationId operation from the generated Themis AuthorisationDictionary
     * @throws EchoOperationDeniedException if Themis cannot establish a permit
     */
    void requirePermit(String operationId);
}