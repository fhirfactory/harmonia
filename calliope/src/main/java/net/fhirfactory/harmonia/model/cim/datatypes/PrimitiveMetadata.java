package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/** Metadata attached to a present FHIR primitive even when its value is absent. */
public record PrimitiveMetadata(String id, List<Extension> extensions) {
    public PrimitiveMetadata {
        extensions = Checks.list(extensions, "extensions");
        if (id == null && extensions.isEmpty()) {
            throw new IllegalArgumentException("Primitive metadata must contain an id or extension");
        }
    }
}