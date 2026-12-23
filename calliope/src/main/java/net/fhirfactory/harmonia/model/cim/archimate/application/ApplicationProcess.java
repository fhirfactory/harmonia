package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationProcess extends ApplicationElement {
    public ApplicationProcess() {
        this(ElementDigest.empty());
    }

    public ApplicationProcess(ElementDigest digest) {
        super(digest);
    }
}
