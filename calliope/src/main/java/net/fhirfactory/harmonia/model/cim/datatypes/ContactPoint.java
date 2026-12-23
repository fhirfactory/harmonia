package net.fhirfactory.harmonia.model.cim.datatypes;

/** Contact channel with explicit system, use, rank, and effective period. */
public record ContactPoint(ContactPointSystem system, String value, ContactPointUse use,
        Integer rank, Period period, ElementMetadata metadata) implements DataValue {
    public ContactPoint {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("system", system), Checks.scalar("value", value),
                Checks.scalar("use", use), Checks.scalar("rank", rank));
        if (Checks.exists(value, "value", metadata) && !Checks.exists(system, "system", metadata)) {
            throw new IllegalArgumentException("ContactPoint system is required when value is present (cpt-2)");
        }
        if (rank != null && rank < 1) {
            throw new IllegalArgumentException("ContactPoint rank must be a positiveInt");
        }
        if (system == null && value == null && use == null && rank == null && period == null
                && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty ContactPoint is not a valid FHIR element (ele-1)");
        }
    }

    public ContactPoint(ContactPointSystem system, String value, ContactPointUse use,
            Integer rank, Period period) {
        this(system, value, use, rank, period, ElementMetadata.empty());
    }
}