package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class TechnologyProcess extends TechnologyElement {
    public TechnologyProcess() {
        this(ElementDigest.empty());
    }

    public TechnologyProcess(ElementDigest digest) {
        super(digest);
    }
}
