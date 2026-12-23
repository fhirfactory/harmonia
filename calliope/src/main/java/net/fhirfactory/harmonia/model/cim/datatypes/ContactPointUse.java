/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Identifies the context in which a contact point is used. */
public enum ContactPointUse {
    /** A home contact point. */
    HOME("home"),
    /** A work contact point. */
    WORK("work"),
    /** A temporary contact point. */
    TEMP("temp"),
    /** A former contact point retained for historical context. */
    OLD("old"),
    /** A mobile contact point. */
    MOBILE("mobile");

    /** FHIR code corresponding to this contact-point use. */
    private final String code;

    ContactPointUse(String code) {
        this.code = code;
    }

    /** Returns the FHIR code used in serialized representations.
     * @return the lower-case FHIR code
     */
    public String code() {
        return code;
    }
}