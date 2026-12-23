package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Outcome extends MotivationElement {
    public Outcome() {
        this(ElementDigest.empty());
    }

    public Outcome(ElementDigest digest) {
        super(digest);
    }
}
