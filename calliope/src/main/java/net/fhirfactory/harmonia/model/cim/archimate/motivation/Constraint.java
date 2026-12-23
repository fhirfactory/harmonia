package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Constraint extends MotivationElement {
    public Constraint() {
        this(ElementDigest.empty());
    }

    public Constraint(ElementDigest digest) {
        super(digest);
    }
}
