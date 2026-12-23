/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents a whole that consists of one or more constituent concepts. */
public class Composition extends Relationship {
    /** Creates a composition from the whole to one of its constituents.
     * @param source reference to the composite whole
     * @param target reference to a constituent concept
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Composition(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates a composition with explicit matching descriptors.
     * @param source reference to the composite whole
     * @param target reference to a constituent concept
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Composition(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}