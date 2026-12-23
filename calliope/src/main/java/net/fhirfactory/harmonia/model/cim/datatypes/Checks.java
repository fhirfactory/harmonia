/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Internal validation helpers for FHIR datatype fields and primitive-metadata alignment. */
final class Checks {
    private static final Pattern OCCURRENCE_KEY = Pattern.compile("^([A-Za-z][A-Za-z0-9]*)\\[(0|[1-9][0-9]*)]$");

    /** Prevents construction of a utility class. */
    private Checks() {
    }

    /** Describes one scalar primitive field for metadata validation.
     * @param name field name used by FHIR primitive metadata
     * @param value field value, possibly absent
     * @return scalar-field descriptor
     */
    static PrimitiveField scalar(String name, Object value) {
        return new PrimitiveField(name, value, false);
    }

    /** Describes a repeated primitive field and its ordered values.
     * @param name field name used by FHIR primitive metadata
     * @param values repeated primitive values
     * @return repeated-field descriptor
     */
    static PrimitiveField repeated(String name, List<?> values) {
        return new PrimitiveField(name, values, true);
    }

    /** Ensures each primitive metadata key identifies a declared value occurrence and has required extension data.
     * @param metadata element metadata containing primitive metadata
     * @param primitiveFields primitive scalar and repeated fields available on the element
     * @throws NullPointerException if {@code metadata} is {@code null}
     * @throws IllegalArgumentException if a metadata key is unknown, has an invalid occurrence index, or describes an
     *         absent primitive without an extension
     */
    static void validatePrimitiveMetadata(ElementMetadata metadata, PrimitiveField... primitiveFields) {
        Objects.requireNonNull(metadata, "metadata");
        Map<String, PrimitiveField> fields = new HashMap<>();
        for (PrimitiveField field : primitiveFields) {
            fields.put(field.name(), field);
        }
        metadata.primitiveMetadata().forEach((key, primitiveMetadata) -> {
            Matcher occurrence = OCCURRENCE_KEY.matcher(key);
            if (occurrence.matches()) {
                PrimitiveField field = fields.get(occurrence.group(1));
                if (field == null || !field.repeated()) {
                    throw new IllegalArgumentException("Primitive metadata key does not identify a repeated field: " + key);
                }
                int index;
                try {
                    index = Integer.parseInt(occurrence.group(2));
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Primitive metadata occurrence index is too large: " + key,
                            exception);
                }
                List<?> values = (List<?>) field.value();
                if (index >= values.size()) {
                    throw new IllegalArgumentException("Primitive metadata occurrence is out of bounds: " + key);
                }
                if (values.get(index) == null && primitiveMetadata.extensions().isEmpty()) {
                    throw new IllegalArgumentException("A value-less primitive occurrence requires an extension: " + key);
                }
                return;
            }
            PrimitiveField field = fields.get(key);
            if (field == null || field.repeated()) {
                throw new IllegalArgumentException("Primitive metadata key does not identify a scalar field: " + key);
            }
            if (field.value() == null && primitiveMetadata.extensions().isEmpty()) {
                throw new IllegalArgumentException("A value-less primitive requires an extension: " + key);
            }
        });
    }

    /** Tests whether a field has a primitive value or extension-only primitive metadata.
     * @param value field value
     * @param field field name
     * @param metadata element metadata
     * @return {@code true} when the value or associated primitive extension exists
     */
    static boolean exists(Object value, String field, ElementMetadata metadata) {
        if (value != null) {
            return true;
        }
        PrimitiveMetadata primitiveMetadata = metadata.primitiveMetadata().get(field);
        return primitiveMetadata != null && !primitiveMetadata.extensions().isEmpty();
    }

    /** Returns an immutable copy of a non-null repeated datatype list.
     * @param values source list
     * @param name field name used in validation errors
     * @param <T> list element type
     * @return immutable copy preserving occurrence order
     * @throws NullPointerException if the list is {@code null}
     * @throws IllegalArgumentException if the list contains {@code null}
     */
    static <T> List<T> list(List<T> values, String name) {
        Objects.requireNonNull(values, name);
        if (values.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(name + " must not contain null values");
        }
        return List.copyOf(values);
    }

    /** Requires non-null, non-blank lexical text.
     * @param value text to validate
     * @param name field name used in validation errors
     * @return the unchanged value
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IllegalArgumentException if {@code value} is blank
     */
    static String nonBlank(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    /** Copies a repeated primitive list while permitting null occurrences only when aligned extension metadata exists.
     * @param values primitive values in occurrence order
     * @param name primitive field name
     * @param metadata element metadata carrying occurrence extensions
     * @param <T> primitive type
     * @return immutable occurrence-ordered copy
     * @throws NullPointerException if list or metadata is {@code null}
     * @throws IllegalArgumentException if a null occurrence lacks its indexed extension metadata
     */
    static <T> List<T> primitiveList(List<T> values, String name, ElementMetadata metadata) {
        Objects.requireNonNull(values, name);
        Objects.requireNonNull(metadata, "metadata");
        List<T> copy = new ArrayList<>(values);
        for (int index = 0; index < copy.size(); index++) {
            if (copy.get(index) == null) {
                PrimitiveMetadata occurrence = metadata.primitiveMetadata().get(name + "[" + index + "]");
                if (occurrence == null || occurrence.extensions().isEmpty()) {
                    throw new IllegalArgumentException(
                            "Null " + name + " occurrence requires aligned extension metadata");
                }
            }
        }
        return Collections.unmodifiableList(copy);
    }

    /** Metadata-validation view of one primitive field and its occurrence form.
     * @param name primitive field name
     * @param value scalar value or repeated-value list
     * @param repeated whether the field has indexed occurrences
     */
    record PrimitiveField(String name, Object value, boolean repeated) {
        /** Validates the descriptor shape for a repeated primitive field.
         * @param name primitive field name
         * @param value scalar value or repeated-value list
         * @param repeated whether the field has indexed occurrences
         * @throws IllegalArgumentException if a repeated field is not represented by a list
         */
        PrimitiveField {
            Objects.requireNonNull(name, "name");
            if (repeated && !(value instanceof List<?>)) {
                throw new IllegalArgumentException("Repeated primitive field must be a list: " + name);
            }
        }
    }
}