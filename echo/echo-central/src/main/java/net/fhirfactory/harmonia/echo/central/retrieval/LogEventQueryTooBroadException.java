/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

/** Indicates a bounded query exceeded the configured result ceiling; no partial response is returned. */
public final class LogEventQueryTooBroadException extends RuntimeException {
    /** Creates a fixed limit outcome without including request criteria or result content. */
    public LogEventQueryTooBroadException() {
        super("Logging query exceeds the configured result bound");
    }
}