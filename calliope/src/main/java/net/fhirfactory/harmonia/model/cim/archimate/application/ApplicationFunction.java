/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents automated application behavior that an application component can perform. */
public class ApplicationFunction extends ApplicationElement {
    /** Creates an application function without digest entries. */
    public ApplicationFunction() {
        this(ElementDigest.empty());
    }

    /** Creates an application function with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationFunction(ElementDigest digest) {
        super(digest);
    }
}
