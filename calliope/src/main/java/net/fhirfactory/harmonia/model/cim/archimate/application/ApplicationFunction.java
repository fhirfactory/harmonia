package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationFunction extends ApplicationElement {
    public ApplicationFunction() {
        this(ElementDigest.empty());
    }

    public ApplicationFunction(ElementDigest digest) {
        super(digest);
    }
}
