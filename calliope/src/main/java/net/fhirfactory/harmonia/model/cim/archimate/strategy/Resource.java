/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents an asset owned or controlled by an individual or organization. */
public class Resource extends StrategyElement {
    /** Creates a resource without digest entries. */
    public Resource() {
        this(ElementDigest.empty());
    }

    /** Creates a resource with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Resource(ElementDigest digest) {
        super(digest);
    }
}
