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

/** Lossless FHIR dateTime primitive retaining partial precision and its lexical offset. */
public record FhirDateTime(String value, PrimitiveMetadata metadata) implements DataValue {
    private static final Pattern FORMAT = Pattern.compile(
            "^(\\d{4})(?:-(\\d{2})(?:-(\\d{2}))?)?(?:T(\\d{2}):(\\d{2}):(\\d{2})(?:\\.(\\d+))?(Z|[+-]\\d{2}:\\d{2})?)?$");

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

    public FhirDateTime(String value) {
        this(value, null);
    }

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

    public int fractionDigits() {
        Matcher matcher = FORMAT.matcher(value);
        return matcher.matches() && matcher.group(7) != null ? matcher.group(7).length() : 0;
    }

    public boolean hasTime() {
        return value.indexOf('T') >= 0;
    }

    public Optional<ZoneOffset> offset() {
        Matcher matcher = FORMAT.matcher(value);
        if (!matcher.matches() || matcher.group(8) == null) {
            return Optional.empty();
        }
        return Optional.of(parseOffset(matcher.group(8)));
    }

    public Optional<OffsetDateTime> toOffsetDateTime() {
        if (!hasTime() || value.contains(":60") || fractionDigits() > 9) {
            return Optional.empty();
        }
        return Optional.of(OffsetDateTime.parse(value));
    }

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

    LocalDate earliestCalendarDate() {
        Matcher matcher = FORMAT.matcher(value);
        matcher.matches();
        return LocalDate.of(Integer.parseInt(matcher.group(1)),
                matcher.group(2) == null ? 1 : Integer.parseInt(matcher.group(2)),
                matcher.group(3) == null ? 1 : Integer.parseInt(matcher.group(3)));
    }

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

    private static TemporalBoundary boundary(LocalDateTime dateTime, ZoneOffset offset, boolean leapSecond,
            BigDecimal fraction) {
        return new TemporalBoundary(dateTime.toEpochSecond(offset), leapSecond, fraction);
    }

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

    private static int fractionalNanos(String fraction) {
        if (fraction == null) {
            return 0;
        }
        return Integer.parseInt((fraction + "000000000").substring(0, 9));
    }

    private static ZoneOffset parseOffset(String value) {
        ZoneOffset offset = ZoneOffset.of(value);
        if (Math.abs(offset.getTotalSeconds()) > 14 * 60 * 60) {
            throw new IllegalArgumentException("FHIR time-zone offset must not exceed 14 hours");
        }
        return offset;
    }

    record TemporalBoundary(long epochSecond, boolean leapSecond, BigDecimal fraction)
            implements Comparable<TemporalBoundary> {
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