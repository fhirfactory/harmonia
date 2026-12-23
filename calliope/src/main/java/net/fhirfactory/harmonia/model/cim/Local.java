package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;

public record Local(LocalIdentifier target) implements InternalReference {
    public Local {
        Objects.requireNonNull(target, "target");
    }
}