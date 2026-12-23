package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Gap extends ImplementationElement {
    public Gap() {
        this(ElementDigest.empty());
    }

    public Gap(ElementDigest digest) {
        super(digest);
    }
}
