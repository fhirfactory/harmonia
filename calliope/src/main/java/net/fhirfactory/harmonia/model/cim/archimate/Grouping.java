/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Groups architecture concepts that share a characteristic without asserting a domain-specific relationship. */
public class Grouping extends Element {
    /** Creates an empty grouping element without digest entries. */
    public Grouping() {
        this(ElementDigest.empty());
    }

    /** Creates a grouping element with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Grouping(ElementDigest digest) {
        super(digest);
    }
}
