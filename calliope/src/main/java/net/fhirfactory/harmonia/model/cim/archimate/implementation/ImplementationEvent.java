/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.implementation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a state change related to implementation or migration of an architecture. */
public class ImplementationEvent extends ImplementationElement {
    /** Creates an implementation event without digest entries. */
    public ImplementationEvent() {
        this(ElementDigest.empty());
    }

    /** Creates an implementation event with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ImplementationEvent(ElementDigest digest) {
        super(digest);
    }
}
