package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class TechnologyEvent extends TechnologyElement {
    public TechnologyEvent() {
        this(ElementDigest.empty());
    }

    public TechnologyEvent(ElementDigest digest) {
        super(digest);
    }
}
