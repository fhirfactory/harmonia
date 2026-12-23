/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a statement of difference between two architecture plateaus. */
public class Gap extends ImplementationElement {
    /** Creates an implementation gap without digest entries. */
    public Gap() {
        this(ElementDigest.empty());
    }

    /** Creates an implementation gap with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Gap(ElementDigest digest) {
        super(digest);
    }
}
