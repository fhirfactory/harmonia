/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Base type for concepts describing architecture implementation and migration. */
public abstract class ImplementationElement extends Element {
    /** Creates an implementation-layer element without digest entries. */
    public ImplementationElement() {
        this(ElementDigest.empty());
    }

    /** Creates an implementation-layer element with its structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected ImplementationElement(ElementDigest digest) {
        super(digest);
    }
}
