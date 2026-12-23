package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Requirement extends MotivationElement {
    public Requirement() {
        this(ElementDigest.empty());
    }

    public Requirement(ElementDigest digest) {
        super(digest);
    }
}
