/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a limitation on architecture content or on the process of implementing it. */
public class Constraint extends MotivationElement {
    /** Creates a constraint without digest entries. */
    public Constraint() {
        this(ElementDigest.empty());
    }

    /** Creates a constraint with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Constraint(ElementDigest digest) {
        super(digest);
    }
}
