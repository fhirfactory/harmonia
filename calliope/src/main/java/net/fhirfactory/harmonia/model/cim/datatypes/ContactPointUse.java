package net.fhirfactory.harmonia.model.cim.datatypes;

public enum ContactPointUse {
    HOME("home"), WORK("work"), TEMP("temp"), OLD("old"), MOBILE("mobile");

    private final String code;

    ContactPointUse(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}