/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

/** Indicates the effective historical interval or matching result count exceeds configured query breadth limits. */
public final class LogEventQueryTooBroadException extends RuntimeException {
    /** Creates a fixed limit outcome without including request criteria, result content or PHI. */
    public LogEventQueryTooBroadException() {
        super("Logging query exceeds the configured breadth bound");
    }
}