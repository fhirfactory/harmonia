/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents technology structures and behavior that connect computational resources for data communication. */
public class CommunicationNetwork extends TechnologyElement {
    /** Creates a communication network without digest entries. */
    public CommunicationNetwork() {
        this(ElementDigest.empty());
    }

    /** Creates a communication network with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public CommunicationNetwork(ElementDigest digest) {
        super(digest);
    }
}
