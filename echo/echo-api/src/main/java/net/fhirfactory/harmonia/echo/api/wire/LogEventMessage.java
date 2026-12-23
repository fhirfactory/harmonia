/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.wire;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** Typed wire envelope for an operational LogEvent. */
public record LogEventMessage(LogEvent event) implements LogWireMessage {
    /** Rejects an absent event before encoding. */
    public LogEventMessage {
        Objects.requireNonNull(event, "event");
    }
}