package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.regex.Pattern;

/** A typed primitive retaining its exact lexical form and optional primitive extensions. */
public record PrimitiveValue(PrimitiveType type, String lexicalValue, PrimitiveMetadata metadata)
        implements DataValue {
    private static final Pattern DECIMAL = Pattern.compile("^-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?$");
    private static final Pattern ID = Pattern.compile("^[A-Za-z0-9.-]{1,64}$");
    private static final Pattern INTEGER = Pattern.compile("^(?:0|[-+]?[1-9][0-9]*)$");
    private static final Pattern UNSIGNED_INTEGER = Pattern.compile("^(?:0|[1-9][0-9]*)$");
    private static final Pattern POSITIVE_INTEGER = Pattern.compile("^[1-9][0-9]*$");
    private static final Pattern CODE = Pattern.compile("^[^\\s]+(?: [^\\s]+)*$");

    public PrimitiveValue {
        java.util.Objects.requireNonNull(type, "type");
        if (lexicalValue == null) {
            if (metadata == null) {
                throw new IllegalArgumentException("A value-less primitive requires metadata");
            }
            if (metadata.extensions().isEmpty()) {
                throw new IllegalArgumentException("A value-less primitive requires an extension child (ele-1)");
            }
        } else {
            validate(type, lexicalValue);
        }
    }

    public PrimitiveValue(PrimitiveType type, String lexicalValue) {
        this(type, lexicalValue, null);
    }

    public Optional<Boolean> booleanValue() {
        requireType(PrimitiveType.BOOLEAN);
        return lexicalValue == null ? Optional.empty() : Optional.of(Boolean.parseBoolean(lexicalValue));
    }

    public Optional<Integer> integerValue() {
        requireType(PrimitiveType.INTEGER);
        return lexicalValue == null ? Optional.empty() : Optional.of(Integer.parseInt(lexicalValue));
    }

    public Optional<BigDecimal> decimalValue() {
        requireType(PrimitiveType.DECIMAL);
        return lexicalValue == null ? Optional.empty() : Optional.of(new BigDecimal(lexicalValue));
    }

    public Optional<LocalDate> dateValue() {
        requireType(PrimitiveType.DATE);
        return lexicalValue == null ? Optional.empty() : new FhirDate(lexicalValue).toLocalDate();
    }

    public Optional<OffsetDateTime> dateTimeValue() {
        requireType(PrimitiveType.DATETIME);
        return lexicalValue == null ? Optional.empty() : new FhirDateTime(lexicalValue).toOffsetDateTime();
    }

    public Optional<LocalTime> timeValue() {
        requireType(PrimitiveType.TIME);
        return lexicalValue == null ? Optional.empty() : new FhirTime(lexicalValue).toLocalTime();
    }

    private void requireType(PrimitiveType expected) {
        if (type != expected) {
            throw new IllegalStateException("Cannot read " + type + " as " + expected);
        }
    }

    private static void validate(PrimitiveType type, String value) {
        try {
            switch (type) {
                case BOOLEAN -> {
                    if (!value.equals("true") && !value.equals("false")) {
                        throw new IllegalArgumentException("Invalid boolean primitive");
                    }
                }
                case INTEGER -> {
                    if (!INTEGER.matcher(value).matches()) {
                        throw new IllegalArgumentException("Invalid FHIR integer primitive");
                    }
                    Integer.parseInt(value);
                }
                case DECIMAL -> {
                    if (!DECIMAL.matcher(value).matches()) {
                        throw new IllegalArgumentException("Invalid FHIR decimal primitive");
                    }
                    new BigDecimal(value);
                }
                case CODE -> {
                    if (!CODE.matcher(value).matches()) {
                        throw new IllegalArgumentException("Invalid FHIR code primitive");
                    }
                }
                case URI -> {
                    Checks.nonBlank(value, "uri");
                    URI.create(value);
                }
                case URL -> {
                    Checks.nonBlank(value, "url");
                    if (!URI.create(value).isAbsolute()) {
                        throw new IllegalArgumentException("FHIR url must be absolute");
                    }
                }
                case CANONICAL -> new Canonical(value);
                case ID -> {
                    if (!ID.matcher(value).matches()) {
                        throw new IllegalArgumentException("Invalid FHIR id primitive");
                    }
                }
                case OID -> {
                    if (!value.matches("^urn:oid:[0-2](?:\\.(?:0|[1-9][0-9]*))+$")) {
                        throw new IllegalArgumentException("Invalid FHIR oid primitive");
                    }
                }
                case UUID -> {
                    if (!value.matches("^urn:uuid:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")) {
                        throw new IllegalArgumentException("Invalid FHIR uuid primitive");
                    }
                }
                case DATE -> new FhirDate(value);
                case DATETIME -> new FhirDateTime(value);
                case INSTANT -> new FhirInstant(value);
                case TIME -> new FhirTime(value);
                case POSITIVE_INT -> {
                    if (!POSITIVE_INTEGER.matcher(value).matches()) {
                        throw new IllegalArgumentException("Invalid positiveInt primitive");
                    }
                    int number = Integer.parseInt(value);
                    if (number < 1) {
                        throw new IllegalArgumentException("positiveInt must be greater than zero");
                    }
                }
                case UNSIGNED_INT -> {
                    if (!UNSIGNED_INTEGER.matcher(value).matches()) {
                        throw new IllegalArgumentException("Invalid unsignedInt primitive");
                    }
                    int number = Integer.parseInt(value);
                    if (number < 0) {
                        throw new IllegalArgumentException("unsignedInt must not be negative");
                    }
                }
                case STRING -> {
                    // Any string, including the empty string, is valid.
                }
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid " + type + " primitive: " + value, exception);
        }
    }
}