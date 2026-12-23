/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a point of access to technology services offered by an internal active-structure element. */
public class TechnologyInterface extends TechnologyElement {
    /** Creates a technology interface without digest entries. */
    public TechnologyInterface() {
        this(ElementDigest.empty());
    }

    /** Creates a technology interface with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public TechnologyInterface(ElementDigest digest) {
        super(digest);
    }
}
