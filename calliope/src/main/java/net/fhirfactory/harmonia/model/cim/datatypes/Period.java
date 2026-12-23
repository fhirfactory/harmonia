/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Locale;

/**
 * A temporal interval with optional FHIR dateTime bounds; partial-precision bounds retain their represented ranges.
 * @param start inclusive lower bound, when present
 * @param end inclusive upper bound, when present
 * @param metadata element identifiers and extensions
 */
public record Period(FhirDateTime start, FhirDateTime end, ElementMetadata metadata) implements DataValue {
    private static final DateTimeFormatter FHIR_DATE_TIME = new DateTimeFormatterBuilder()
            .appendPattern("uuuu-MM-dd'T'HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .appendOffsetId()
            .toFormatter(Locale.ROOT);
    /** Normalizes metadata and rejects empty or reversed intervals.
     * @param start inclusive lower bound, when present
     * @param end inclusive upper bound, when present
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if both bounds and child metadata are absent, or start follows end
     */
    public Period {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("start", start), Checks.scalar("end", end));
        if (start == null && end == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Period is not a valid FHIR element (ele-1)");
        }
        if (start != null && end != null && reversed(start, end)) {
            throw new IllegalArgumentException("start must not be after end");
        }
    }

    /** Creates a period from FHIR-precision dateTime bounds without explicit element metadata.
     * @param start inclusive lower bound, or {@code null} if unbounded
     * @param end inclusive upper bound, or {@code null} if unbounded
     * @return validated period
     * @throws IllegalArgumentException if both bounds are absent or their order is invalid
     */
    public static Period of(FhirDateTime start, FhirDateTime end) {
        return new Period(start, end, ElementMetadata.empty());
    }

    /** Creates a period from complete offset date-times, preserving their offsets and seconds precision.
     * @param start inclusive lower bound, or {@code null} if unbounded
     * @param end inclusive upper bound, or {@code null} if unbounded
     * @throws IllegalArgumentException if both bounds are absent or the interval is reversed
     */
    public Period(OffsetDateTime start, OffsetDateTime end) {
        this(start == null ? null : new FhirDateTime(FHIR_DATE_TIME.format(start)),
                end == null ? null : new FhirDateTime(FHIR_DATE_TIME.format(end)), ElementMetadata.empty());
    }

    /** Determines whether the represented start interval is strictly after the represented end interval.
     * Date-only partial-precision bounds are compared by their covered calendar ranges; any time-bearing bound uses
     * its precision-aware temporal boundaries.
     * @param start inclusive lower bound
     * @param end inclusive upper bound
     * @return {@code true} when no represented start/end pair can satisfy the interval ordering
     */
    private static boolean reversed(FhirDateTime start, FhirDateTime end) {
        if (!start.hasTime() && !end.hasTime()) {
            return start.earliestCalendarDate().isAfter(end.latestCalendarDate());
        }
        return start.lowBoundary().compareTo(end.highBoundaryExclusive()) >= 0;
    }
}