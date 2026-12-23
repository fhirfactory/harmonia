package net.fhirfactory.harmonia.model.cim.datatypes;

public record UnsignedInt(int value) implements DataValue {
    public UnsignedInt {
        if (value < 0) {
            throw new IllegalArgumentException("unsignedInt must not be negative");
        }
    }
}