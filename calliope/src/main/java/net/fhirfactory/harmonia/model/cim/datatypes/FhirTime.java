package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** FHIR time primitive retaining fractional precision and possible leap-second notation. */
public record FhirTime(String value, PrimitiveMetadata metadata) implements DataValue {
    private static final Pattern FORMAT = Pattern.compile(
            "^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d|60)(?:\\.(\\d+))?$");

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

    public FhirTime(String value) {
        this(value, null);
    }

    public TemporalPrecision precision() {
        return value.contains(".") ? TemporalPrecision.FRACTION : TemporalPrecision.SECOND;
    }

    public int fractionDigits() {
        Matcher matcher = FORMAT.matcher(value);
        return matcher.matches() ? fractionDigits(matcher) : 0;
    }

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

    private static int fractionDigits(Matcher matcher) {
        return matcher.group(4) == null ? 0 : matcher.group(4).length();
    }

    private static int fractionNanos(String fraction) {
        if (fraction == null) {
            return 0;
        }
        return Integer.parseInt((fraction + "000000000").substring(0, 9));
    }
}