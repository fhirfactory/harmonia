/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Describes the intended status of an identifier. */
public enum IdentifierUse {
    /** Commonly used identifier for the person or entity. */
    USUAL("usual"),
    /** Identifier formally assigned or recognized by the issuer. */
    OFFICIAL("official"),
    /** Temporary identifier used for a limited period or process. */
    TEMP("temp"),
    /** Additional identifier used alongside another identifier. */
    SECONDARY("secondary"),
    /** Former identifier retained for historical context. */
    OLD("old");

    /** FHIR code corresponding to this identifier use. */
    private final String code;

    IdentifierUse(String code) {
        this.code = code;
    }

    /** Returns the FHIR code used in serialized representations.
     * @return the lower-case FHIR code
     */
    public String code() {
        return code;
    }
}