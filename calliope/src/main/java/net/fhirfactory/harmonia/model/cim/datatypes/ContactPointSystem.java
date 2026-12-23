/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Identifies the kind of communication channel represented by a contact point. */
public enum ContactPointSystem {
    /** Telephone voice channel. */
    PHONE("phone"),
    /** Facsimile channel. */
    FAX("fax"),
    /** Electronic mail address. */
    EMAIL("email"),
    /** Pager address or number. */
    PAGER("pager"),
    /** Web address. */
    URL("url"),
    /** Short-message service address or number. */
    SMS("sms"),
    /** Contact channel not represented by another listed system. */
    OTHER("other");

    /** FHIR code corresponding to this communication system. */
    private final String code;

    ContactPointSystem(String code) {
        this.code = code;
    }

    /** Returns the FHIR code used in serialized representations.
     * @return the lower-case FHIR code
     */
    public String code() {
        return code;
    }
}