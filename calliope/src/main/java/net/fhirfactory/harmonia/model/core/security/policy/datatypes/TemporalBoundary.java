/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.BoundaryKind;
/**
 * Immutable temporal policy boundary descriptor used to distinguish an explicit universal condition
 * from a retained but currently unevaluable constraint.
 *
 * <p>R1/R2 adjudication supports only {@link BoundaryKind#UNIVERSAL}. A
 * constrained descriptor is retained without interpreting its payload because
 * richer temporal predicates are deferred and their consumer semantics are not
 * established by this foundation.</p>
 *
 * @param kind explicit boundary kind
 * @param opaqueDefinition uninterpreted constrained-boundary representation,
 *                         or {@code null} only for an explicit universal value
 */
public record TemporalBoundary(BoundaryKind kind, String opaqueDefinition) {
    /**
     * Rejects ambiguous encodings so absence of a temporal constraint cannot be inferred from null.
     *
     * @param kind explicit universal or constrained kind
     * @param opaqueDefinition uninterpreted constrained definition, absent only for universal
     * @throws NullPointerException if kind is {@code null}
     * @throws IllegalArgumentException if a universal value carries a definition or a constrained value lacks one
     */
    public TemporalBoundary {
        Objects.requireNonNull(kind, "kind");
        if (kind == BoundaryKind.UNIVERSAL && opaqueDefinition != null) {
            throw new IllegalArgumentException("universal temporal boundary cannot carry a constraint");
        }
        if (kind == BoundaryKind.CONSTRAINED
                && (opaqueDefinition == null || opaqueDefinition.isBlank())) {
            throw new IllegalArgumentException("constrained temporal boundary requires an opaque definition");
        }
    }

    /**
     * Creates the only temporal form supported by current R1/R2 policy evaluation.
     *
     * @return an explicit universal temporal boundary
     */
    public static TemporalBoundary universal() {
        return new TemporalBoundary(BoundaryKind.UNIVERSAL, null);
    }

    /**
     * Retains a constrained value without inventing time-window evaluation semantics.
     *
     * @param opaqueDefinition non-blank representation of the constrained boundary
     * @return constrained descriptor whose runtime support check is false
     * @throws NullPointerException if the definition is {@code null}
     * @throws IllegalArgumentException if the definition is blank
     */
    public static TemporalBoundary constrained(String opaqueDefinition) {
        return new TemporalBoundary(BoundaryKind.CONSTRAINED, opaqueDefinition);
    }

    /**
     * Indicates whether current policy evaluation can safely apply this boundary.
     *
     * @return {@code true} only for an explicit universal boundary
     */
    public boolean isSupportedForR1R2() {
        return kind == BoundaryKind.UNIVERSAL;
    }
}