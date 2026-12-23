/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents an element providing its functionality to another element. */
public class Serving extends Relationship {
    /** Creates a serving relation from the provider to its consumer.
     * @param source reference to the element providing functionality
     * @param target reference to the element using that functionality
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Serving(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates a serving relation with explicit matching descriptors.
     * @param source reference to the element providing functionality
     * @param target reference to the element using that functionality
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Serving(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}