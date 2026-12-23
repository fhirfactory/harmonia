/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a role whose interests are affected by the outcomes of an architecture. */
public class Stakeholder extends MotivationElement {
    /** Creates a stakeholder without digest entries. */
    public Stakeholder() {
        this(ElementDigest.empty());
    }

    /** Creates a stakeholder with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Stakeholder(ElementDigest digest) {
        super(digest);
    }
}
