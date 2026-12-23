/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents data structured for automated processing by application behavior. */
public class DataObject extends ApplicationElement {
    /** Creates a data object without digest entries. */
    public DataObject() {
        this(ElementDigest.empty());
    }

    /** Creates a data object with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public DataObject(ElementDigest digest) {
        super(digest);
    }
}
