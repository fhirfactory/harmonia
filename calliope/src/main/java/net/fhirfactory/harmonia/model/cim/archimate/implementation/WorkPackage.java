package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class WorkPackage extends ImplementationElement {
    public WorkPackage() {
        this(ElementDigest.empty());
    }

    public WorkPackage(ElementDigest digest) {
        super(digest);
    }
}
