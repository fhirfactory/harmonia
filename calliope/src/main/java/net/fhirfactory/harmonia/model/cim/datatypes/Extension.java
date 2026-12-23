/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;
import java.util.List;
import java.util.Objects;

/**
 * FHIR Extension carrying either a value or nested extensions, but not both, as required by ext-1.
 * @param id optional element identifier
 * @param url canonical URI identifying the extension definition
 * @param value value for a simple extension, when present
 * @param extensions nested extensions for a complex extension, when present
 */
public record Extension(String id, String url, DataValue value, List<Extension> extensions) {
    /** Validates the extension URL, identifier, and mutually exclusive content forms.
     * @param id optional element identifier
     * @param url canonical URI identifying the extension definition
     * @param value value for a simple extension, when present
     * @param extensions nested extensions for a complex extension, when present
     * @throws NullPointerException if {@code url} is {@code null}
     * @throws IllegalArgumentException if the URL or identifier is invalid, or value/nested extensions violate ext-1
     */
    public Extension {
        Objects.requireNonNull(url, "url");
        URI.create(url);
        if (id != null) {
            new PrimitiveValue(PrimitiveType.ID, id);
        }
        extensions = Checks.list(extensions, "extensions");
        if ((value == null) == extensions.isEmpty()) {
            throw new IllegalArgumentException("Extension must have either a value or nested extensions");
        }
    }

    /** Creates a simple extension with no identifier.
     * @param url canonical URI identifying the extension definition
     * @param value extension value; must not be {@code null}
     * @throws IllegalArgumentException if the URL is invalid
     */
    public Extension(String url, DataValue value) {
        this(null, url, value, List.of());
    }

    /** Creates an extension with no identifier and an explicit value/nested-content choice.
     * @param url canonical URI identifying the extension definition
     * @param value simple extension value, or {@code null} for a complex extension
     * @param extensions nested extensions for a complex extension
     * @throws IllegalArgumentException if the URL is invalid or ext-1 is violated
     */
    public Extension(String url, DataValue value, List<Extension> extensions) {
        this(null, url, value, extensions);
    }

    /** Creates a complex extension with no identifier.
     * @param url canonical URI identifying the extension definition
     * @param extensions non-empty nested extensions
     * @throws IllegalArgumentException if the URL is invalid or no nested extensions are supplied
     */
    public Extension(String url, List<Extension> extensions) {
        this(null, url, null, extensions);
    }

    /** Creates a simple extension with an identifier.
     * @param id optional element identifier
     * @param url canonical URI identifying the extension definition
     * @param value extension value; must not be {@code null}
     * @throws IllegalArgumentException if the URL or identifier is invalid
     */
    public Extension(String id, String url, DataValue value) {
        this(id, url, value, List.of());
    }
}