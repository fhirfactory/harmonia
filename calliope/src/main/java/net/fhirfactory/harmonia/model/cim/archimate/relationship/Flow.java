package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

public class Flow extends Relationship {
    public Flow(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    public Flow(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}