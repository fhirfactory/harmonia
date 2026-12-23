/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a precisely defined result produced by an implementation work package. */
public class Deliverable extends ImplementationElement {
    /** Creates a deliverable without digest entries. */
    public Deliverable() {
        this(ElementDigest.empty());
    }

    /** Creates a deliverable with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Deliverable(ElementDigest digest) {
        super(digest);
    }
}
