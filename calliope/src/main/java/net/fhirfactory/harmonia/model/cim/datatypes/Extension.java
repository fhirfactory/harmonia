package net.fhirfactory.harmonia.model.cim.datatypes;

import java.net.URI;
import java.util.List;
import java.util.Objects;

/** FHIR Extension with the ext-1 value-versus-nested-extension rule. */
public record Extension(String id, String url, DataValue value, List<Extension> extensions) {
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

    public Extension(String url, DataValue value) {
        this(null, url, value, List.of());
    }

    public Extension(String url, DataValue value, List<Extension> extensions) {
        this(null, url, value, extensions);
    }

    public Extension(String url, List<Extension> extensions) {
        this(null, url, null, extensions);
    }

    public Extension(String id, String url, DataValue value) {
        this(id, url, value, List.of());
    }
}