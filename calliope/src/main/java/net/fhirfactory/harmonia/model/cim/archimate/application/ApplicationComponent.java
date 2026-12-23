/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/**
 * Represents a modular, replaceable unit of application functionality aligned with an implementation structure.
 * It is an application-layer architectural element, not by itself a running process or deployment instance.
 */
public class ApplicationComponent extends ApplicationElement {
    /** Creates an application component without digest entries. */
    public ApplicationComponent() {
        this(ElementDigest.empty());
    }

    /** Creates an application component with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ApplicationComponent(ElementDigest digest) {
        super(digest);
    }
}
