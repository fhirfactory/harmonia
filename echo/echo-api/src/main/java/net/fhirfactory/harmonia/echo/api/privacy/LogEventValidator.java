/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.privacy;

import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/**
 * Independent boundary contract for validating a structured event before console output, satellite admission,
 * Central acceptance or retrieval disclosure. Implementations must fail closed and must not echo rejected content.
 */
@FunctionalInterface
public interface LogEventValidator {
    /**
     * Checks one candidate at the boundary currently being protected.
     *
     * @param event structured candidate, possibly absent at an adapter boundary
     * @return safe positive or bounded rejection outcome
     */
    PrivacyValidation validate(LogEvent event);
}