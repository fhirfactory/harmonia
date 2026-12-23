/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents an ability an active structure element possesses. */
public class Capability extends StrategyElement {
    /** Creates a capability without digest entries. */
    public Capability() {
        this(ElementDigest.empty());
    }

    /** Creates a capability with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Capability(ElementDigest digest) {
        super(digest);
    }
}
