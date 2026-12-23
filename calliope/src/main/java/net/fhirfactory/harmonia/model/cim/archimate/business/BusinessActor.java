package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessActor extends BusinessElement {
    public BusinessActor() {
        this(ElementDigest.empty());
    }

    public BusinessActor(ElementDigest digest) {
        super(digest);
    }
}
