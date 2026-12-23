/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Projects only allowlisted typed Logging fields into a bounded JSON response. */
final class LogEventJsonWriter {
    private LogEventJsonWriter() {
    }

    static String write(List<RetrievedLogEvent> events) {
        Objects.requireNonNull(events, "events");
        String rows = events.stream().map(LogEventJsonWriter::event).collect(Collectors.joining(","));
        return "{\"events\":[" + rows + "]}";
    }

    private static String event(RetrievedLogEvent retrieved) {
        var event = retrieved.event();
        return "{\"eventId\":" + quote(event.eventId().toString())
                + ",\"originatingNodeId\":" + quote(event.originatingNodeId().toString())
                + ",\"occurredAt\":" + quote(event.occurredAt().toString())
                + ",\"severity\":" + quote(event.severity().name())
                + ",\"component\":" + quote(event.component().name())
                + ",\"operation\":" + quote(event.operation().name())
                + ",\"classification\":" + quote(event.classification().name())
                + ",\"sourceProvenance\":" + quote(retrieved.sourceProvenance().name()) + "}";
    }

    private static String quote(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}