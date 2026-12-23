package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class Product extends BusinessElement {
    public Product() {
        this(ElementDigest.empty());
    }

    public Product(ElementDigest digest) {
        super(digest);
    }
}
