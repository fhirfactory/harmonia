package net.fhirfactory.harmonia.model.cim.datatypes;

import java.math.BigDecimal;

/** Inclusive lower and upper simple quantity bounds. */
public record Range(SimpleQuantity low, SimpleQuantity high, ElementMetadata metadata) implements DataValue {
    public Range {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata);
        if (low == null && high == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Range is not a valid FHIR element (ele-1)");
        }
        if (low != null && high != null) {
            if (!sameUnits(low, high)) {
                throw new IllegalArgumentException("Range bounds must use matching units");
            }
            if (low.value() != null && high.value() != null
                    && lowBoundary(low.value()).compareTo(highBoundary(high.value())) > 0) {
                throw new IllegalArgumentException("Range low must not exceed high (rng-2)");
            }
        }
    }

    public Range(SimpleQuantity low, SimpleQuantity high) {
        this(low, high, ElementMetadata.empty());
    }

    private static boolean sameUnits(SimpleQuantity left, SimpleQuantity right) {
        return java.util.Objects.equals(left.system(), right.system())
                && java.util.Objects.equals(left.code(), right.code())
                && java.util.Objects.equals(left.unit(), right.unit());
    }

    private static BigDecimal lowBoundary(BigDecimal value) {
        return value.subtract(value.ulp().divide(BigDecimal.valueOf(2)));
    }

    private static BigDecimal highBoundary(BigDecimal value) {
        return value.add(value.ulp().divide(BigDecimal.valueOf(2)));
    }
}