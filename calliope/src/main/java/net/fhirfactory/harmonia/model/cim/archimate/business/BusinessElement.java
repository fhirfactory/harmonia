package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public abstract class BusinessElement extends Element {
    public BusinessElement() {
        this(ElementDigest.empty());
    }

    protected BusinessElement(ElementDigest digest) {
        super(digest);
    }
}
