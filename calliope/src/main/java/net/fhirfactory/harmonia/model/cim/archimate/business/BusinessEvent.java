package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessEvent extends BusinessElement {
    public BusinessEvent() {
        this(ElementDigest.empty());
    }

    public BusinessEvent(ElementDigest digest) {
        super(digest);
    }
}
