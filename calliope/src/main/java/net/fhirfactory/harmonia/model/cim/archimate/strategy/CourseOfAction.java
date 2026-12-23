package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class CourseOfAction extends StrategyElement {
    public CourseOfAction() {
        this(ElementDigest.empty());
    }

    public CourseOfAction(ElementDigest digest) {
        super(digest);
    }
}
