package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;

/** A root-scoped local designation, not a globally managed identity. */
public record LocalIdentifier(String scope, String qualifier, String value) {
    public LocalIdentifier {
        requireText(scope, "scope");
        requireText(qualifier, "qualifier");
        requireText(value, "value");
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}