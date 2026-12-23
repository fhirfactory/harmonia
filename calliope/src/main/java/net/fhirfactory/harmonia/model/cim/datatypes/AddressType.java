/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Classifies an address by whether it is used for postal delivery, physical location, or both. */
public enum AddressType {
    /** Address intended for postal delivery. */
    POSTAL("postal"),
    /** Address identifying a physical place. */
    PHYSICAL("physical"),
    /** Address used as both a postal destination and physical location. */
    BOTH("both");

    /** FHIR code corresponding to this address type. */
    private final String code;

    AddressType(String code) {
        this.code = code;
    }

    /** Returns the FHIR code used in serialized representations.
     * @return the lower-case FHIR code
     */
    public String code() {
        return code;
    }
}