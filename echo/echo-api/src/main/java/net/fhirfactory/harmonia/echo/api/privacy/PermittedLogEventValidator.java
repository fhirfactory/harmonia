/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.privacy;

import java.time.Clock;
import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** Independently checks the closed typed event representation at a disclosure boundary. */
public final class PermittedLogEventValidator implements LogEventValidator {
    private final LogEventTimeWindow eventTimeWindow;

    /** Uses the trusted system clock and supported Logging event-time bounds. */
    public PermittedLogEventValidator() {
        this(Clock.systemUTC());
    }

    /** Uses a supplied trusted clock to make disclosure-boundary validation reproducible. */
    public PermittedLogEventValidator(Clock clock) {
        this.eventTimeWindow = new LogEventTimeWindow(Objects.requireNonNull(clock, "clock"));
    }

    /** Rejects absent or temporally implausible records; typed fields are constrained by the LogEvent model. */
    @Override
    public PrivacyValidation validate(LogEvent event) {
        return event == null || !OpaqueIdentifierPolicy.isSafe(event.eventId())
                || !OpaqueIdentifierPolicy.isSafe(event.originatingNodeId())
                || event.eventId().equals(event.originatingNodeId())
                || !eventTimeWindow.accepts(event.occurredAt())
                ? PrivacyValidation.rejected() : PrivacyValidation.safeResult();
    }
}