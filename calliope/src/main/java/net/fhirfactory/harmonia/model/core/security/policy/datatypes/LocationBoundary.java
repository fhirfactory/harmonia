/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy.datatypes;

import java.util.Objects;

import net.fhirfactory.harmonia.model.core.security.policy.valuesets.BoundaryKind;
/**
 * Immutable location policy boundary descriptor.
 *
 * <p>R1/R2 adjudication supports only an explicit universal value. A
 * constrained descriptor is retained opaquely; geographic and client-origin
 * trust predicates are not evaluated by this foundation.</p>
 *
 * @param kind explicit boundary kind
 * @param opaqueDefinition uninterpreted constrained-boundary representation,
 *                         or {@code null} only for an explicit universal value
 */
public record LocationBoundary(BoundaryKind kind, String opaqueDefinition) {
    /** Validates that universal and constrained values are not conflated. */
    public LocationBoundary {
        Objects.requireNonNull(kind, "kind");
        if (kind == BoundaryKind.UNIVERSAL && opaqueDefinition != null) {
            throw new IllegalArgumentException("universal location boundary cannot carry a constraint");
        }
        if (kind == BoundaryKind.CONSTRAINED
                && (opaqueDefinition == null || opaqueDefinition.isBlank())) {
            throw new IllegalArgumentException("constrained location boundary requires an opaque definition");
        }
    }

    /** Creates the only location boundary executable by this foundation. */
    public static LocationBoundary universal() {
        return new LocationBoundary(BoundaryKind.UNIVERSAL, null);
    }

    /** Retains a constrained value without asserting R1/R2 predicate semantics. */
    public static LocationBoundary constrained(String opaqueDefinition) {
        return new LocationBoundary(BoundaryKind.CONSTRAINED, opaqueDefinition);
    }

    /** {@return whether the boundary is supported by R1/R2 adjudication.} */
    public boolean isSupportedForR1R2() {
        return kind == BoundaryKind.UNIVERSAL;
    }
}