/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.operational;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Safe service outcome used for health assessment; it carries no LogEvent or patient payload. */
public record EchoOperationalObservation(EchoOperationalPath path, DeliveryOutcome outcome) {
    /** Requires a typed existing Echo outcome and path. */
    public EchoOperationalObservation {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(outcome, "outcome");
    }
}