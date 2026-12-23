/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/**
 * Represents an agreement between provider and consumer that specifies product rights, obligations, and interaction
 * terms.
 */
public class Contract extends BusinessElement {
    /** Creates a contract without digest entries. */
    public Contract() {
        this(ElementDigest.empty());
    }

    /** Creates a contract with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Contract(ElementDigest digest) {
        super(digest);
    }
}
