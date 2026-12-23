/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents an element playing a critical role in creating, achieving, sustaining, or operating another element. */
public class Realization extends Relationship {
    /** Creates a realization from the realizing element to the realized abstraction.
     * @param source reference to the realizing element
     * @param target reference to the element being realized
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Realization(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates a realization with explicit matching descriptors.
     * @param source reference to the realizing element
     * @param target reference to the element being realized
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Realization(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}