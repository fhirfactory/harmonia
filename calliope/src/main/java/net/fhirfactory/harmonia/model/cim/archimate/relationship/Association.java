/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;

/** Represents a relationship whose meaning is not expressed by a more specific ArchiMate relationship. */
public class Association extends Relationship {
    /** Whether this represented association distinguishes source-to-target direction. */
    private final boolean directed;

    /** Creates an undirected association between two endpoint references.
     * @param source reference to the source endpoint
     * @param target reference to the target endpoint
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Association(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Creates an association with an explicit direction flag and no digest entries.
     * @param source reference to the source endpoint
     * @param target reference to the target endpoint
     * @param directed whether source-to-target order is significant for this represented association
     * @throws NullPointerException if either endpoint is {@code null}
     */
    public Association(InternalReference source, InternalReference target, boolean directed) {
        this(source, target, directed, ElementDigest.empty());
    }

    /** Creates an undirected association carrying the supplied structural digest.
     * @param source reference to the source endpoint
     * @param target reference to the target endpoint
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Association(InternalReference source, InternalReference target, ElementDigest digest) {
        this(source, target, false, digest);
    }

    /** Creates an association with explicit direction and structural digest.
     * @param source reference to the source endpoint
     * @param target reference to the target endpoint
     * @param directed whether source-to-target order is significant for this represented association
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    public Association(InternalReference source, InternalReference target, boolean directed, ElementDigest digest) {
        super(source, target, digest);
        this.directed = directed;
    }

    /** Returns whether the representation distinguishes the source-to-target direction.
     * @return {@code true} when endpoint order is significant; otherwise {@code false}
     */
    public boolean directed() {
        return directed;
    }
}