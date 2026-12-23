package net.fhirfactory.harmonia.model.cim.datatypes;

public enum FhirRelease {
    R4("4.0.1"),
    R5("5.0.0");

    private final String version;

    FhirRelease(String version) {
        this.version = version;
    }

    public String version() {
        return version;
    }
}