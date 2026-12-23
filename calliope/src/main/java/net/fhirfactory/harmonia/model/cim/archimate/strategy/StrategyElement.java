package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

public abstract class StrategyElement extends Element {
    public StrategyElement() {
        this(ElementDigest.empty());
    }

    protected StrategyElement(ElementDigest digest) {
        super(digest);
    }
}
