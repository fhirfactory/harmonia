package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ImplementationEvent extends ImplementationElement {
    public ImplementationEvent() {
        this(ElementDigest.empty());
    }

    public ImplementationEvent(ElementDigest digest) {
        super(digest);
    }
}
