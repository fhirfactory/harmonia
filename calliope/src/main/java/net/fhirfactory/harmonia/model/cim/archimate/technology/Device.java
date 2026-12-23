package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Device extends TechnologyElement {
    public Device() {
        this(ElementDigest.empty());
    }

    public Device(ElementDigest digest) {
        super(digest);
    }
}
