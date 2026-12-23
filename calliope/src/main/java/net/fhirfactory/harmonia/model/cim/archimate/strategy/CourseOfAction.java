/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents an approach for configuring enterprise capabilities and resources to pursue a goal. */
public class CourseOfAction extends StrategyElement {
    /** Creates a course of action without digest entries. */
    public CourseOfAction() {
        this(ElementDigest.empty());
    }

    /** Creates a course of action with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public CourseOfAction(ElementDigest digest) {
        super(digest);
    }
}
