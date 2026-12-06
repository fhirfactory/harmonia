/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.passport;


import net.fhirfactory.harmonia.model.core.security.passport.Passport;

/** Safe durable Passport lifecycle error. */
public final class PassportLedgerException extends RuntimeException {
    public PassportLedgerException(String message) {
        super(message);
    }

    public PassportLedgerException(String message, Throwable cause) {
        super(message, cause);
    }
}