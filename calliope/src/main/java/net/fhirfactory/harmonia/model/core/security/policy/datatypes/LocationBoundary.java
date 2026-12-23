/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.BoundaryKind;
/**
 * Immutable location policy boundary descriptor used by shared policy models without introducing a
 * geographic implementation dependency.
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
    /**
     * Keeps the explicit universal value distinct from an opaque constraint that this foundation cannot evaluate.
     *
     * @param kind whether the boundary is universal or constrained
     * @param opaqueDefinition uninterpreted constrained definition, absent only for universal
     * @throws NullPointerException if kind is {@code null}
     * @throws IllegalArgumentException if a universal value carries a definition or a constrained value lacks one
     */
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

    /**
     * Creates the only location form executable by the current R1/R2 adjudicator.
     *
     * @return an explicit universal location boundary
     */
    public static LocationBoundary universal() {
        return new LocationBoundary(BoundaryKind.UNIVERSAL, null);
    }

    /**
     * Preserves a constrained location definition for future governed interpretation without evaluating it now.
     *
     * @param opaqueDefinition non-blank representation of the constrained boundary
     * @return constrained descriptor whose runtime support check is false
     * @throws NullPointerException if the definition is {@code null}
     * @throws IllegalArgumentException if the definition is blank
     */
    public static LocationBoundary constrained(String opaqueDefinition) {
        return new LocationBoundary(BoundaryKind.CONSTRAINED, opaqueDefinition);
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