package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Assessment extends MotivationElement {
    public Assessment() {
        this(ElementDigest.empty());
    }

    public Assessment(ElementDigest digest) {
        super(digest);
    }
}
