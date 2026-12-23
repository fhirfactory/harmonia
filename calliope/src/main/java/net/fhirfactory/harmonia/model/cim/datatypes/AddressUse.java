package net.fhirfactory.harmonia.model.cim.datatypes;

public enum AddressUse {
    HOME("home"), WORK("work"), TEMP("temp"), OLD("old"), BILLING("billing");

    private final String code;

    AddressUse(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}