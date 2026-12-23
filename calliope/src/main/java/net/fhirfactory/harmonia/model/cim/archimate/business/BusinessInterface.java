package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessInterface extends BusinessElement {
    public BusinessInterface() {
        this(ElementDigest.empty());
    }

    public BusinessInterface(ElementDigest digest) {
        super(digest);
    }
}
