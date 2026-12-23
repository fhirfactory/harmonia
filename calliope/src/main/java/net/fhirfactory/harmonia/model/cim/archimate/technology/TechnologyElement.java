/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Base type for ArchiMate concepts in the technology layer. */
public abstract class TechnologyElement extends Element {
    /** Creates a technology-layer element without digest entries. */
    public TechnologyElement() {
        this(ElementDigest.empty());
    }

    /** Creates a technology-layer element with its structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected TechnologyElement(ElementDigest digest) {
        super(digest);
    }
}
