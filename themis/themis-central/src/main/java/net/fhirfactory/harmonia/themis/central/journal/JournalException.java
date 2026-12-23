/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.journal;

/**
 * Checked failure to establish durable Bootstrap/Recovery occurrence evidence. The exception prevents progression
 * when append or replay integrity cannot be confirmed; its message and cause must not contain credentials, HMAC key
 * material or sensitive request values.
 */
public final class JournalException extends Exception {
    /**
     * Creates a journal failure without retaining a lower-level cause.
     *
     * @param message safe description of the journal operation failure
     */
    public JournalException(String message) {
        super(message);
    }

    /**
     * Creates a journal failure while preserving its underlying I/O or integrity cause.
     *
     * @param message safe description of the journal operation failure
     * @param cause underlying storage, cryptographic or encoding failure
     */
    public JournalException(String message, Throwable cause) {
        super(message, cause);
    }
}