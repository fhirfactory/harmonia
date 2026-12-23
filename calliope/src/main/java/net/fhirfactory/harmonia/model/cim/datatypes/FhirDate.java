/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * FHIR date primitive retaining its lexical form and its year, month, or day precision.
 * @param value valid FHIR date text with year, optional month, and optional day
 * @param metadata metadata associated with the primitive value
 */
public record FhirDate(String value, PrimitiveMetadata metadata) implements DataValue {
    private static final Pattern FORMAT = Pattern.compile("^(\\d{4})(?:-(\\d{2})(?:-(\\d{2}))?)?$");

    /** Validates the calendar form while preserving partial precision.
     * @param value valid FHIR date text
     * @param metadata metadata associated with the primitive value
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IllegalArgumentException if the lexical form or calendar date is invalid
     */
    public FhirDate {
        Checks.nonBlank(value, "value");
        Matcher matcher = FORMAT.matcher(value);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid FHIR date: " + value);
        }
        try {
            validateYear(matcher.group(1));
            if (matcher.group(2) != null) {
                int month = Integer.parseInt(matcher.group(2));
                if (matcher.group(3) != null) {
                    LocalDate.of(Integer.parseInt(matcher.group(1)), month,
                            Integer.parseInt(matcher.group(3)));
                } else {
                    java.time.YearMonth.of(Integer.parseInt(matcher.group(1)), month);
                }
            }
        } catch (DateTimeException | NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid FHIR date: " + value, exception);
        }
    }

    /** Creates a date without primitive metadata.
     * @param value valid FHIR date text
     * @throws IllegalArgumentException if the lexical form or calendar date is invalid
     */
    public FhirDate(String value) {
        this(value, null);
    }

    /** Enforces FHIR's positive calendar-year constraint.
     * @param value four-digit year text from the matched date
     * @throws IllegalArgumentException if the year is less than one
     */
    private static void validateYear(String value) {
        if (Integer.parseInt(value) < 1) {
            throw new IllegalArgumentException("FHIR date year must be greater than zero");
        }
        java.time.Year.of(Integer.parseInt(value));
    }

    /** Returns the precision present in the lexical value.
     * @return year, month, or day precision
     */
    public TemporalPrecision precision() {
        return value.length() == 4 ? TemporalPrecision.YEAR
                : value.length() == 7 ? TemporalPrecision.MONTH : TemporalPrecision.DAY;
    }

    /** Converts a complete day-precision date to the Java calendar representation.
     * @return the full date, or empty for year-only and year-month values
     */
    public Optional<LocalDate> toLocalDate() {
        return precision() == TemporalPrecision.DAY
                ? Optional.of(LocalDate.parse(value)) : Optional.empty();
    }
}