/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.security;

/** Safe fail-closed result that carries no Passport, identity, request-fact or policy detail. */
public final class EchoOperationDeniedException extends RuntimeException {
    /** Creates a fixed message for denied, indeterminate or unavailable Themis decisions. */
    public EchoOperationDeniedException() {
        super("Themis did not establish the required Echo operation permit");
    }
}