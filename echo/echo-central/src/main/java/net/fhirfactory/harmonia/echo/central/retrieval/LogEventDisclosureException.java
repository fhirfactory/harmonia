/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

/** Fixed, PHI-safe outcome for an untrusted or contextually invalid persisted candidate. */
public final class LogEventDisclosureException extends RuntimeException {
    /** Creates a safe disclosure-boundary failure without embedding candidate values. */
    public LogEventDisclosureException() {
        super("Logging response validation failed safely");
    }
}