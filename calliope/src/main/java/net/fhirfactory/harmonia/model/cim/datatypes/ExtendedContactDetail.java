/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/**
 * A grouped contact description combining purpose, names, communication channels, address, organization, and period.
 * @param purpose reason or context for the contact detail
 * @param name names associated with the contact
 * @param telecom communication channels for reaching the contact
 * @param address associated postal or physical address
 * @param organization organization associated with the contact
 * @param period period during which the contact detail applies
 * @param metadata element identifiers and extensions
 */
public record ExtendedContactDetail(CodeableConcept purpose, List<HumanName> name,
        List<ContactPoint> telecom, Address address, Reference organization,
        Period period, ElementMetadata metadata) implements DataValue {
    /** Normalizes repeated values and rejects an empty detail without child metadata.
     * @param purpose reason or context for the contact detail
     * @param name names associated with the contact
     * @param telecom communication channels for reaching the contact
     * @param address associated postal or physical address
     * @param organization organization associated with the contact
     * @param period period during which the contact detail applies
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if all contact detail content is absent
     */
    public ExtendedContactDetail {
        name = Checks.list(name, "name");
        telecom = Checks.list(telecom, "telecom");
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata);
        if (purpose == null && name.isEmpty() && telecom.isEmpty() && address == null
                && organization == null && period == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty ExtendedContactDetail is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates grouped contact detail without explicit element metadata.
     * @param purpose reason or context for the contact detail
     * @param name names associated with the contact
     * @param telecom communication channels for reaching the contact
     * @param address associated postal or physical address
     * @param organization organization associated with the contact
     * @param period period during which the contact detail applies
     */
    public ExtendedContactDetail(CodeableConcept purpose, List<HumanName> name, List<ContactPoint> telecom,
            Address address, Reference organization, Period period) {
        this(purpose, name, telecom, address, organization, period, ElementMetadata.empty());
    }
}