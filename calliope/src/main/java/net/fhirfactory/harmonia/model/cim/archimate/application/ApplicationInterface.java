/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a point of access through which application services are made available to a consumer. */
public class ApplicationInterface extends ApplicationElement {
    /** Creates an application interface without digest entries. */
    public ApplicationInterface() {
        this(ElementDigest.empty());
    }

    /** Creates an application interface with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationInterface(ElementDigest digest) {
        super(digest);
    }
}
