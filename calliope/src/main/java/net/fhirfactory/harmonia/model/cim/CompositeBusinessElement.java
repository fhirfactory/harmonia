/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessElement;

/**
 * Support base for business-layer elements that aggregate other business elements through actual containment.
 */
public abstract class CompositeBusinessElement extends BusinessElement {
    /** Creates a composite business element without matching descriptors. */
    public CompositeBusinessElement() {
        this(ElementDigest.empty());
    }

    /** Creates a composite business element with the supplied matching descriptors.
     * @param digest ordered descriptors used to identify or select this element in its model context
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected CompositeBusinessElement(ElementDigest digest) {
        super(digest);
    }
}