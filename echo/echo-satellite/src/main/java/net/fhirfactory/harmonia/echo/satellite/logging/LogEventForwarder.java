/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.logging;

import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Contract for severity-aware forwarding; synchronous implementations return only after correlated acceptance. */
@FunctionalInterface
public interface LogEventForwarder {
    /**
     * Applies local privacy and Themis gates, then follows the event's fixed severity delivery contract.
     *
     * @param event source-constructed event
     * @return accepted or pending result; non-success states remain explicit
     */
    DeliveryOutcome forward(LogEvent event);
}