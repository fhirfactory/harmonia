/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/**
 * Postal or physical location information used to identify a place associated with a person or organization.
 * Repeated address lines retain their supplied order.
 * @param use purpose for which the address is used
 * @param type whether the address is postal, physical, or both
 * @param text complete address as a displayable text form
 * @param line ordered street or address lines
 * @param city municipality or locality
 * @param district district or sub-locality
 * @param state state, province, or equivalent region
 * @param postalCode postal code
 * @param country country name or code as supplied by the source model
 * @param period period during which the address is valid
 * @param metadata FHIR element identifiers and extensions
 */
public record Address(AddressUse use, AddressType type, String text, List<String> line,
        String city, String district, String state, String postalCode, String country,
        Period period, ElementMetadata metadata) implements DataValue {
    /**
     * Validates address content and aligns primitive metadata with its fields.
     * @param use purpose for which the address is used
     * @param type whether the address is postal, physical, or both
     * @param text complete address as a displayable text form
     * @param line ordered street or address lines
     * @param city municipality or locality
     * @param district district or sub-locality
     * @param state state, province, or equivalent region
     * @param postalCode postal code
     * @param country country name or code as supplied by the source model
     * @param period period during which the address is valid
     * @param metadata FHIR element identifiers and extensions
     * @throws IllegalArgumentException if the value is empty under the FHIR element-content rule
     */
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

    /** Creates an address without explicit element metadata.
     * @param use purpose for which the address is used
     * @param type whether the address is postal, physical, or both
     * @param text complete address as a displayable text form
     * @param line ordered street or address lines
     * @param city municipality or locality
     * @param district district or sub-locality
     * @param state state, province, or equivalent region
     * @param postalCode postal code
     * @param country country name or code as supplied by the source model
     * @param period period during which the address is valid
     */
    public Address(AddressUse use, AddressType type, String text, List<String> line,
            String city, String district, String state, String postalCode, String country,
            Period period) {
        this(use, type, text, line, city, district, state, postalCode, country, period,
                ElementMetadata.empty());
    }
}