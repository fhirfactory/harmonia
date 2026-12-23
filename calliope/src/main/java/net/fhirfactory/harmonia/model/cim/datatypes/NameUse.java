package net.fhirfactory.harmonia.model.cim.datatypes;

public enum NameUse {
    USUAL("usual"), OFFICIAL("official"), TEMP("temp"), NICKNAME("nickname"),
    ANONYMOUS("anonymous"), OLD("old"), MAIDEN("maiden");

    private final String code;

    NameUse(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}