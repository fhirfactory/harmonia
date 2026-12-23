/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents explicitly exposed technology behavior available to its environment. */
public class TechnologyService extends TechnologyElement {
    /** Creates a technology service without digest entries. */
    public TechnologyService() {
        this(ElementDigest.empty());
    }

    /** Creates a technology service with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public TechnologyService(ElementDigest digest) {
        super(digest);
    }
}
