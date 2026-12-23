/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a collection of technology behavior performed by a technology active-structure element. */
public class TechnologyFunction extends TechnologyElement {
    /** Creates a technology function without digest entries. */
    public TechnologyFunction() {
        this(ElementDigest.empty());
    }

    /** Creates a technology function with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public TechnologyFunction(ElementDigest digest) {
        super(digest);
    }
}
