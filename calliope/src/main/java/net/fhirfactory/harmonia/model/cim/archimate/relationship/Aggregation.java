package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

public class Aggregation extends Relationship {
    public Aggregation(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    public Aggregation(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}