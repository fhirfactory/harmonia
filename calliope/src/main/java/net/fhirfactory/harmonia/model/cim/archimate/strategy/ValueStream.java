package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ValueStream extends StrategyElement {
    public ValueStream() {
        this(ElementDigest.empty());
    }

    public ValueStream(ElementDigest digest) {
        super(digest);
    }
}
