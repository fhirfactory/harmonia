package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/** Structured human name with ordered repeated components. */
public record HumanName(NameUse use, String text, String family, List<String> given,
        List<String> prefix, List<String> suffix, Period period, ElementMetadata metadata) implements DataValue {
    public HumanName {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        given = Checks.primitiveList(given, "given", metadata);
        prefix = Checks.primitiveList(prefix, "prefix", metadata);
        suffix = Checks.primitiveList(suffix, "suffix", metadata);
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("use", use), Checks.scalar("text", text),
                Checks.scalar("family", family), Checks.repeated("given", given), Checks.repeated("prefix", prefix),
                Checks.repeated("suffix", suffix));
        if (use == null && text == null && family == null && given.isEmpty() && prefix.isEmpty()
                && suffix.isEmpty() && period == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty HumanName is not a valid FHIR element (ele-1)");
        }
    }

    public HumanName(NameUse use, String text, String family, List<String> given,
            List<String> prefix, List<String> suffix, Period period) {
        this(use, text, family, given, prefix, suffix, period, ElementMetadata.empty());
    }
}