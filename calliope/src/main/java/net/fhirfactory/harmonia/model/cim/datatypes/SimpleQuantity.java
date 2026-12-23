package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;
import java.net.URI;

/** Quantity profile without comparator semantics. */
public record SimpleQuantity(BigDecimal value, String unit, String system, String code,
        ElementMetadata metadata) implements DataValue {
    public SimpleQuantity {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        if (system != null) {
            URI.create(system);
        }
        if (code != null) {
            new PrimitiveValue(PrimitiveType.CODE, code);
        }
        if (Checks.exists(code, "code", metadata) && !Checks.exists(system, "system", metadata)) {
            throw new IllegalArgumentException("Quantity unit code requires a system (qty-3)");
        }
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("value", value), Checks.scalar("unit", unit),
                Checks.scalar("system", system), Checks.scalar("code", code));
        if (value == null && unit == null && system == null && code == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty SimpleQuantity is not a valid FHIR element (ele-1)");
        }
    }

    public SimpleQuantity(BigDecimal value, String unit, String system, String code) {
        this(value, unit, system, code, ElementMetadata.empty());
    }

    public Quantity asQuantity() {
        return new Quantity(value, null, unit, system, code, metadata, FhirRelease.R5);
    }
}