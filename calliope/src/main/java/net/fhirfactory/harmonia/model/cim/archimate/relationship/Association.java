package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

public class Association extends Relationship {
    private final boolean directed;

    public Association(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    public Association(InternalReference source, InternalReference target, boolean directed) {
        this(source, target, directed, ElementDigest.empty());
    }

    public Association(InternalReference source, InternalReference target, ElementDigest digest) {
        this(source, target, false, digest);
    }

    public Association(InternalReference source, InternalReference target, boolean directed, ElementDigest digest) {
        super(source, target, digest);
        this.directed = directed;
    }

    public boolean directed() {
        return directed;
    }
}