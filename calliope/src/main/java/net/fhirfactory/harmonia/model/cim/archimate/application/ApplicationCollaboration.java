/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/**
 * Models collective application behavior performed by multiple application internal active-structure elements.
 * Use this concept for their collaboration as a whole; individual components retain their own identities.
 */
public class ApplicationCollaboration extends ApplicationElement {
    /** Creates a collaboration without digest entries. */
    public ApplicationCollaboration() {
        this(ElementDigest.empty());
    }

    /** Creates a collaboration carrying the supplied structural digest.
     * @param digest the ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationCollaboration(ElementDigest digest) {
        super(digest);
    }
}
