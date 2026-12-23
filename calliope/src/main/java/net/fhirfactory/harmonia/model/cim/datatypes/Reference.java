package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;
import java.util.Optional;

/** FHIR domain reference; it does not resolve or replace an HCIM InternalReference. */
public record Reference(String reference, String type, Identifier identifier, String display,
        ElementMetadata metadata) implements DataValue {
    public Reference {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("reference", reference),
                Checks.scalar("type", type), Checks.scalar("display", display));
        if (reference != null) {
            Checks.nonBlank(reference, "reference");
            if (!reference.startsWith("#")) {
                URI.create(reference);
            }
        }
        if (type != null) {
            URI.create(type);
        }
        if (!Checks.exists(reference, "reference", metadata) && identifier == null
                && !Checks.exists(display, "display", metadata) && metadata.extensions().isEmpty()) {
            throw new IllegalArgumentException("Reference must contain a designation or metadata");
        }
    }

    public Reference(String reference, String type, Identifier identifier, String display) {
        this(reference, type, identifier, display, ElementMetadata.empty());
    }

    public boolean isContainedBackReference() {
        return "#".equals(reference);
    }

    public Optional<String> containedId() {
        return reference != null && reference.startsWith("#") && reference.length() > 1
                ? Optional.of(reference.substring(1)) : Optional.empty();
    }
}