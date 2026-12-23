/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents business active-structure elements working together to perform collective behavior. */
public class BusinessCollaboration extends BusinessElement {
    /** Creates a business collaboration without digest entries. */
    public BusinessCollaboration() {
        this(ElementDigest.empty());
    }

    /** Creates a business collaboration with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessCollaboration(ElementDigest digest) {
        super(digest);
    }
}
