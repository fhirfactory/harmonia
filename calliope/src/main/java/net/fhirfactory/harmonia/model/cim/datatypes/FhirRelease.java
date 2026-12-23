/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Identifies FHIR specification releases supported by the associated model/conversion code. */
public enum FhirRelease {
    /** FHIR R4, release version 4.0.1. */
    R4("4.0.1"),
    /** FHIR R5, release version 5.0.0. */
    R5("5.0.0");

    /** Published version string for the release. */
    private final String version;

    FhirRelease(String version) {
        this.version = version;
    }

    /** Returns the specification version associated with this release.
     * @return dotted FHIR release version
     */
    public String version() {
        return version;
    }
}