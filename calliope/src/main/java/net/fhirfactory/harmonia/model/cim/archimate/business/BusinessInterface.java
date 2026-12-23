/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a point of access through which a business service is made available to its environment. */
public class BusinessInterface extends BusinessElement {
    /** Creates a business interface without digest entries. */
    public BusinessInterface() {
        this(ElementDigest.empty());
    }

    /** Creates a business interface with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessInterface(ElementDigest digest) {
        super(digest);
    }
}
