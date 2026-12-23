/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a conceptual or physical place where architecture structure is located or behavior is performed. */
public class Location extends Element {
    /** Creates a location without digest entries. */
    public Location() {
        this(ElementDigest.empty());
    }

    /** Creates a location with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Location(ElementDigest digest) {
        super(digest);
    }
}
