package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessService extends BusinessElement {
    public BusinessService() {
        this(ElementDigest.empty());
    }

    public BusinessService(ElementDigest digest) {
        super(digest);
    }
}
