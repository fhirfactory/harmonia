package net.fhirfactory.harmonia.model.cim.datatypes;

public enum ContactPointSystem {
    PHONE("phone"), FAX("fax"), EMAIL("email"), PAGER("pager"), URL("url"), SMS("sms"), OTHER("other");

    private final String code;

    ContactPointSystem(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}