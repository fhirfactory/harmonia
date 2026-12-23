/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity.valuesets;

/**
 * Defines standard keys for the Calliope InformationUnit Digest.
 *
 * <p>Each constant supplies its deterministic version-qualified Topic binding
 * as JDK-only text. Callers can also supply their own qualified Topic keys;
 * this vocabulary is not an allow-list.</p>
 */
public enum InformationUnitDigestEntryNames {
    /**
     * Designation {@code Harmonia.Ingress.Interface}. The value is the ingress adapter's
     * Topic, whose {@code Topic.getName()} yields the interface designation.
     */
    INGRESS_INTERFACE("Harmonia.Ingress.Interface",
            "System=Harmonia.Scope=Ingress.DigestEntry:1=Interface");

    private final String name;
    private final String canonicalName;

    InformationUnitDigestEntryNames(String name, String canonicalName) {
        this.name = name;
        this.canonicalName = canonicalName;
    }

    /**
     * Provides the developer-facing designation for this standard key.
     *
     * @return the standard designation, such as {@code Harmonia.Ingress.Interface}
     */
    public String getName() {
        return name;
    }

    /**
     * Provides the exact, fully qualified Topic binding including its version.
     *
     * @return the canonical Topic path with entry versions
     */
    public String getCanonicalNameWithVersion() {
        return canonicalName;
    }
}
