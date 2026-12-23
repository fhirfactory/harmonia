/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a business entity capable of performing behavior. */
public class BusinessActor extends BusinessElement {
    /** Creates a business actor without digest entries. */
    public BusinessActor() {
        this(ElementDigest.empty());
    }

    /** Creates a business actor with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessActor(ElementDigest digest) {
        super(digest);
    }
}
