/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.privacy;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** Independently checks the closed LogEvent representation, trusted origin and supported event-time window. */
public final class ContextualLogEventValidator implements LogEventValidator {
    private final UUID expectedOriginatingNodeId;
    private final LogEventTimeWindow eventTimeWindow;

    /** Binds one privacy boundary to its provisioned opaque UUIDv4 origin. */
    public ContextualLogEventValidator(UUID expectedOriginatingNodeId) {
        this(expectedOriginatingNodeId, Clock.systemUTC());
    }

    /** Binds origin and event-time validation to one trusted boundary identity and clock. */
    public ContextualLogEventValidator(UUID expectedOriginatingNodeId, Clock clock) {
        this.expectedOriginatingNodeId = Objects.requireNonNull(expectedOriginatingNodeId,
                "expectedOriginatingNodeId");
        this.eventTimeWindow = new LogEventTimeWindow(Objects.requireNonNull(clock, "clock"));
        if (!OpaqueIdentifierPolicy.isSafe(expectedOriginatingNodeId)) {
            throw new IllegalArgumentException("expectedOriginatingNodeId must be a safe opaque UUIDv4");
        }
    }

    /** Rejects absent, foreign-origin or implausibly timed candidates without retaining or echoing their content. */
    @Override
    public PrivacyValidation validate(LogEvent event) {
        if (event == null || !expectedOriginatingNodeId.equals(event.originatingNodeId())
                || !OpaqueIdentifierPolicy.isSafe(event.eventId())
                || !OpaqueIdentifierPolicy.isSafe(event.originatingNodeId())
                || event.eventId().equals(event.originatingNodeId())
                || !eventTimeWindow.accepts(event.occurredAt())) {
            return PrivacyValidation.rejected();
        }
        return PrivacyValidation.safeResult();
    }
}