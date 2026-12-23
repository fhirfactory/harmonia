package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/** Structured postal/physical address with repeated lines retained in source order. */
public record Address(AddressUse use, AddressType type, String text, List<String> line,
        String city, String district, String state, String postalCode, String country,
        Period period, ElementMetadata metadata) implements DataValue {
    public Address {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        line = Checks.primitiveList(line, "line", metadata);
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("use", use), Checks.scalar("type", type),
                Checks.scalar("text", text), Checks.repeated("line", line), Checks.scalar("city", city),
                Checks.scalar("district", district), Checks.scalar("state", state),
                Checks.scalar("postalCode", postalCode), Checks.scalar("country", country));
        if (use == null && type == null && text == null && line.isEmpty() && city == null
                && district == null && state == null && postalCode == null && country == null
                && period == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Address is not a valid FHIR element (ele-1)");
        }
    }

    public Address(AddressUse use, AddressType type, String text, List<String> line,
            String city, String district, String state, String postalCode, String country,
            Period period) {
        this(use, type, text, line, city, district, state, postalCode, country, period,
                ElementMetadata.empty());
    }
}