/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a change of state relevant to application behavior or structure. */
public class ApplicationEvent extends ApplicationElement {
    /** Creates an application event without digest entries. */
    public ApplicationEvent() {
        this(ElementDigest.empty());
    }

    /** Creates an application event with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationEvent(ElementDigest digest) {
        super(digest);
    }
}
