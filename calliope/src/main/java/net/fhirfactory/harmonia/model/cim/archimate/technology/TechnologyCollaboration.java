package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class TechnologyCollaboration extends TechnologyElement {
    public TechnologyCollaboration() {
        this(ElementDigest.empty());
    }

    public TechnologyCollaboration(ElementDigest digest) {
        super(digest);
    }
}
