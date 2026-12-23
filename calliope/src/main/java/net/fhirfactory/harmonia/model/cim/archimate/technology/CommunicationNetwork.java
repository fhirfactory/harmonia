package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class CommunicationNetwork extends TechnologyElement {
    public CommunicationNetwork() {
        this(ElementDigest.empty());
    }

    public CommunicationNetwork(ElementDigest digest) {
        super(digest);
    }
}
