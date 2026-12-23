package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Resource extends StrategyElement {
    public Resource() {
        this(ElementDigest.empty());
    }

    public Resource(ElementDigest digest) {
        super(digest);
    }
}
