/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents coordinated implementation actions planned to achieve results within time and resource limits. */
public class WorkPackage extends ImplementationElement {
    /** Creates a work package without digest entries. */
    public WorkPackage() {
        this(ElementDigest.empty());
    }

    /** Creates a work package with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public WorkPackage(ElementDigest digest) {
        super(digest);
    }
}
