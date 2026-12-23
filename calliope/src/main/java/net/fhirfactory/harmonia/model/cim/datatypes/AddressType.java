package net.fhirfactory.harmonia.model.cim.datatypes;

public enum AddressType {
    POSTAL("postal"), PHYSICAL("physical"), BOTH("both");

    private final String code;

    AddressType(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}