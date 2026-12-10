/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Bounded optional origin and half-open time filters for committed Logging events. */
public record LogEventQuery(UUID originatingNodeId, Instant fromInclusive, Instant toExclusive) {
    /** Requires at least one bounded filter and a complete non-empty time interval when time is selected. */
    public LogEventQuery {
        if (originatingNodeId == null && fromInclusive == null && toExclusive == null) {
            throw new IllegalArgumentException("at least one origin or time filter is required");
        }
        if ((fromInclusive == null) != (toExclusive == null)) {
            throw new IllegalArgumentException("time filtering requires both inclusive start and exclusive end");
        }
        if (originatingNodeId != null && originatingNodeId.version() != 4) {
            throw new IllegalArgumentException("originatingNodeId must be an opaque UUIDv4");
        }
        if (fromInclusive != null && !Objects.requireNonNull(fromInclusive, "fromInclusive")
                .isBefore(Objects.requireNonNull(toExclusive, "toExclusive"))) {
            throw new IllegalArgumentException("time interval must be non-empty and ordered");
        }
    }
}