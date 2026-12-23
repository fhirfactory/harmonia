package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Path extends TechnologyElement {
    public Path() {
        this(ElementDigest.empty());
    }

    public Path(ElementDigest digest) {
        super(digest);
    }
}
