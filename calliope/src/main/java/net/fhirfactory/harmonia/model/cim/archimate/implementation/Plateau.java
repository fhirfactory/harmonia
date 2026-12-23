/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a relatively stable architecture state that exists for a bounded period. */
public class Plateau extends ImplementationElement {
    /** Creates a plateau without digest entries. */
    public Plateau() {
        this(ElementDigest.empty());
    }

    /** Creates a plateau with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Plateau(ElementDigest digest) {
        super(digest);
    }
}
