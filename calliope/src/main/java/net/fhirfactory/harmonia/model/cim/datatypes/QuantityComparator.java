/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Qualifies a quantity with a comparison relation rather than asserting exact equality. */
public enum QuantityComparator {
    /** Quantity is less than the stated value. */
    LESS_THAN("<"),
    /** Quantity is less than or equal to the stated value. */
    LESS_THAN_OR_EQUAL("<="),
    /** Quantity is greater than or equal to the stated value. */
    GREATER_THAN_OR_EQUAL(">="),
    /** Quantity is greater than the stated value. */
    GREATER_THAN(">"),
    /** Quantity is approximate; this code is available in FHIR R5. */
    AD("ad");

    /** Serialized comparator code. */
    private final String code;

    QuantityComparator(String code) {
        this.code = code;
    }

    /** Returns the FHIR comparator code.
     * @return comparator code
     */
    public String code() {
        return code;
    }

    /** Indicates whether this comparator is defined in a particular FHIR release.
     * @param release FHIR release to check
     * @return {@code true} when the comparator is defined for that release
     */
    public boolean isDefinedIn(FhirRelease release) {
        return this != AD || release == FhirRelease.R5;
    }
}