package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessObject extends BusinessElement {
    public BusinessObject() {
        this(ElementDigest.empty());
    }

    public BusinessObject(ElementDigest digest) {
        super(digest);
    }
}
