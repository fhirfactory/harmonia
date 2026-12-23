package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public abstract class TechnologyElement extends Element {
    public TechnologyElement() {
        this(ElementDigest.empty());
    }

    protected TechnologyElement(ElementDigest digest) {
        super(digest);
    }
}
