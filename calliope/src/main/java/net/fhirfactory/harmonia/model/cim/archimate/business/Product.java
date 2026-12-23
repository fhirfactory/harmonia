/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.business;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a coherent offering of services or passive structure, presented as a whole with its contract. */
public class Product extends BusinessElement {
    /** Creates a product without digest entries. */
    public Product() {
        this(ElementDigest.empty());
    }

    /** Creates a product with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Product(ElementDigest digest) {
        super(digest);
    }
}
