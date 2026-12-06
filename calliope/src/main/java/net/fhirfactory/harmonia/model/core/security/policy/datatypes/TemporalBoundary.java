/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy.datatypes;

import java.util.Objects;

import net.fhirfactory.harmonia.model.core.security.policy.valuesets.BoundaryKind;
/**
 * Immutable temporal policy boundary descriptor.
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
    /** Validates that universal and constrained values are not conflated. */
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

    /** Creates the only temporal boundary executable by this foundation. */
    public static TemporalBoundary universal() {
        return new TemporalBoundary(BoundaryKind.UNIVERSAL, null);
    }

    /** Retains a constrained value without asserting R1/R2 predicate semantics. */
    public static TemporalBoundary constrained(String opaqueDefinition) {
        return new TemporalBoundary(BoundaryKind.CONSTRAINED, opaqueDefinition);
    }

    /** {@return whether the boundary is supported by R1/R2 adjudication.} */
    public boolean isSupportedForR1R2() {
        return kind == BoundaryKind.UNIVERSAL;
    }
}