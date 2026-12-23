package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Meaning extends MotivationElement {
    public Meaning() {
        this(ElementDigest.empty());
    }

    public Meaning(ElementDigest digest) {
        super(digest);
    }
}
