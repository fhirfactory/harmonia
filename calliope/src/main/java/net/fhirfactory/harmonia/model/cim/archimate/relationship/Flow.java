/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents a transfer from one element to another. */
public class Flow extends Relationship {
    /** Creates a flow from its source to its destination.
     * @param source reference to the transferring element
     * @param target reference to the receiving element
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Flow(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates a flow with explicit matching descriptors.
     * @param source reference to the transferring element
     * @param target reference to the receiving element
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Flow(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}