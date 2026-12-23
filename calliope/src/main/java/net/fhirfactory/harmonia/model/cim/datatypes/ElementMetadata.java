package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;
import java.util.Map;

/** FHIR Element metadata, including primitive metadata aligned to field occurrences. */
public record ElementMetadata(
        String id,
        List<Extension> extensions,
        List<Extension> modifierExtensions,
        Map<String, PrimitiveMetadata> primitiveMetadata) {
    public ElementMetadata {
        extensions = Checks.list(extensions, "extensions");
        modifierExtensions = Checks.list(modifierExtensions, "modifierExtensions");
        primitiveMetadata = Map.copyOf(primitiveMetadata);
        primitiveMetadata.forEach((key, value) -> {
            Checks.nonBlank(key, "primitiveMetadata key");
            if (value == null) {
                throw new IllegalArgumentException("primitiveMetadata values must not be null");
            }
        });
    }

    public static ElementMetadata empty() {
        return EmptyHolder.EMPTY;
    }

    public boolean hasChildContent() {
        return !extensions.isEmpty() || !modifierExtensions.isEmpty() || !primitiveMetadata.isEmpty();
    }

    private static final class EmptyHolder {
        private static final ElementMetadata EMPTY = new ElementMetadata(null, List.of(), List.of(), Map.of());
    }
}