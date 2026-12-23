/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.valuesets;

/** Allowlisted component labels for operational diagnostics; arbitrary logger names are never copied to LogEvents. */
public enum LogComponent {
    APPLICATION,
    ECHO_SATELLITE,
    ECHO_CENTRAL,
    THEMIS,
    KYBERNETES,
    HARMONIA_CORE
}