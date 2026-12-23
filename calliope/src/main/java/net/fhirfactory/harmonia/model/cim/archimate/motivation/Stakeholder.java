package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Stakeholder extends MotivationElement {
    public Stakeholder() {
        this(ElementDigest.empty());
    }

    public Stakeholder(ElementDigest digest) {
        super(digest);
    }
}
