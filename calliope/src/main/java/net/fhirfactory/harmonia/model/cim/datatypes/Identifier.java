package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;

/** Identifier keeps issuer system and lexical value separate, including leading zeroes. */
public record Identifier(IdentifierUse use, CodeableConcept type, String system, String value,
        Period period, Reference assigner, ElementMetadata metadata) implements DataValue {
    public Identifier {
        if (system != null) {
            URI.create(system);
        }
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("use", use), Checks.scalar("system", system),
                Checks.scalar("value", value));
        if (use == null && type == null && system == null && value == null && period == null
                && assigner == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Identifier is not a valid FHIR element (ele-1)");
        }
    }

    public Identifier(IdentifierUse use, CodeableConcept type, String system, String value,
            Period period, Reference assigner) {
        this(use, type, system, value, period, assigner, ElementMetadata.empty());
    }
}