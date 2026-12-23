/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.technology;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a computational or physical resource that hosts, manipulates, or interacts with other resources. */
public class Node extends TechnologyElement {
    /** Creates a node without digest entries. */
    public Node() {
        this(ElementDigest.empty());
    }

    /** Creates a node with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public Node(ElementDigest digest) {
        super(digest);
    }
}
