/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents behavior or an active-structure element observing or acting on a passive-structure element. */
public class Access extends Relationship {
    /** Creates an access relation between the supplied endpoint references.
     * @param source reference to the source element
     * @param target reference to the accessed element
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Access(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates an access relation with explicit matching descriptors.
     * @param source reference to the source element
     * @param target reference to the accessed element
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Access(InternalReference source, InternalReference target, ElementDigest digest) {
        super(source, target, digest);
    }
}