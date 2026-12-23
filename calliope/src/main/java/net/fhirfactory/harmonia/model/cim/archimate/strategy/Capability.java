package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Capability extends StrategyElement {
    public Capability() {
        this(ElementDigest.empty());
    }

    public Capability(ElementDigest digest) {
        super(digest);
    }
}
