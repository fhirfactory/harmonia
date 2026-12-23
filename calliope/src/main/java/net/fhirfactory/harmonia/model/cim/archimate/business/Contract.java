package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Contract extends BusinessElement {
    public Contract() {
        this(ElementDigest.empty());
    }

    public Contract(ElementDigest digest) {
        super(digest);
    }
}
