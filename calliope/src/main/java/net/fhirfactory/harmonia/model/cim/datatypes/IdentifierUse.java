package net.fhirfactory.harmonia.model.cim.datatypes;

public enum IdentifierUse {
    USUAL("usual"), OFFICIAL("official"), TEMP("temp"), SECONDARY("secondary"), OLD("old");

    private final String code;

    IdentifierUse(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}