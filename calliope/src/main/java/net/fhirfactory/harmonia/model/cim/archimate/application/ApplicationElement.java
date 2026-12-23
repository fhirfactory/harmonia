/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Base type for ArchiMate elements in the application layer. */
public abstract class ApplicationElement extends Element {
    /** Creates an application-layer element without digest entries. */
    public ApplicationElement() {
        this(ElementDigest.empty());
    }

    /** Creates an application-layer element with its structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected ApplicationElement(ElementDigest digest) {
        super(digest);
    }
}
