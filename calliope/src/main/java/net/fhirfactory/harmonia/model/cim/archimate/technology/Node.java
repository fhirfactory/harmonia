package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Node extends TechnologyElement {
    public Node() {
        this(ElementDigest.empty());
    }

    public Node(ElementDigest digest) {
        super(digest);
    }
}
