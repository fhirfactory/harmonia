package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;

/** A coded meaning; terminology interpretation remains external. */
public record Coding(String system, String version, String code, String display,
        Boolean userSelected, ElementMetadata metadata) implements DataValue {
    public Coding {
        if (code != null) {
            new PrimitiveValue(PrimitiveType.CODE, code);
        }
        if (system != null) {
            URI.create(system);
        }
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata,
                Checks.scalar("system", system), Checks.scalar("version", version), Checks.scalar("code", code),
                Checks.scalar("display", display), Checks.scalar("userSelected", userSelected));
        if (system == null && version == null && code == null && display == null && userSelected == null
                && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Coding is not a valid FHIR element (ele-1)");
        }
    }

    public Coding(String system, String version, String code, String display) {
        this(system, version, code, display, null, ElementMetadata.empty());
    }
}