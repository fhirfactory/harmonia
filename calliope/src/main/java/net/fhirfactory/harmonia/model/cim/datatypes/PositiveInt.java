package net.fhirfactory.harmonia.model.cim.datatypes;

public record PositiveInt(int value) implements DataValue {
    public PositiveInt {
        if (value < 1) {
            throw new IllegalArgumentException("positiveInt must be greater than zero");
        }
    }
}