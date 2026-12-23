package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class TechnologyService extends TechnologyElement {
    public TechnologyService() {
        this(ElementDigest.empty());
    }

    public TechnologyService(ElementDigest digest) {
        super(digest);
    }
}
