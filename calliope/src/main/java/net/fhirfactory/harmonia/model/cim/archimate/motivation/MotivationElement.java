/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Base type for concepts that express the reasons, intentions, and constraints behind architecture. */
public abstract class MotivationElement extends Element {
    /** Creates a motivation element without digest entries. */
    public MotivationElement() {
        this(ElementDigest.empty());
    }

    /** Creates a motivation element with its structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected MotivationElement(ElementDigest digest) {
        super(digest);
    }
}
