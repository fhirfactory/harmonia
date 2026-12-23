package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Artifact extends TechnologyElement {
    public Artifact() {
        this(ElementDigest.empty());
    }

    public Artifact(ElementDigest digest) {
        super(digest);
    }
}
