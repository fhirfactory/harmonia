package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class TechnologyInterface extends TechnologyElement {
    public TechnologyInterface() {
        this(ElementDigest.empty());
    }

    public TechnologyInterface(ElementDigest digest) {
        super(digest);
    }
}
