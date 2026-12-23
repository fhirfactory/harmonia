/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Identifies the intended or historical use of a human name. */
public enum NameUse {
    /** Name commonly used in day-to-day contexts. */
    USUAL("usual"),
    /** Formal or official name. */
    OFFICIAL("official"),
    /** Temporary name used for a limited period or process. */
    TEMP("temp"),
    /** Informal nickname. */
    NICKNAME("nickname"),
    /** Name recorded without identifying the individual. */
    ANONYMOUS("anonymous"),
    /** Former name retained for historical context. */
    OLD("old"),
    /** Name before marriage. */
    MAIDEN("maiden");

    /** FHIR code corresponding to this name use. */
    private final String code;

    NameUse(String code) {
        this.code = code;
    }

    /** Returns the FHIR code used in serialized representations.
     * @return the lower-case FHIR code
     */
    public String code() {
        return code;
    }
}