package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessInteraction extends BusinessElement {
    public BusinessInteraction() {
        this(ElementDigest.empty());
    }

    public BusinessInteraction(ElementDigest digest) {
        super(digest);
    }
}
