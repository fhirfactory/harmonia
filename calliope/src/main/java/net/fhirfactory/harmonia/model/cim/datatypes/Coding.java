/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;

/**
 * A coded terminology statement whose interpretation is governed by its external code system.
 * @param system URI identifying the code system
 * @param version code-system version, when specified
 * @param code code within the identified system
 * @param display human-readable representation of the code
 * @param userSelected whether the user selected the code directly
 * @param metadata element identifiers and extensions
 */
public record Coding(String system, String version, String code, String display,
        Boolean userSelected, ElementMetadata metadata) implements DataValue {
    /** Validates code syntax, normalizes metadata, and rejects an empty coding.
     * @param system URI identifying the code system
     * @param version code-system version, when specified
     * @param code code within the identified system
     * @param display human-readable representation of the code
     * @param userSelected whether the user selected the code directly
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if a code is not valid FHIR code syntax, the system is not a valid URI,
     *         or all coding content is absent
     */
    public Coding {
        if (code != null) {
            new PrimitiveValue(PrimitiveType.CODE, code);
        }
        if (system != null) {
            URI.create(system);
        }
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata,
                Checks.scalar("system", system), Checks.scalar("version", version), Checks.scalar("code", code),
                Checks.scalar("display", display), Checks.scalar("userSelected", userSelected));
        if (system == null && version == null && code == null && display == null && userSelected == null
                && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Coding is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates a coding without user-selection state or explicit element metadata.
     * @param system URI identifying the code system
     * @param version code-system version, when specified
     * @param code code within the identified system
     * @param display human-readable representation of the code
     */
    public Coding(String system, String version, String code, String display) {
        this(system, version, code, display, null, ElementMetadata.empty());
    }
}