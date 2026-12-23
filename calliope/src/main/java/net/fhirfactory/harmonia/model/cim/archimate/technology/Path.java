/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a link through which technology active-structure elements exchange data, energy, or material. */
public class Path extends TechnologyElement {
    /** Creates a path without digest entries. */
    public Path() {
        this(ElementDigest.empty());
    }

    /** Creates a path with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Path(ElementDigest digest) {
        super(digest);
    }
}
