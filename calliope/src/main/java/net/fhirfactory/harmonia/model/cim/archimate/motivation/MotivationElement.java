package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public abstract class MotivationElement extends Element {
    public MotivationElement() {
        this(ElementDigest.empty());
    }

    protected MotivationElement(ElementDigest digest) {
        super(digest);
    }
}
