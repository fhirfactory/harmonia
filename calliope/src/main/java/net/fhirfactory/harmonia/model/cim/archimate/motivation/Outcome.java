/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents an end result, effect, or consequence of a state of affairs. */
public class Outcome extends MotivationElement {
    /** Creates an outcome without digest entries. */
    public Outcome() {
        this(ElementDigest.empty());
    }

    /** Creates an outcome with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Outcome(ElementDigest digest) {
        super(digest);
    }
}
