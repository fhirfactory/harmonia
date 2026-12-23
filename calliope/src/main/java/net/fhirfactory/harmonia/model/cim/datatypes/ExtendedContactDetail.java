package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/** Grouped contact detail used by directory-oriented FHIR datatypes. */
public record ExtendedContactDetail(CodeableConcept purpose, List<HumanName> name,
        List<ContactPoint> telecom, Address address, Reference organization,
        Period period, ElementMetadata metadata) implements DataValue {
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

    public ExtendedContactDetail(CodeableConcept purpose, List<HumanName> name, List<ContactPoint> telecom,
            Address address, Reference organization, Period period) {
        this(purpose, name, telecom, address, organization, period, ElementMetadata.empty());
    }
}