/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Base type for ArchiMate concepts belonging to the business layer. */
public abstract class BusinessElement extends Element {
    /** Creates a business-layer element without digest entries. */
    public BusinessElement() {
        this(ElementDigest.empty());
    }

    /** Creates a business-layer element with its structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected BusinessElement(ElementDigest digest) {
        super(digest);
    }
}
