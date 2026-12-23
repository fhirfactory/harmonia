/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a collection of business behavior organized by a chosen set of criteria. */
public class BusinessFunction extends BusinessElement {
    /** Creates a business function without digest entries. */
    public BusinessFunction() {
        this(ElementDigest.empty());
    }

    /** Creates a business function with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessFunction(ElementDigest digest) {
        super(digest);
    }
}
