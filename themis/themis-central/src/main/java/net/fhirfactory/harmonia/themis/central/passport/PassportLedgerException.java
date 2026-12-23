/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.passport;

/**
 * Runtime failure to establish durable Passport lifecycle or currency state. The ledger error withholds issuance,
 * renewal or revocation; messages and causes must not expose external identity evidence, token claims or secret key
 * material to routine diagnostics.
 */
public final class PassportLedgerException extends RuntimeException {
    /**
     * Creates a lifecycle persistence failure without an underlying cause.
     *
     * @param message safe operation-level explanation
     */
    public PassportLedgerException(String message) {
        super(message);
    }

    /**
     * Creates a lifecycle persistence failure while retaining its controlled diagnostic cause.
     *
     * @param message safe operation-level explanation
     * @param cause underlying JDBC or state-integrity failure
     */
    public PassportLedgerException(String message, Throwable cause) {
        super(message, cause);
    }
}