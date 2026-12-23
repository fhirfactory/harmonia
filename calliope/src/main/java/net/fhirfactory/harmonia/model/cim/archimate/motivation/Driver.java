/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents an internal or external condition that motivates goals and enterprise change. */
public class Driver extends MotivationElement {
    /** Creates a driver without digest entries. */
    public Driver() {
        this(ElementDigest.empty());
    }

    /** Creates a driver with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Driver(ElementDigest digest) {
        super(digest);
    }
}
