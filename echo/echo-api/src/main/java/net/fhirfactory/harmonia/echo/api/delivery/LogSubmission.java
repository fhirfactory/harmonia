/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.delivery;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Event plus the exact caller-visible result at its severity-specific delivery boundary. */
public record LogSubmission(LogEvent event, DeliveryOutcome outcome) {
    /** Requires a complete event/result pair without collapsing pending delivery into persistence status. */
    public LogSubmission {
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(outcome, "outcome");
    }
}