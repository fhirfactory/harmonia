/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a physical information-technology resource on which software or artifacts can be deployed. */
public class Device extends TechnologyElement {
    /** Creates a device without digest entries. */
    public Device() {
        this(ElementDigest.empty());
    }

    /** Creates a device with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Device(ElementDigest digest) {
        super(digest);
    }
}
