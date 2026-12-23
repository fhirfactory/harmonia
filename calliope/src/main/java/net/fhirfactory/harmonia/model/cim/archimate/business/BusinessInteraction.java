/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents collective business behavior performed by multiple business actors or roles. */
public class BusinessInteraction extends BusinessElement {
    /** Creates a business interaction without digest entries. */
    public BusinessInteraction() {
        this(ElementDigest.empty());
    }

    /** Creates a business interaction with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessInteraction(ElementDigest digest) {
        super(digest);
    }
}
