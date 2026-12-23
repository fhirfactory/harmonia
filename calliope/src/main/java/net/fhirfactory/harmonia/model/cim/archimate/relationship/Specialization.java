/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents a source concept as a particular kind of the target concept. */
public class Specialization extends Relationship {
    /** Creates a specialization from the specific concept to its general concept.
     * @param source reference to the specialized concept
     * @param target reference to the more general concept
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Specialization(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates a specialization with explicit matching descriptors.
     * @param source reference to the specialized concept
     * @param target reference to the more general concept
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Specialization(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}