/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents collective technology behavior performed by multiple technology active-structure elements. */
public class TechnologyInteraction extends TechnologyElement {
    /** Creates a technology interaction without digest entries. */
    public TechnologyInteraction() {
        this(ElementDigest.empty());
    }

    /** Creates a technology interaction with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public TechnologyInteraction(ElementDigest digest) {
        super(digest);
    }
}
