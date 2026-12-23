package net.fhirfactory.harmonia.model.cim.archimate;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Grouping extends Element {
    public Grouping() {
        this(ElementDigest.empty());
    }

    public Grouping(ElementDigest digest) {
        super(digest);
    }
}
