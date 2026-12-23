package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationCollaboration extends ApplicationElement {
    public ApplicationCollaboration() {
        this(ElementDigest.empty());
    }

    public ApplicationCollaboration(ElementDigest digest) {
        super(digest);
    }
}
