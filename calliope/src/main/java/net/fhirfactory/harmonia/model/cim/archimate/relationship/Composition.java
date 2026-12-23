package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

public class Composition extends Relationship {
    public Composition(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    public Composition(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}