package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;

/** Canonical definition reference, distinct from a domain Reference and local HCIM links. */
public record Canonical(String url, String version, String fragment) implements DataValue {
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

    public Canonical(String lexicalValue) {
        this(parse(lexicalValue, 0), parse(lexicalValue, 1), parse(lexicalValue, 2));
    }

    public String lexicalValue() {
        return (url == null ? "" : url) + (version == null ? "" : "|" + version)
                + (fragment == null ? "" : "#" + fragment);
    }

    public boolean isFragmentOnly() {
        return url == null && fragment != null;
    }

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