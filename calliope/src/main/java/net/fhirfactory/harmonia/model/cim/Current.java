package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;

/** A request anchor for a separately authorised current-state read. */
public record Current(InformationUnitReference anchor) implements InternalReference {
    public Current {
        Objects.requireNonNull(anchor, "anchor");
    }
}