package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationEvent extends ApplicationElement {
    public ApplicationEvent() {
        this(ElementDigest.empty());
    }

    public ApplicationEvent(ElementDigest digest) {
        super(digest);
    }
}
