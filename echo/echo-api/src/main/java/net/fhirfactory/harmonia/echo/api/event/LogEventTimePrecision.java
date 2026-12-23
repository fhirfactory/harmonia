/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.event;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Defines the microsecond timestamp representation shared by LogEvent, PostgreSQL and JDBC.
 * Query bounds are rounded upward to the next representable instant so PostgreSQL's half-open comparisons remain
 * equivalent to the nanosecond-precision API interval; event timestamps are never silently rounded at admission.
 */
public final class LogEventTimePrecision {
    private static final int NANOS_PER_MICROSECOND = 1_000;

    private LogEventTimePrecision() {
    }

    /** Truncates a source clock reading to the precision retained by PostgreSQL {@code timestamptz}. */
    public static Instant truncateToMicroseconds(Instant instant) {
        return Objects.requireNonNull(instant, "instant").truncatedTo(ChronoUnit.MICROS);
    }

    /**
     * Maps an arbitrary half-open API bound to the least PostgreSQL microsecond not earlier than that bound.
     *
     * @throws ArithmeticException if rounding upward would exceed the {@link Instant} range
     */
    public static Instant ceilingToMicroseconds(Instant instant) {
        Objects.requireNonNull(instant, "instant");
        Instant floor = instant.truncatedTo(ChronoUnit.MICROS);
        return floor.equals(instant) ? floor : floor.plus(1, ChronoUnit.MICROS);
    }

    /** Reports whether a timestamp survives PostgreSQL storage without precision loss. */
    public static boolean isMicrosecondAligned(Instant instant) {
        return instant != null && instant.getNano() % NANOS_PER_MICROSECOND == 0;
    }

    /**
     * Converts an exactly representable event time into a timezone-explicit JDBC value.
     *
     * @throws IllegalArgumentException when the event time would be altered by PostgreSQL storage
     */
    public static OffsetDateTime toUtcOffsetDateTime(Instant instant) {
        Objects.requireNonNull(instant, "instant");
        if (!isMicrosecondAligned(instant)) {
            throw new IllegalArgumentException("LogEvent time is not representable at PostgreSQL precision");
        }
        return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}