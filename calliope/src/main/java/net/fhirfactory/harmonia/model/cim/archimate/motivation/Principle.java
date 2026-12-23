/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents an intent statement expressing a general property for systems in an architectural context. */
public class Principle extends MotivationElement {
    /** Creates a principle without digest entries. */
    public Principle() {
        this(ElementDigest.empty());
    }

    /** Creates a principle with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Principle(ElementDigest digest) {
        super(digest);
    }
}
