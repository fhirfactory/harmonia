package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Lossless FHIR date primitive, including year and year-month precision. */
public record FhirDate(String value, PrimitiveMetadata metadata) implements DataValue {
    private static final Pattern FORMAT = Pattern.compile("^(\\d{4})(?:-(\\d{2})(?:-(\\d{2}))?)?$");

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

    public FhirDate(String value) {
        this(value, null);
    }

    private static void validateYear(String value) {
        if (Integer.parseInt(value) < 1) {
            throw new IllegalArgumentException("FHIR date year must be greater than zero");
        }
        java.time.Year.of(Integer.parseInt(value));
    }

    public TemporalPrecision precision() {
        return value.length() == 4 ? TemporalPrecision.YEAR
                : value.length() == 7 ? TemporalPrecision.MONTH : TemporalPrecision.DAY;
    }

    public Optional<LocalDate> toLocalDate() {
        return precision() == TemporalPrecision.DAY
                ? Optional.of(LocalDate.parse(value)) : Optional.empty();
    }
}