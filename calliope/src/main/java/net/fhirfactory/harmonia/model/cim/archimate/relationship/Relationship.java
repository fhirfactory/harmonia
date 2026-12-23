/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;

/**
 * Base for ArchiMate relationships with semantic source and target endpoints, optional endpoint roles, meaning,
 * effective period, and model-local matching descriptors. Direction semantics are defined by each concrete relation.
 */
public abstract class Relationship extends Element {
    /** Reference identifying the semantic source endpoint. */
    private final InternalReference source;
    /** Reference identifying the semantic target endpoint. */
    private final InternalReference target;
    /** Optional role attributed to the source endpoint. */
    private Coding sourceRole;
    /** Optional role attributed to the target endpoint. */
    private Coding targetRole;
    /** Optional coded interpretation of this relationship. */
    private Coding meaning;
    /** Optional period during which this relationship applies. */
    private Period effective;

    /** Initializes a relationship with endpoint references and an empty digest.
     * @param source reference identifying the source endpoint
     * @param target reference identifying the target endpoint
     * @throws NullPointerException if either endpoint is {@code null}
     */
    protected Relationship(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    /** Initializes a relationship with endpoint references and matching descriptors.
     * @param source reference identifying the source endpoint
     * @param target reference identifying the target endpoint
     * @param digest ordered matching descriptors for this relationship
     * @throws NullPointerException if an endpoint or {@code digest} is {@code null}
     */
    protected Relationship(InternalReference source, InternalReference target, ElementDigest digest) {
        super(digest);
        this.source = Objects.requireNonNull(source, "source");
        this.target = Objects.requireNonNull(target, "target");
    }

    /** Returns the reference that identifies this relationship's source endpoint.
     * @return non-null source endpoint reference
     */
    public final InternalReference source() {
        return source;
    }

    /** Returns the reference that identifies this relationship's target endpoint.
     * @return non-null target endpoint reference
     */
    public final InternalReference target() {
        return target;
    }

    /** Returns the optional role attributed to the source endpoint.
     * @return source role, or empty when no role is recorded
     */
    public final Optional<Coding> sourceRole() {
        return Optional.ofNullable(sourceRole);
    }

    /** Sets the source endpoint role; {@code null} clears it.
     * @param sourceRole coded role for the source endpoint, or {@code null} to clear the role
     */
    public final void setSourceRole(Coding sourceRole) {
        this.sourceRole = sourceRole;
    }

    /** Returns the optional role attributed to the target endpoint.
     * @return target role, or empty when no role is recorded
     */
    public final Optional<Coding> targetRole() {
        return Optional.ofNullable(targetRole);
    }

    /** Sets the target endpoint role; {@code null} clears it.
     * @param targetRole coded role for the target endpoint, or {@code null} to clear the role
     */
    public final void setTargetRole(Coding targetRole) {
        this.targetRole = targetRole;
    }

    /** Returns the optional coded interpretation of this relationship.
     * @return relationship meaning, or empty when none is recorded
     */
    public final Optional<Coding> meaning() {
        return Optional.ofNullable(meaning);
    }

    /** Sets the coded interpretation; {@code null} removes the recorded meaning.
     * @param meaning coded interpretation, or {@code null} to clear it
     */
    public final void setMeaning(Coding meaning) {
        this.meaning = meaning;
    }

    /** Returns the optional period during which the relationship applies.
     * @return effective period, or empty when no period is recorded
     */
    public final Optional<Period> effective() {
        return Optional.ofNullable(effective);
    }

    /** Sets the relationship's effective period; {@code null} removes the period.
     * @param effective period of applicability, or {@code null} when no period is specified
     */
    public final void setEffective(Period effective) {
        this.effective = effective;
    }

    /** Appends the mandatory endpoints to the element's collected references in source-target order.
     * @param references accumulator receiving references for validation and navigation
     */
    @Override
    protected final void collectReferences(List<InternalReference> references) {
        references.add(source);
        references.add(target);
    }
}