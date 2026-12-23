/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents responsibility for performing specified behavior, assignable to a business actor. */
public class BusinessRole extends BusinessElement {
    /** Creates a business role without digest entries. */
    public BusinessRole() {
        this(ElementDigest.empty());
    }

    /** Creates a business role with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public BusinessRole(ElementDigest digest) {
        super(digest);
    }
}
