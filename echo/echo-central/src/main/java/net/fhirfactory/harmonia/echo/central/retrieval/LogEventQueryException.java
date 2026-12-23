/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

/** Safe query failure without SQL, database, event or exception detail. */
public final class LogEventQueryException extends RuntimeException {
    /** Creates a fixed failure outcome suitable for boundary classification. */
    public LogEventQueryException() {
        super("Logging query could not be completed safely");
    }
}