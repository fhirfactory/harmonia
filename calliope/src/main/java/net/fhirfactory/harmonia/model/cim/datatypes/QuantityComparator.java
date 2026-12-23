package net.fhirfactory.harmonia.model.cim.datatypes;

public enum QuantityComparator {
    LESS_THAN("<"), LESS_THAN_OR_EQUAL("<="), GREATER_THAN_OR_EQUAL(">="), GREATER_THAN(">"), AD("ad");

    private final String code;

    QuantityComparator(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public boolean isDefinedIn(FhirRelease release) {
        return this != AD || release == FhirRelease.R5;
    }
}