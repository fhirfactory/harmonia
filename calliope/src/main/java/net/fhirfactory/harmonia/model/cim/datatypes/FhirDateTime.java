/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * FHIR dateTime primitive preserving year/month/day or time precision, fractional digits, and the lexical offset.
 * Time-bearing values require a complete date and an offset; leap-second notation is retained lexically.
 * @param value FHIR dateTime text at supported precision
 * @param metadata metadata associated with the primitive value
 */
public record FhirDateTime(String value, PrimitiveMetadata metadata) implements DataValue {
    private static final Pattern FORMAT = Pattern.compile(
            "^(\\d{4})(?:-(\\d{2})(?:-(\\d{2}))?)?(?:T(\\d{2}):(\\d{2}):(\\d{2})(?:\\.(\\d+))?(Z|[+-]\\d{2}:\\d{2})?)?$");

    /** Validates calendar and time components without normalizing the supplied lexical value.
     * @param value FHIR dateTime text
     * @param metadata metadata associated with the primitive value
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IllegalArgumentException if the date, time, offset, or required full-date/offset combination is invalid
     */
    public FhirDateTime {
        Checks.nonBlank(value, "value");
        Matcher matcher = FORMAT.matcher(value);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid FHIR dateTime: " + value);
        }
        try {
            validateDate(matcher);
            if (matcher.group(4) != null) {
                if (matcher.group(3) == null) {
                    throw new IllegalArgumentException("FHIR dateTime with a time requires a full date");
                }
                if (matcher.group(8) == null) {
                    throw new IllegalArgumentException("FHIR dateTime with a time must have an offset");
                }
                int second = Integer.parseInt(matcher.group(6));
                if (second > 60) {
                    throw new IllegalArgumentException("Invalid FHIR second");
                }
                LocalTime.of(Integer.parseInt(matcher.group(4)), Integer.parseInt(matcher.group(5)),
                        Math.min(second, 59), fractionalNanos(matcher.group(7)));
                parseOffset(matcher.group(8));
            }
        } catch (DateTimeException | NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid FHIR dateTime: " + value, exception);
        }
    }

    /** Creates a dateTime without primitive metadata.
     * @param value FHIR dateTime text
     * @throws IllegalArgumentException if the lexical form or calendar/time components are invalid
     */
    public FhirDateTime(String value) {
        this(value, null);
    }

    /** Returns the precision represented by the date or time components.
     * @return year, month, day, second, or fractional-second precision
     */
    public TemporalPrecision precision() {
        if (!hasTime()) {
            return value.length() == 4 ? TemporalPrecision.YEAR
                    : value.length() == 7 ? TemporalPrecision.MONTH : TemporalPrecision.DAY;
        }
        if (value.contains(".")) {
            return TemporalPrecision.FRACTION;
        }
        return TemporalPrecision.SECOND;
    }

    /** Returns the number of fractional-second digits present in the lexical value.
     * @return digit count, or zero when no fractional part is present
     */
    public int fractionDigits() {
        Matcher matcher = FORMAT.matcher(value);
        return matcher.matches() && matcher.group(7) != null ? matcher.group(7).length() : 0;
    }

    /** Indicates whether the value contains a time component.
     * @return {@code true} when a time component follows the date
     */
    public boolean hasTime() {
        return value.indexOf('T') >= 0;
    }

    /** Returns the offset when the value contains one.
     * @return lexical UTC offset, or empty for a date-only value or a dateTime without an offset
     */
    public Optional<ZoneOffset> offset() {
        Matcher matcher = FORMAT.matcher(value);
        if (!matcher.matches() || matcher.group(8) == null) {
            return Optional.empty();
        }
        return Optional.of(parseOffset(matcher.group(8)));
    }

    /** Converts a representable full date-time to Java's offset-aware date-time type.
     * @return parsed value, or empty for date-only values, leap seconds, or fractions exceeding nanosecond precision
     */
    public Optional<OffsetDateTime> toOffsetDateTime() {
        if (!hasTime() || value.contains(":60") || fractionDigits() > 9) {
            return Optional.empty();
        }
        return Optional.of(OffsetDateTime.parse(value));
    }

    /** Returns the inclusive earliest instant represented by this value for interval comparisons.
     * @return lower comparison boundary, preserving leap-second and fractional ordering
     */
    TemporalBoundary lowBoundary() {
        Matcher matcher = FORMAT.matcher(value);
        matcher.matches();
        if (!hasTime()) {
            return boundary(earliestCalendarDate().atStartOfDay(), ZoneOffset.ofHours(14), false, BigDecimal.ZERO);
        }
        LocalDate date = earliestCalendarDate();
        int second = Integer.parseInt(matcher.group(6));
        LocalTime time = LocalTime.of(Integer.parseInt(matcher.group(4)), Integer.parseInt(matcher.group(5)),
                Math.min(second, 59));
        String fraction = matcher.group(7);
        BigDecimal fractionalSecond = fraction == null ? BigDecimal.ZERO : new BigDecimal("0." + fraction);
        return boundary(LocalDateTime.of(date, time), offset().orElseThrow(), second == 60, fractionalSecond);
    }

    /** Returns the exclusive upper boundary of the temporal value's represented precision.
     * @return first comparison boundary after this date/time precision interval
     */
    TemporalBoundary highBoundaryExclusive() {
        if (!hasTime()) {
            LocalDate nextPeriod = switch (precision()) {
                case YEAR -> earliestCalendarDate().plusYears(1);
                case MONTH -> earliestCalendarDate().plusMonths(1);
                case DAY -> earliestCalendarDate().plusDays(1);
                default -> throw new IllegalStateException("Date-only FHIR dateTime has unexpected precision");
            };
            return boundary(nextPeriod.atStartOfDay(), ZoneOffset.ofHours(-12), false, BigDecimal.ZERO);
        }
        TemporalBoundary point = lowBoundary();
        BigDecimal increment = fractionDigits() == 0 ? BigDecimal.ONE
                : BigDecimal.ONE.scaleByPowerOfTen(-fractionDigits());
        return new TemporalBoundary(point.epochSecond(), point.leapSecond(), point.fraction().add(increment));
    }

    /** Returns the first calendar date covered by the value's date precision.
     * @return earliest represented date
     */
    LocalDate earliestCalendarDate() {
        Matcher matcher = FORMAT.matcher(value);
        matcher.matches();
        return LocalDate.of(Integer.parseInt(matcher.group(1)),
                matcher.group(2) == null ? 1 : Integer.parseInt(matcher.group(2)),
                matcher.group(3) == null ? 1 : Integer.parseInt(matcher.group(3)));
    }

    /** Returns the last calendar date covered by the value's date precision.
     * @return latest represented date
     */
    LocalDate latestCalendarDate() {
        Matcher matcher = FORMAT.matcher(value);
        matcher.matches();
        if (matcher.group(2) == null) {
            return java.time.Year.of(Integer.parseInt(matcher.group(1))).atMonth(12).atEndOfMonth();
        }
        java.time.YearMonth month = java.time.YearMonth.of(Integer.parseInt(matcher.group(1)),
                Integer.parseInt(matcher.group(2)));
        return matcher.group(3) == null ? month.atEndOfMonth()
                : LocalDate.of(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                        Integer.parseInt(matcher.group(3)));
    }

    /** Converts local date-time fields into a comparison boundary without losing leap-second identity.
     * @param dateTime local calendar/time fields
     * @param offset lexical timezone offset
     * @param leapSecond whether the lexical second is the leap-second value
     * @param fraction fractional second at retained precision
     * @return comparable boundary carrying epoch, leap-second, and fraction components
     */
    private static TemporalBoundary boundary(LocalDateTime dateTime, ZoneOffset offset, boolean leapSecond,
            BigDecimal fraction) {
        return new TemporalBoundary(dateTime.toEpochSecond(offset), leapSecond, fraction);
    }

    /** Validates the date groups in a matched FHIR dateTime, including partial year/month forms.
     * @param matcher successful match containing year, optional month, and optional day groups
     * @throws IllegalArgumentException if the year is not positive or the calendar date is invalid
     */
    private static void validateDate(Matcher matcher) {
        int year = Integer.parseInt(matcher.group(1));
        if (year < 1) {
            throw new IllegalArgumentException("FHIR dateTime year must be greater than zero");
        }
        if (matcher.group(2) != null && matcher.group(3) != null) {
            LocalDate.of(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)));
        } else if (matcher.group(2) != null) {
            java.time.YearMonth.of(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
        } else {
            java.time.Year.of(year);
        }
    }

    /** Projects a lexical fraction onto Java's nine-digit nanosecond field.
     * The complete lexical precision remains in the source value for comparisons and round-tripping.
     * @param fraction fractional digits, or {@code null} when absent
     * @return nanosecond projection using at most the first nine digits
     */
    private static int fractionalNanos(String fraction) {
        if (fraction == null) {
            return 0;
        }
        return Integer.parseInt((fraction + "000000000").substring(0, 9));
    }

    /** Parses a timezone offset and applies FHIR's fourteen-hour maximum.
     * @param value lexical offset, including {@code Z} when applicable
     * @return parsed Java zone offset
     * @throws IllegalArgumentException if the offset is invalid or exceeds fourteen hours
     */
    private static ZoneOffset parseOffset(String value) {
        ZoneOffset offset = ZoneOffset.of(value);
        if (Math.abs(offset.getTotalSeconds()) > 14 * 60 * 60) {
            throw new IllegalArgumentException("FHIR time-zone offset must not exceed 14 hours");
        }
        return offset;
    }

    /** Comparable boundary retaining distinctions not representable by {@link java.time.Instant} alone.
     * @param epochSecond epoch second of the base time
     * @param leapSecond whether the represented second is a leap second
     * @param fraction fractional second used to retain lexical precision
     */
    record TemporalBoundary(long epochSecond, boolean leapSecond, BigDecimal fraction)
            implements Comparable<TemporalBoundary> {
        /** Compares chronological boundary position, including leap-second and fractional ordering.
         * @param other boundary to compare
         * @return negative, zero, or positive according to chronological ordering
         * @throws NullPointerException if {@code other} is {@code null}
         */
        @Override
        public int compareTo(TemporalBoundary other) {
            int seconds = Long.compare(epochSecond, other.epochSecond);
            if (seconds != 0) {
                return seconds;
            }
            int leap = Boolean.compare(leapSecond, other.leapSecond);
            return leap != 0 ? leap : fraction.compareTo(other.fraction);
        }
    }
}