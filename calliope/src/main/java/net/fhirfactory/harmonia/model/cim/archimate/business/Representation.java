/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a perceivable form in which information carried by a business object is expressed. */
public class Representation extends BusinessElement {
    /** Creates a representation without digest entries. */
    public Representation() {
        this(ElementDigest.empty());
    }

    /** Creates a representation with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Representation(ElementDigest digest) {
        super(digest);
    }
}
