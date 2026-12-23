package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Facility extends PhysicalElement {
    public Facility() {
        this(ElementDigest.empty());
    }

    public Facility(ElementDigest digest) {
        super(digest);
    }
}
