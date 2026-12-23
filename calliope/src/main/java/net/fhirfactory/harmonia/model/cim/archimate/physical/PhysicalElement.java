package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public abstract class PhysicalElement extends Element {
    public PhysicalElement() {
        this(ElementDigest.empty());
    }

    protected PhysicalElement(ElementDigest digest) {
        super(digest);
    }
}
