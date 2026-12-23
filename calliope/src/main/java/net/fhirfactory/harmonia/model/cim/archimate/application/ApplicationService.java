/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents explicitly exposed application behavior offered to the surrounding environment. */
public class ApplicationService extends ApplicationElement {
    /** Creates an application service without digest entries. */
    public ApplicationService() {
        this(ElementDigest.empty());
    }

    /** Creates an application service with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationService(ElementDigest digest) {
        super(digest);
    }
}
