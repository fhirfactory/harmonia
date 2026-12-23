/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents software that provides an environment for storing, executing, or using deployed software and data. */
public class SystemSoftware extends TechnologyElement {
    /** Creates a system-software element without digest entries. */
    public SystemSoftware() {
        this(ElementDigest.empty());
    }

    /** Creates a system-software element with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public SystemSoftware(ElementDigest digest) {
        super(digest);
    }
}
