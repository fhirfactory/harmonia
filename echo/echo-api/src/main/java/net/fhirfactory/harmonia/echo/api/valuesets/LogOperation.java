/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.valuesets;

/** Predefined operational actions that can be recorded without copying free-form message or exception text. */
public enum LogOperation {
    APPLICATION_EVENT,
    EVENT_ADMISSION,
    EVENT_FORWARD,
    EVENT_ACKNOWLEDGEMENT,
    PERSISTENCE_WRITE,
    RETRIEVAL_QUERY,
    BOOTSTRAP,
    SHUTDOWN,
    RECOVERY
}