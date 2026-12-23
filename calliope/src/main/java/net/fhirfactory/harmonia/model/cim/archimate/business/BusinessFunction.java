package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessFunction extends BusinessElement {
    public BusinessFunction() {
        this(ElementDigest.empty());
    }

    public BusinessFunction(ElementDigest digest) {
        super(digest);
    }
}
