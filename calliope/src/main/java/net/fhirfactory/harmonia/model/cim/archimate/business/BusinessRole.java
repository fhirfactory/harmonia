package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessRole extends BusinessElement {
    public BusinessRole() {
        this(ElementDigest.empty());
    }

    public BusinessRole(ElementDigest digest) {
        super(digest);
    }
}
