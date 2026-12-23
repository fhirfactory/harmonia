/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.operational;

/** Payload-free essential and advisory Logging service evidence paths. */
public enum EchoOperationalPath {
    SYNCHRONOUS_DELIVERY,
    ASYNCHRONOUS_ADMISSION,
    PERSISTENCE,
    VIEWER_ADVISORY
}