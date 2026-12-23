/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * FHIR primitive carrying its declared lexical type, exact lexical value, and optional primitive metadata.
 * A value-less occurrence is permitted only when extension metadata supplies child content.
 * @param type FHIR primitive lexical domain
 * @param lexicalValue exact supplied lexical representation, or {@code null} for an extension-only occurrence
 * @param metadata primitive identifier and extensions, required when {@code lexicalValue} is {@code null}
 */
public record PrimitiveValue(PrimitiveType type, String lexicalValue, PrimitiveMetadata metadata)
        implements DataValue {
    private static final Pattern DECIMAL = Pattern.compile("^-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?$");
    private static final Pattern ID = Pattern.compile("^[A-Za-z0-9.-]{1,64}$");
    private static final Pattern INTEGER = Pattern.compile("^(?:0|[-+]?[1-9][0-9]*)$");
    private static final Pattern UNSIGNED_INTEGER = Pattern.compile("^(?:0|[1-9][0-9]*)$");
    private static final Pattern POSITIVE_INTEGER = Pattern.compile("^[1-9][0-9]*$");
    private static final Pattern CODE = Pattern.compile("^[^\\s]+(?: [^\\s]+)*$");

    /** Validates the lexical value according to its declared primitive domain.
     * @param type FHIR primitive lexical domain
     * @param lexicalValue exact supplied lexical representation, or {@code null} for an extension-only occurrence
     * @param metadata primitive identifier and extensions
     * @throws NullPointerException if {@code type} is {@code null}
     * @throws IllegalArgumentException if the value violates its primitive format or a valueless occurrence lacks an
     *         extension child
     */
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

    /** Creates a primitive without metadata; therefore a lexical value is required.
     * @param type FHIR primitive lexical domain
     * @param lexicalValue exact supplied lexical representation
     * @throws IllegalArgumentException if the lexical form is invalid
     */
    public PrimitiveValue(PrimitiveType type, String lexicalValue) {
        this(type, lexicalValue, null);
    }

    /** Reads this value as a boolean without changing its retained lexical form.
     * @return parsed boolean, or empty for an extension-only primitive
     * @throws IllegalStateException if this value is not of type {@link PrimitiveType#BOOLEAN}
     */
    public Optional<Boolean> booleanValue() {
        requireType(PrimitiveType.BOOLEAN);
        return lexicalValue == null ? Optional.empty() : Optional.of(Boolean.parseBoolean(lexicalValue));
    }

    /** Reads this value as an integer.
     * @return parsed integer, or empty for an extension-only primitive
     * @throws IllegalStateException if this value is not of type {@link PrimitiveType#INTEGER}
     */
    public Optional<Integer> integerValue() {
        requireType(PrimitiveType.INTEGER);
        return lexicalValue == null ? Optional.empty() : Optional.of(Integer.parseInt(lexicalValue));
    }

    /** Reads this value as an exact decimal.
     * @return parsed decimal, or empty for an extension-only primitive
     * @throws IllegalStateException if this value is not of type {@link PrimitiveType#DECIMAL}
     */
    public Optional<BigDecimal> decimalValue() {
        requireType(PrimitiveType.DECIMAL);
        return lexicalValue == null ? Optional.empty() : Optional.of(new BigDecimal(lexicalValue));
    }

    /** Converts a complete day-precision date primitive to {@link LocalDate}.
     * @return date value, or empty for an extension-only or partial-precision date
     * @throws IllegalStateException if this value is not of type {@link PrimitiveType#DATE}
     */
    public Optional<LocalDate> dateValue() {
        requireType(PrimitiveType.DATE);
        return lexicalValue == null ? Optional.empty() : new FhirDate(lexicalValue).toLocalDate();
    }

    /** Converts a representable full date-time primitive to {@link OffsetDateTime}.
     * @return parsed value, or empty for an extension-only or non-representable dateTime
     * @throws IllegalStateException if this value is not of type {@link PrimitiveType#DATETIME}
     */
    public Optional<OffsetDateTime> dateTimeValue() {
        requireType(PrimitiveType.DATETIME);
        return lexicalValue == null ? Optional.empty() : new FhirDateTime(lexicalValue).toOffsetDateTime();
    }

    /** Converts a representable time primitive to {@link LocalTime}.
     * @return parsed value, or empty for an extension-only or non-representable time
     * @throws IllegalStateException if this value is not of type {@link PrimitiveType#TIME}
     */
    public Optional<LocalTime> timeValue() {
        requireType(PrimitiveType.TIME);
        return lexicalValue == null ? Optional.empty() : new FhirTime(lexicalValue).toLocalTime();
    }

    /** Prevents typed conversion accessors from interpreting a value in the wrong lexical domain.
     * @param expected required primitive type for the accessor
     * @throws IllegalStateException if this value's declared type differs from {@code expected}
     */
    private void requireType(PrimitiveType expected) {
        if (type != expected) {
            throw new IllegalStateException("Cannot read " + type + " as " + expected);
        }
    }

    /** Applies the lexical and value constraints associated with each FHIR primitive type.
     * @param type declared primitive domain
     * @param value non-null lexical representation to validate
     * @throws IllegalArgumentException if the text is invalid for {@code type} or exceeds the supported Java range
     */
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