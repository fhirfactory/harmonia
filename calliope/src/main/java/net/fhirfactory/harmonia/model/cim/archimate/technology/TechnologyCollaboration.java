/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents technology active-structure elements working together to perform collective behavior. */
public class TechnologyCollaboration extends TechnologyElement {
    /** Creates a technology collaboration without digest entries. */
    public TechnologyCollaboration() {
        this(ElementDigest.empty());
    }

    /** Creates a technology collaboration with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public TechnologyCollaboration(ElementDigest digest) {
        super(digest);
    }
}
