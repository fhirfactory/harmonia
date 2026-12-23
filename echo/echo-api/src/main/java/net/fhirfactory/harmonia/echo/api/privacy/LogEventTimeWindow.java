/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.privacy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Applies one trusted-clock age and future-skew window to operational event timestamps. */
public final class LogEventTimeWindow {
    public static final Duration MAXIMUM_EVENT_AGE = Duration.ofDays(366);
    public static final Duration MAXIMUM_FUTURE_SKEW = Duration.ofMinutes(5);

    private final Clock clock;
    private final Duration maximumAge;
    private final Duration maximumFutureSkew;

    /** Uses the supported Logging age and skew bounds with the supplied trusted clock. */
    public LogEventTimeWindow(Clock clock) {
        this(clock, MAXIMUM_EVENT_AGE, MAXIMUM_FUTURE_SKEW);
    }

    /** Allows an owning boundary to apply the same semantics with explicitly bounded deployment values. */
    public LogEventTimeWindow(Clock clock, Duration maximumAge, Duration maximumFutureSkew) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumAge = positive(maximumAge, "maximumAge");
        this.maximumFutureSkew = nonNegative(maximumFutureSkew, "maximumFutureSkew");
        if (this.maximumAge.compareTo(MAXIMUM_EVENT_AGE) > 0
                || this.maximumFutureSkew.compareTo(MAXIMUM_FUTURE_SKEW) > 0) {
            throw new IllegalArgumentException("Logging event time bounds exceed the supported maximum");
        }
    }

    /** Rejects absent, stale, implausibly future or uncheckable event times without exposing their values. */
    public boolean accepts(Instant occurredAt) {
        if (occurredAt == null) {
            return false;
        }
        try {
            Instant now = clock.instant();
            return !occurredAt.isBefore(now.minus(maximumAge))
                    && !occurredAt.isAfter(now.plus(maximumFutureSkew));
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static Duration positive(Duration value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return value;
    }

    private static Duration nonNegative(Duration value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isNegative()) {
            throw new IllegalArgumentException(field + " must not be negative");
        }
        return value;
    }
}