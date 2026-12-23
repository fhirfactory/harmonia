/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.event;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;

/**
 * Creates source-safe LogEvents from bounded classifications and host-established node identity. Event identities are
 * generated locally; callers cannot supply arbitrary message, object, exception or context content.
 */
public final class LogEventFactory {
    private final UUID originatingNodeId;
    private final Clock clock;

    /**
     * Binds event construction to one configured opaque node identity and trusted time source.
     *
     * @param originatingNodeId deployment UUID provisioned as non-identifying technical configuration
     * @param clock trusted source clock for event timestamps
     * @throws NullPointerException if either dependency is absent
     */
    public LogEventFactory(UUID originatingNodeId, Clock clock) {
        this.originatingNodeId = Objects.requireNonNull(originatingNodeId, "originatingNodeId");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!OpaqueIdentifierPolicy.isSafe(originatingNodeId)) {
            throw new IllegalArgumentException("originatingNodeId must be a safe provisioned opaque UUIDv4");
        }
    }

    /**
     * Constructs one event using only allowlisted typed diagnostics and a fresh opaque event identity.
     *
     * @param severity supported level determining its delivery contract
     * @param component allowlisted subsystem label
     * @param operation predefined operation classification
     * @param classification predefined safe outcome classification
     * @return source-constructed event without arbitrary text or caller-selected event identifiers
     */
    public LogEvent create(LogSeverity severity, LogComponent component, LogOperation operation,
                           LogClassification classification) {
        UUID eventId = OpaqueIdentifierPolicy.generate();
        return new LogEvent(eventId, originatingNodeId,
                LogEventTimePrecision.truncateToMicroseconds(clock.instant()), severity, component,
                operation, classification, true);
    }

    /**
     * Restores a typed record from an already-governed wire or persistence boundary; application sources should use
     * {@link #create} so identifiers are generated locally rather than supplied as business data.
     */
    public static LogEvent restoreTrusted(UUID eventId, UUID originatingNodeId, Instant occurredAt,
                                          LogSeverity severity, LogComponent component, LogOperation operation,
                                          LogClassification classification) {
        return new LogEvent(eventId, originatingNodeId, occurredAt, severity, component, operation,
                classification, false);
    }
}