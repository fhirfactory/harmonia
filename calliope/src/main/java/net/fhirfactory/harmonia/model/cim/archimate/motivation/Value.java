/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents the relative worth, utility, or importance attributed to a concept. */
public class Value extends MotivationElement {
    /** Creates a value element without digest entries. */
    public Value() {
        this(ElementDigest.empty());
    }

    /** Creates a value element with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Value(ElementDigest digest) {
        super(digest);
    }
}
