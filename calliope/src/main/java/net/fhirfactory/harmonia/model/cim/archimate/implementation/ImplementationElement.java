package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public abstract class ImplementationElement extends Element {
    public ImplementationElement() {
        this(ElementDigest.empty());
    }

    protected ImplementationElement(ElementDigest digest) {
        super(digest);
    }
}
