package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Material extends PhysicalElement {
    public Material() {
        this(ElementDigest.empty());
    }

    public Material(ElementDigest digest) {
        super(digest);
    }
}
