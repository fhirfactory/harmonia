package net.fhirfactory.harmonia.model.cim.datatypes;

/** Ratio retains release-specific denominator rules without maintaining parallel datatype hierarchies. */
public record Ratio(Quantity numerator, Quantity denominator, FhirRelease release,
        ElementMetadata metadata) implements DataValue {
    public Ratio {
        release = release == null ? FhirRelease.R5 : release;
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata);
        if ((numerator == null) != (denominator == null)) {
            throw new IllegalArgumentException("Ratio numerator and denominator must co-occur (rat-1)");
        }
        if (numerator == null && metadata.extensions().isEmpty()) {
            throw new IllegalArgumentException("Empty Ratio is not a valid FHIR element (ele-1)");
        }
        if (release == FhirRelease.R5 && denominator != null
                && Checks.exists(denominator.comparator(), "comparator", denominator.metadata())) {
            throw new IllegalArgumentException("FHIR R5 Ratio denominator is SimpleQuantity");
        }
    }

    public Ratio(Quantity numerator, Quantity denominator) {
        this(numerator, denominator, FhirRelease.R5, ElementMetadata.empty());
    }

    public Ratio(Quantity numerator, SimpleQuantity denominator) {
        this(numerator, denominator == null ? null : denominator.asQuantity(), FhirRelease.R5,
                ElementMetadata.empty());
    }

    public Ratio(Quantity numerator, Quantity denominator, FhirRelease release) {
        this(numerator, denominator, release, ElementMetadata.empty());
    }

    /** Returns the R5 SimpleQuantity-shaped denominator without its disallowed comparator. */
    public SimpleQuantity simpleDenominator() {
        if (release != FhirRelease.R5) {
            throw new IllegalStateException("SimpleQuantity denominator applies to FHIR R5 Ratio");
        }
        return denominator == null ? null : new SimpleQuantity(denominator.value(), denominator.unit(),
                denominator.system(), denominator.code(), denominator.metadata());
    }
}