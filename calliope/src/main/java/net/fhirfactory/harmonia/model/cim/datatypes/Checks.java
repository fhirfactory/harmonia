package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Checks {
    private static final Pattern OCCURRENCE_KEY = Pattern.compile("^([A-Za-z][A-Za-z0-9]*)\\[(0|[1-9][0-9]*)]$");

    private Checks() {
    }

    static PrimitiveField scalar(String name, Object value) {
        return new PrimitiveField(name, value, false);
    }

    static PrimitiveField repeated(String name, List<?> values) {
        return new PrimitiveField(name, values, true);
    }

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

    static boolean exists(Object value, String field, ElementMetadata metadata) {
        if (value != null) {
            return true;
        }
        PrimitiveMetadata primitiveMetadata = metadata.primitiveMetadata().get(field);
        return primitiveMetadata != null && !primitiveMetadata.extensions().isEmpty();
    }

    static <T> List<T> list(List<T> values, String name) {
        Objects.requireNonNull(values, name);
        if (values.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(name + " must not contain null values");
        }
        return List.copyOf(values);
    }

    static String nonBlank(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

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

    record PrimitiveField(String name, Object value, boolean repeated) {
        PrimitiveField {
            Objects.requireNonNull(name, "name");
            if (repeated && !(value instanceof List<?>)) {
                throw new IllegalArgumentException("Repeated primitive field must be a list: " + name);
            }
        }
    }
}