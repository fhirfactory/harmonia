/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents physical machines, tools, or instruments that handle materials or energy. */
public class Equipment extends PhysicalElement {
    /** Creates equipment without digest entries. */
    public Equipment() {
        this(ElementDigest.empty());
    }

    /** Creates equipment with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Equipment(ElementDigest digest) {
        super(digest);
    }
}
