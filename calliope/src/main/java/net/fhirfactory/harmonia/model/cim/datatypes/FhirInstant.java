/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

/**
 * FHIR instant with a complete date-time, seconds, and timezone offset while retaining lexical fraction precision.
 * @param value valid full FHIR date-time with seconds and offset
 * @param metadata metadata associated with the primitive value
 */
public record FhirInstant(String value, PrimitiveMetadata metadata) implements DataValue {
    /** Validates the complete instant form and its required offset and precision.
     * @param value full FHIR date-time including seconds and timezone offset
     * @param metadata metadata associated with the primitive value
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IllegalArgumentException if the date-time is partial or lacks required instant precision/offset
     */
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

    /** Creates an instant without primitive metadata.
     * @param value full FHIR date-time including seconds and timezone offset
     * @throws IllegalArgumentException if the value is not a valid complete instant
     */
    public FhirInstant(String value) {
        this(value, null);
    }

    /** Returns whether the lexical instant includes fractional seconds.
     * @return second or fractional-second precision
     */
    public TemporalPrecision precision() {
        return value.contains(".") ? TemporalPrecision.FRACTION : TemporalPrecision.SECOND;
    }

    /** Returns the number of decimal digits retained for fractional seconds.
     * @return fractional digit count, or zero when no fraction is present
     */
    public int fractionDigits() {
        return new FhirDateTime(value).fractionDigits();
    }

    /** Returns the timezone offset specified by this instant.
     * @return required offset
     */
    public ZoneOffset offset() {
        return new FhirDateTime(value).offset().orElseThrow();
    }

    /** Converts the instant to the Java offset date-time type when its precision is representable.
     * @return parsed value, or empty if the lexical precision cannot be represented
     */
    public Optional<OffsetDateTime> toOffsetDateTime() {
        return new FhirDateTime(value).toOffsetDateTime();
    }
}