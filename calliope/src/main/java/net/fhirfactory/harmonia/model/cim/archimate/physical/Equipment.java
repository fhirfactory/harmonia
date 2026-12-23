package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Equipment extends PhysicalElement {
    public Equipment() {
        this(ElementDigest.empty());
    }

    public Equipment(ElementDigest digest) {
        super(digest);
    }
}
