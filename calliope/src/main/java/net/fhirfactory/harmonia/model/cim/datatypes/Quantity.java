package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;
import java.net.URI;

/** Exact quantitative value; BigDecimal scale and comparator are semantically significant. */
public record Quantity(BigDecimal value, QuantityComparator comparator, String unit,
        String system, String code, ElementMetadata metadata, FhirRelease release) implements DataValue {
    public Quantity {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        release = release == null ? FhirRelease.R5 : release;
        if (system != null) {
            URI.create(system);
        }
        if (code != null) {
            new PrimitiveValue(PrimitiveType.CODE, code);
        }
        if (Checks.exists(code, "code", metadata) && !Checks.exists(system, "system", metadata)) {
            throw new IllegalArgumentException("Quantity unit code requires a system (qty-3)");
        }
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("value", value),
                Checks.scalar("comparator", comparator), Checks.scalar("unit", unit),
                Checks.scalar("system", system), Checks.scalar("code", code));
        if (comparator != null && !comparator.isDefinedIn(release)) {
            throw new IllegalArgumentException("Quantity comparator " + comparator.code()
                    + " is not defined in FHIR " + release.version());
        }
        if (value == null && comparator == null && unit == null && system == null && code == null
                && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Quantity is not a valid FHIR element (ele-1)");
        }
    }

    public Quantity(BigDecimal value, QuantityComparator comparator, String unit, String system, String code) {
        this(value, comparator, unit, system, code, ElementMetadata.empty(), FhirRelease.R5);
    }

    public Quantity(BigDecimal value, String unit, String system, String code) {
        this(value, null, unit, system, code);
    }

    public boolean hasNumericValue() {
        return value != null;
    }
}