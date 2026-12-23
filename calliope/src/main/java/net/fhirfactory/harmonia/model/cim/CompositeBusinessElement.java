package net.fhirfactory.harmonia.model.cim;

import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessElement;

public abstract class CompositeBusinessElement extends BusinessElement {
    public CompositeBusinessElement() {
        this(ElementDigest.empty());
    }

    protected CompositeBusinessElement(ElementDigest digest) {
        super(digest);
    }
}