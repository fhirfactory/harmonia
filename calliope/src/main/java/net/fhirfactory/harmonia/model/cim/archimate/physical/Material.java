/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents tangible physical matter or energy relevant to an architecture. */
public class Material extends PhysicalElement {
    /** Creates a material element without digest entries. */
    public Material() {
        this(ElementDigest.empty());
    }

    /** Creates a material element with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Material(ElementDigest digest) {
        super(digest);
    }
}
