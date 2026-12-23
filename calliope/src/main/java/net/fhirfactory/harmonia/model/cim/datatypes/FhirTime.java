/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * FHIR time-of-day primitive retaining fractional-second precision and leap-second notation.
 * @param value time text with seconds and optional fractional digits
 * @param metadata metadata associated with the primitive value
 */
public record FhirTime(String value, PrimitiveMetadata metadata) implements DataValue {
    private static final Pattern FORMAT = Pattern.compile(
            "^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d|60)(?:\\.(\\d+))?$");

    /** Validates the time-of-day lexical form and fractional precision.
     * @param value time text with seconds and optional fractional digits
     * @param metadata metadata associated with the primitive value
     * @throws IllegalArgumentException if the time fields or lexical form are invalid
     */
    public FhirTime {
        Checks.nonBlank(value, "value");
        Matcher matcher = FORMAT.matcher(value);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid FHIR time: " + value);
        }
        if (fractionDigits(matcher) > 0) {
            fractionNanos(matcher.group(4));
        }
    }

    /** Creates a time without primitive metadata.
     * @param value time text with seconds and optional fractional digits
     * @throws IllegalArgumentException if the time fields or lexical form are invalid
     */
    public FhirTime(String value) {
        this(value, null);
    }

    /** Returns whether the value contains fractional seconds.
     * @return second or fractional-second precision
     */
    public TemporalPrecision precision() {
        return value.contains(".") ? TemporalPrecision.FRACTION : TemporalPrecision.SECOND;
    }

    /** Returns the number of fractional digits retained in the lexical value.
     * @return digit count, or zero when no fraction is present
     */
    public int fractionDigits() {
        Matcher matcher = FORMAT.matcher(value);
        return matcher.matches() ? fractionDigits(matcher) : 0;
    }

    /** Converts the value when Java's {@link LocalTime} can represent its seconds and fraction.
     * @return converted time, or empty for leap seconds or fractions beyond nanosecond precision
     */
    public Optional<LocalTime> toLocalTime() {
        Matcher matcher = FORMAT.matcher(value);
        matcher.matches();
        if ("60".equals(matcher.group(3)) || fractionDigits(matcher) > 9) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalTime.of(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)), fractionNanos(matcher.group(4))));
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException("Invalid FHIR time: " + value, exception);
        }
    }

    /** Counts the fractional digits in a successful time match.
     * @param matcher successful match of {@link #FORMAT}
     * @return count of fraction digits, or zero when absent
     */
    private static int fractionDigits(Matcher matcher) {
        return matcher.group(4) == null ? 0 : matcher.group(4).length();
    }

    /** Projects a lexical fraction onto Java's nine-digit nanosecond field.
     * The original value retains any additional digits for round-tripping.
     * @param fraction fractional digits, or {@code null} when absent
     * @return nanosecond projection using at most the first nine digits
     */
    private static int fractionNanos(String fraction) {
        if (fraction == null) {
            return 0;
        }
        return Integer.parseInt((fraction + "000000000").substring(0, 9));
    }
}