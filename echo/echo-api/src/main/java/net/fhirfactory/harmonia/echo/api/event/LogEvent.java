/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.api.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;

/**
 * Structured operational evidence made only from permitted typed fields. It deliberately has no message, arbitrary
 * attributes, Throwable, FHIR payload, security token or caller-rendered object field. UUID identities must be opaque
 * technical identifiers established by the emitting runtime. Normal application code uses {@link LogEventFactory#create};
 * direct construction is package-private, while the named trusted restoration path marks records as non-source.
 */
public final class LogEvent {
    private final UUID eventId;
    private final UUID originatingNodeId;
    private final Instant occurredAt;
    private final LogSeverity severity;
    private final LogComponent component;
    private final LogOperation operation;
    private final LogClassification classification;
    private final UUID correlationId;
    private final boolean sourceCreated;

    /** Package-only construction for the safe source factory and the bounded wire decoder. */
    LogEvent(UUID eventId, UUID originatingNodeId, Instant occurredAt, LogSeverity severity,
             LogComponent component, LogOperation operation, LogClassification classification,
             UUID correlationId, boolean sourceCreated) {
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.originatingNodeId = Objects.requireNonNull(originatingNodeId, "originatingNodeId");
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt");
        this.severity = Objects.requireNonNull(severity, "severity");
        this.component = Objects.requireNonNull(component, "component");
        this.operation = Objects.requireNonNull(operation, "operation");
        this.classification = Objects.requireNonNull(classification, "classification");
        this.correlationId = Objects.requireNonNull(correlationId, "correlationId");
        this.sourceCreated = sourceCreated;
        requireOpaqueUuid(eventId, "eventId");
        requireOpaqueUuid(originatingNodeId, "originatingNodeId");
        requireOpaqueUuid(correlationId, "correlationId");
        if (eventId.equals(originatingNodeId) || eventId.equals(correlationId)
                || originatingNodeId.equals(correlationId)) {
            throw new IllegalArgumentException("LogEvent identifiers must be distinct");
        }
    }

    /** Returns the factory-generated event identity used for ACK and persistence correlation. */
    public UUID eventId() {
        return eventId;
    }

    /** Returns the configured opaque source node identity. */
    public UUID originatingNodeId() {
        return originatingNodeId;
    }

    /** Returns the trusted source clock timestamp. */
    public Instant occurredAt() {
        return occurredAt;
    }

    /** Returns the supported severity fixed to a delivery domain. */
    public LogSeverity severity() {
        return severity;
    }

    /** Returns the allowlisted component label. */
    public LogComponent component() {
        return component;
    }

    /** Returns the predefined operation classification. */
    public LogOperation operation() {
        return operation;
    }

    /** Returns the predefined diagnostic outcome classification. */
    public LogClassification classification() {
        return classification;
    }

    /** Returns the factory-generated opaque correlation identity. */
    public UUID correlationId() {
        return correlationId;
    }

    /** Identifies records created at application source rather than restored from trusted transport or storage. */
    public boolean sourceCreated() {
        return sourceCreated;
    }

    /** Compares only the eight typed, permitted event fields. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LogEvent event)) {
            return false;
        }
        return eventId.equals(event.eventId) && originatingNodeId.equals(event.originatingNodeId)
                && occurredAt.equals(event.occurredAt) && severity == event.severity && component == event.component
                && operation == event.operation && classification == event.classification
                && correlationId.equals(event.correlationId);
    }

    /** Hashes only the eight typed, permitted event fields. */
    @Override
    public int hashCode() {
        return Objects.hash(eventId, originatingNodeId, occurredAt, severity, component, operation,
                classification, correlationId);
    }

    /** Produces a safe typed-field representation with no free text, exception or caller-rendered object data. */
    @Override
    public String toString() {
        return "LogEvent[eventId=" + eventId + ", originatingNodeId=" + originatingNodeId
                + ", occurredAt=" + occurredAt + ", severity=" + severity.name()
                + ", component=" + component.name() + ", operation=" + operation.name()
                + ", classification=" + classification.name() + ", correlationId=" + correlationId + "]";
    }

    /** Restricts identifiers to random UUIDv4 values rather than deterministic encodings of business data. */
    private static void requireOpaqueUuid(UUID value, String field) {
        if (value.version() != 4) {
            throw new IllegalArgumentException(field + " must be a random opaque UUIDv4");
        }
    }
}