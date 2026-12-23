/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a change of state relevant to technology behavior or structure. */
public class TechnologyEvent extends TechnologyElement {
    /** Creates a technology event without digest entries. */
    public TechnologyEvent() {
        this(ElementDigest.empty());
    }

    /** Creates a technology event with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public TechnologyEvent(ElementDigest digest) {
        super(digest);
    }
}
