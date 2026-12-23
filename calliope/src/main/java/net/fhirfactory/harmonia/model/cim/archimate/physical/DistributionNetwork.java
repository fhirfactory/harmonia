/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.physical;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a physical network used to transport materials or energy. */
public class DistributionNetwork extends PhysicalElement {
    /** Creates a distribution network without digest entries. */
    public DistributionNetwork() {
        this(ElementDigest.empty());
    }

    /** Creates a distribution network with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public DistributionNetwork(ElementDigest digest) {
        super(digest);
    }
}
