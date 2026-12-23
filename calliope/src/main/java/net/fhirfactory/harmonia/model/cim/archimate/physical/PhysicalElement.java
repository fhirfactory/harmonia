/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Base type for ArchiMate elements representing physical structures and materials. */
public abstract class PhysicalElement extends Element {
    /** Creates a physical-layer element without digest entries. */
    public PhysicalElement() {
        this(ElementDigest.empty());
    }

    /** Creates a physical-layer element with its structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected PhysicalElement(ElementDigest digest) {
        super(digest);
    }
}
