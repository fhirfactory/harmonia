package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationService extends ApplicationElement {
    public ApplicationService() {
        this(ElementDigest.empty());
    }

    public ApplicationService(ElementDigest digest) {
        super(digest);
    }
}
