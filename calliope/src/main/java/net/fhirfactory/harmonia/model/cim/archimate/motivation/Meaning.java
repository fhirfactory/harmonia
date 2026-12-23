/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents knowledge or an interpretation assigned to a concept in a particular context. */
public class Meaning extends MotivationElement {
    /** Creates a meaning element without digest entries. */
    public Meaning() {
        this(ElementDigest.empty());
    }

    /** Creates a meaning element with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Meaning(ElementDigest digest) {
        super(digest);
    }
}
