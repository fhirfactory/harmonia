package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class DistributionNetwork extends PhysicalElement {
    public DistributionNetwork() {
        this(ElementDigest.empty());
    }

    public DistributionNetwork(ElementDigest digest) {
        super(digest);
    }
}
