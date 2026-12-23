package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/** Zero or more alternative codings and optional source text. */
public record CodeableConcept(List<Coding> coding, String text, ElementMetadata metadata)
        implements DataValue {
    public CodeableConcept {
        coding = Checks.list(coding, "coding");
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("text", text));
        if (coding.isEmpty() && text == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty CodeableConcept is not a valid FHIR element (ele-1)");
        }
    }

    public CodeableConcept(List<Coding> coding, String text) {
        this(coding, text, ElementMetadata.empty());
    }
}