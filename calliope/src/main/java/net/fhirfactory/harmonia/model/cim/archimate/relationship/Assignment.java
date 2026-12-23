/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents allocation of responsibility, behavior performance, storage, or execution to an element. */
public class Assignment extends Relationship {
    /** Creates an assignment from the responsible or allocating element to its assigned target.
     * @param source reference to the assigning element
     * @param target reference to the element receiving the assignment
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Assignment(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates an assignment with explicit matching descriptors.
     * @param source reference to the assigning element
     * @param target reference to the element receiving the assignment
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Assignment(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}