/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a physical structure or environment relevant to the architecture. */
public class Facility extends PhysicalElement {
    /** Creates a facility without digest entries. */
    public Facility() {
        this(ElementDigest.empty());
    }

    /** Creates a facility with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Facility(ElementDigest digest) {
        super(digest);
    }
}
