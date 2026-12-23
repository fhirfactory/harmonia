/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents an element affecting the achievement or implementation of a motivation element. */
public class Influence extends Relationship {
    /** Creates an influence from a source concept to an affected motivation concept.
     * @param source reference to the influencing concept
     * @param target reference to the influenced concept
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Influence(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates an influence with explicit matching descriptors.
     * @param source reference to the influencing concept
     * @param target reference to the influenced concept
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Influence(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}