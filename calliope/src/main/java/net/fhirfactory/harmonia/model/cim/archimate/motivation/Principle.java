package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Principle extends MotivationElement {
    public Principle() {
        this(ElementDigest.empty());
    }

    public Principle(ElementDigest digest) {
        super(digest);
    }
}
