package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

/** FHIR instant with mandatory date, seconds, offset, and retained fraction precision. */
public record FhirInstant(String value, PrimitiveMetadata metadata) implements DataValue {
    public FhirInstant {
        FhirDateTime dateTime = new FhirDateTime(value);
        if (!dateTime.hasTime() || !dateTime.value().substring(11).contains(":")) {
            throw new IllegalArgumentException("FHIR instant requires a full date-time and offset");
        }
        if (dateTime.precision() != TemporalPrecision.SECOND
                && dateTime.precision() != TemporalPrecision.FRACTION) {
            throw new IllegalArgumentException("FHIR instant requires second precision");
        }
    }

    public FhirInstant(String value) {
        this(value, null);
    }

    public TemporalPrecision precision() {
        return value.contains(".") ? TemporalPrecision.FRACTION : TemporalPrecision.SECOND;
    }

    public int fractionDigits() {
        return new FhirDateTime(value).fractionDigits();
    }

    public ZoneOffset offset() {
        return new FhirDateTime(value).offset().orElseThrow();
    }

    public Optional<OffsetDateTime> toOffsetDateTime() {
        return new FhirDateTime(value).toOffsetDateTime();
    }
}