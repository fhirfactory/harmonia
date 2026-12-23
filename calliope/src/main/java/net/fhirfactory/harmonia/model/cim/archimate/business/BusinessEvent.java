/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a change of state relevant to the business. */
public class BusinessEvent extends BusinessElement {
    /** Creates a business event without digest entries. */
    public BusinessEvent() {
        this(ElementDigest.empty());
    }

    /** Creates a business event with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessEvent(ElementDigest digest) {
        super(digest);
    }
}
