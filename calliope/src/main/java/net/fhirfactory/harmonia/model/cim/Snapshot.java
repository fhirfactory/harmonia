package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;

/** A reference pinned to the exact supplied managed revision. */
public record Snapshot(InformationUnitReference target) implements InternalReference {
    public Snapshot {
        Objects.requireNonNull(target, "target");
    }
}