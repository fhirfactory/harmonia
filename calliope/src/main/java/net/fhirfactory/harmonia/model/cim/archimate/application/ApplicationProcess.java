/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a sequence of application behaviors that achieves a defined result. */
public class ApplicationProcess extends ApplicationElement {
    /** Creates an application process without digest entries. */
    public ApplicationProcess() {
        this(ElementDigest.empty());
    }

    /** Creates an application process with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationProcess(ElementDigest digest) {
        super(digest);
    }
}
