package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class TechnologyInteraction extends TechnologyElement {
    public TechnologyInteraction() {
        this(ElementDigest.empty());
    }

    public TechnologyInteraction(ElementDigest digest) {
        super(digest);
    }
}
