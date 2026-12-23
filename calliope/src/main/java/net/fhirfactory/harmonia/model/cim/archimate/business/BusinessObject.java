/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a concept used within a particular business domain. */
public class BusinessObject extends BusinessElement {
    /** Creates a business object without digest entries. */
    public BusinessObject() {
        this(ElementDigest.empty());
    }

    /** Creates a business object with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessObject(ElementDigest digest) {
        super(digest);
    }
}
