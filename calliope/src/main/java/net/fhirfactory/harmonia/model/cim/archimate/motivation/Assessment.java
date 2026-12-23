/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.motivation;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents analysis of the enterprise's state in relation to a driver. */
public class Assessment extends MotivationElement {
    /** Creates an assessment without digest entries. */
    public Assessment() {
        this(ElementDigest.empty());
    }

    /** Creates an assessment with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Assessment(ElementDigest digest) {
        super(digest);
    }
}
