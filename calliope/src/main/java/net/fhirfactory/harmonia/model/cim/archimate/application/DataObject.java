package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class DataObject extends ApplicationElement {
    public DataObject() {
        this(ElementDigest.empty());
    }

    public DataObject(ElementDigest digest) {
        super(digest);
    }
}
