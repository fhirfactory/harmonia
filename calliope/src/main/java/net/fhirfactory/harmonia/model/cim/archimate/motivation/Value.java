package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Value extends MotivationElement {
    public Value() {
        this(ElementDigest.empty());
    }

    public Value(ElementDigest digest) {
        super(digest);
    }
}
