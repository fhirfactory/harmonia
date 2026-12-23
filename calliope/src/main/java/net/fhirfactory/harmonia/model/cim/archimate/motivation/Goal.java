/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a high-level intention, direction, or desired end state for an organization and its stakeholders. */
public class Goal extends MotivationElement {
    /** Creates a goal without digest entries. */
    public Goal() {
        this(ElementDigest.empty());
    }

    /** Creates a goal with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Goal(ElementDigest digest) {
        super(digest);
    }
}
