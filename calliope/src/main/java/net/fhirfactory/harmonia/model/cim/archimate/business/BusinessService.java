/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents explicitly exposed behavior offered by business actors, roles, or collaborations. */
public class BusinessService extends BusinessElement {
    /** Creates a business service without digest entries. */
    public BusinessService() {
        this(ElementDigest.empty());
    }

    /** Creates a business service with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessService(ElementDigest digest) {
        super(digest);
    }
}
