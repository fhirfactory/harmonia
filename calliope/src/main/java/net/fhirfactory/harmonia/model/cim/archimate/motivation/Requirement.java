/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a need statement specifying a property applicable to a particular system. */
public class Requirement extends MotivationElement {
    /** Creates a requirement without digest entries. */
    public Requirement() {
        this(ElementDigest.empty());
    }

    /** Creates a requirement with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Requirement(ElementDigest digest) {
        super(digest);
    }
}
