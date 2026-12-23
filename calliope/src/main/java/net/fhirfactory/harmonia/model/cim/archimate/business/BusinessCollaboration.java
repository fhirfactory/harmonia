package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessCollaboration extends BusinessElement {
    public BusinessCollaboration() {
        this(ElementDigest.empty());
    }

    public BusinessCollaboration(ElementDigest digest) {
        super(digest);
    }
}
