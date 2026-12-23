/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;

/**
 * FHIR canonical reference to a definition, optionally qualified by version and fragment; it is not a resource
 * reference or an HCIM internal navigation link.
 * @param url absolute canonical URL, or {@code null} for a fragment-only canonical
 * @param version non-blank version component, when present
 * @param fragment non-blank fragment component, when present
 */
public record Canonical(String url, String version, String fragment) implements DataValue {
    /** Validates the canonical components and the fragment-only form.
     * @param url absolute canonical URL, or {@code null} for a fragment-only canonical
     * @param version non-blank version component, when present
     * @param fragment non-blank fragment component, when present
     * @throws IllegalArgumentException if the URL is not absolute, a supplied part is blank, or the fragment-only
     *         form is incomplete or includes a version
     */
    public Canonical {
        if (url == null) {
            if (version != null || fragment == null) {
                throw new IllegalArgumentException("A fragment-only canonical requires a fragment and no version");
            }
        } else {
            Checks.nonBlank(url, "url");
            if (!URI.create(url).isAbsolute()) {
                throw new IllegalArgumentException("canonical URL must be absolute");
            }
        }
        if (version != null && version.isBlank()) {
            throw new IllegalArgumentException("version must not be blank");
        }
        if (fragment != null && fragment.isBlank()) {
            throw new IllegalArgumentException("fragment must not be blank");
        }
    }

    /** Parses a lexical canonical value using FHIR's version and fragment separators.
     * @param lexicalValue canonical URL followed optionally by {@code |version} and {@code #fragment}; a
     *        fragment-only value is also permitted
     * @throws IllegalArgumentException if the lexical value is blank or has invalid URL or component syntax
     */
    public Canonical(String lexicalValue) {
        this(parse(lexicalValue, 0), parse(lexicalValue, 1), parse(lexicalValue, 2));
    }

    /** Reconstructs the canonical's lexical representation without normalizing its components.
     * @return URL, version, and fragment joined using their FHIR separators
     */
    public String lexicalValue() {
        return (url == null ? "" : url) + (version == null ? "" : "|" + version)
                + (fragment == null ? "" : "#" + fragment);
    }

    /** Indicates whether this canonical has a fragment but no URL.
     * @return {@code true} only for a fragment-only canonical
     */
    public boolean isFragmentOnly() {
        return url == null && fragment != null;
    }

    /** Extracts one URL, version, or fragment component from a canonical lexical value.
     * @param value complete lexical canonical string
     * @param part component selector: zero for URL, one for version, and two for fragment
     * @return component text, or {@code null} when the selected component is absent
     * @throws IllegalArgumentException if {@code value} is blank
     */
    private static String parse(String value, int part) {
        Checks.nonBlank(value, "lexicalValue");
        int hash = value.indexOf('#');
        String beforeFragment = hash < 0 ? value : value.substring(0, hash);
        int pipe = beforeFragment.indexOf('|');
        return switch (part) {
            case 0 -> {
                String url = pipe < 0 ? beforeFragment : beforeFragment.substring(0, pipe);
                yield url.isEmpty() ? null : url;
            }
            case 1 -> pipe < 0 ? null : beforeFragment.substring(pipe + 1);
            default -> hash < 0 ? null : value.substring(hash + 1);
        };
    }
}