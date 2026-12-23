package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Representation extends BusinessElement {
    public Representation() {
        this(ElementDigest.empty());
    }

    public Representation(ElementDigest digest) {
        super(digest);
    }
}
