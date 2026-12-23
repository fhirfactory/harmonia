/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a piece of data used or produced during software development, deployment, or IT operation. */
public class Artifact extends TechnologyElement {
    /** Creates an artifact without digest entries. */
    public Artifact() {
        this(ElementDigest.empty());
    }

    /** Creates an artifact with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Artifact(ElementDigest digest) {
        super(digest);
    }
}
