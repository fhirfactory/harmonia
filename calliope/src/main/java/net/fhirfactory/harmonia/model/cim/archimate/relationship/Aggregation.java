/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents a whole that combines other concepts without asserting composition-level ownership. */
public class Aggregation extends Relationship {
    /** Creates an aggregation from the source element to the aggregated element.
     * @param source reference to the combining whole
     * @param target reference to a concept included in the aggregate
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Aggregation(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates an aggregation with explicit matching descriptors.
     * @param source reference to the combining whole
     * @param target reference to a concept included in the aggregate
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Aggregation(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}