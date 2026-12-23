package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Goal extends MotivationElement {
    public Goal() {
        this(ElementDigest.empty());
    }

    public Goal(ElementDigest digest) {
        super(digest);
    }
}
