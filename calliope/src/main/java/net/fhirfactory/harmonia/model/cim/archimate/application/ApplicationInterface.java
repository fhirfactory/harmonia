package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationInterface extends ApplicationElement {
    public ApplicationInterface() {
        this(ElementDigest.empty());
    }

    public ApplicationInterface(ElementDigest digest) {
        super(digest);
    }
}
