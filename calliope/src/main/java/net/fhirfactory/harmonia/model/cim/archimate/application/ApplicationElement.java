package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public abstract class ApplicationElement extends Element {
    public ApplicationElement() {
        this(ElementDigest.empty());
    }

    protected ApplicationElement(ElementDigest digest) {
        super(digest);
    }
}
