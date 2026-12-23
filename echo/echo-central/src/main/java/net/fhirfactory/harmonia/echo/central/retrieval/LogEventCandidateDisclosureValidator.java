/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventTimeWindow;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;

/** Validates raw persisted columns before they are restored into a typed record that can be disclosed. */
public final class LogEventCandidateDisclosureValidator {
    private static final Set<String> SEVERITIES = names(LogSeverity.values());
    private static final Set<String> COMPONENTS = names(LogComponent.values());
    private static final Set<String> OPERATIONS = names(LogOperation.values());
    private static final Set<String> CLASSIFICATIONS = names(LogClassification.values());
    private final LogEventTimeWindow eventTimeWindow;

    /** Uses trusted system time and the supported event age/future-skew bounds. */
    public LogEventCandidateDisclosureValidator() {
        this(Clock.systemUTC());
    }

    /** Uses a trusted clock for deterministic boundary verification. */
    public LogEventCandidateDisclosureValidator(Clock clock) {
        this.eventTimeWindow = new LogEventTimeWindow(Objects.requireNonNull(clock, "clock"));
    }

    /** Rejects a candidate without echoing any raw column or diagnostic marker. */
    public void requireSafe(Candidate candidate) {
        if (candidate == null || !OpaqueIdentifierPolicy.isSafe(candidate.eventId())
                || !OpaqueIdentifierPolicy.isSafe(candidate.originatingNodeId())
                || candidate.eventId().equals(candidate.originatingNodeId())
                || !eventTimeWindow.accepts(candidate.occurredAt())
                || !permitted(SEVERITIES, candidate.severity())
                || !permitted(COMPONENTS, candidate.component())
                || !permitted(OPERATIONS, candidate.operation())
                || !permitted(CLASSIFICATIONS, candidate.classification())) {
            throw new LogEventDisclosureException();
        }
    }


    private static boolean permitted(Set<String> values, String candidate) {
        return candidate != null && values.contains(candidate);
    }

    private static <T extends Enum<T>> Set<String> names(T[] values) {
        return Arrays.stream(values).map(Enum::name).collect(Collectors.toUnmodifiableSet());
    }

    /** Raw, typed JDBC column values; enum columns remain strings until this validator accepts them. */
    public record Candidate(UUID eventId, UUID originatingNodeId, Instant occurredAt, String severity,
                            String component, String operation, String classification) {
    }
}