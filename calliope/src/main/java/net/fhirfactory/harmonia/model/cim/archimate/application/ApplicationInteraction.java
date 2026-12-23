package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationInteraction extends ApplicationElement {
    public ApplicationInteraction() {
        this(ElementDigest.empty());
    }

    public ApplicationInteraction(ElementDigest digest) {
        super(digest);
    }
}
