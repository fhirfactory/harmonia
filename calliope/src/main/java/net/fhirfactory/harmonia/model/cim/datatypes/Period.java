package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Locale;

/** A temporal interval with optional FHIR-precision bounds. */
public record Period(FhirDateTime start, FhirDateTime end, ElementMetadata metadata) implements DataValue {
    private static final DateTimeFormatter FHIR_DATE_TIME = new DateTimeFormatterBuilder()
            .appendPattern("uuuu-MM-dd'T'HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .appendOffsetId()
            .toFormatter(Locale.ROOT);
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

    public static Period of(FhirDateTime start, FhirDateTime end) {
        return new Period(start, end, ElementMetadata.empty());
    }

    public Period(OffsetDateTime start, OffsetDateTime end) {
        this(start == null ? null : new FhirDateTime(FHIR_DATE_TIME.format(start)),
                end == null ? null : new FhirDateTime(FHIR_DATE_TIME.format(end)), ElementMetadata.empty());
    }

    private static boolean reversed(FhirDateTime start, FhirDateTime end) {
        if (!start.hasTime() && !end.hasTime()) {
            return start.earliestCalendarDate().isAfter(end.latestCalendarDate());
        }
        return start.lowBoundary().compareTo(end.highBoundaryExclusive()) >= 0;
    }
}