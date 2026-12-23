package net.fhirfactory.harmonia.model.cim.archimate;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Location extends Element {
    public Location() {
        this(ElementDigest.empty());
    }

    public Location(ElementDigest digest) {
        super(digest);
    }
}
