/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents an ordered sequence of business behavior that achieves a defined result. */
public class BusinessProcess extends BusinessElement {
    /** Creates a business process without digest entries. */
    public BusinessProcess() {
        this(ElementDigest.empty());
    }

    /** Creates a business process with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessProcess(ElementDigest digest) {
        super(digest);
    }
}
