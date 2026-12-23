/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Identifies the purpose or lifecycle status of an address. */
public enum AddressUse {
    /** A home address. */
    HOME("home"),
    /** A work address. */
    WORK("work"),
    /** A temporary address, such as a seasonal address. */
    TEMP("temp"),
    /** An address no longer in current use but retained for historical context. */
    OLD("old"),
    /** An address used for billing. */
    BILLING("billing");

    /** FHIR code corresponding to this address use. */
    private final String code;

    AddressUse(String code) {
        this.code = code;
    }

    /** Returns the FHIR code used in serialized representations.
     * @return the lower-case FHIR code
     */
    public String code() {
        return code;
    }
}