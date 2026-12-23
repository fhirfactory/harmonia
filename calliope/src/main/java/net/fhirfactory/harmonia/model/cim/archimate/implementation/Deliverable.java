package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Deliverable extends ImplementationElement {
    public Deliverable() {
        this(ElementDigest.empty());
    }

    public Deliverable(ElementDigest digest) {
        super(digest);
    }
}
