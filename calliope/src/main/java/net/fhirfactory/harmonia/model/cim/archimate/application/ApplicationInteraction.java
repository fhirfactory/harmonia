/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a unit of collective application behavior performed by collaborating application components. */
public class ApplicationInteraction extends ApplicationElement {
    /** Creates an application interaction without digest entries. */
    public ApplicationInteraction() {
        this(ElementDigest.empty());
    }

    /** Creates an application interaction with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationInteraction(ElementDigest digest) {
        super(digest);
    }
}
