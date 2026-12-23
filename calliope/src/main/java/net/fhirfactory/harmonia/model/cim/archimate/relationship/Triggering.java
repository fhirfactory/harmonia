/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents a temporal or causal dependency between elements. */
public class Triggering extends Relationship {
    /** Creates a triggering relation from the initiating event or behavior to its consequence.
     * @param source reference to the initiating element
     * @param target reference to the triggered element
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Triggering(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates a triggering relation with explicit matching descriptors.
     * @param source reference to the initiating element
     * @param target reference to the triggered element
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Triggering(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}