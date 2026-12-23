package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class BusinessProcess extends BusinessElement {
    public BusinessProcess() {
        this(ElementDigest.empty());
    }

    public BusinessProcess(ElementDigest digest) {
        super(digest);
    }
}
