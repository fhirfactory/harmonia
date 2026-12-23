/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;

/**
 * Derives an effective Echo query by narrowing, never broadening, a Themis-authorized root-Role scope. An optional
 * origin filter selects at most one member of the permitted node set; an optional time filter is clipped to the
 * scope's continuous absolute interval. Missing filters retain the complete corresponding Role boundary. A disjoint
 * request yields no query (an authorised empty result), not a denial or an unrestricted fallback; callers must
 * establish Themis permission and a valid scope before invoking this intersection.
 */
public final class RetrievalScopeIntersection {
    private RetrievalScopeIntersection() {
    }

    /**
     * Intersects request filters with scope using start-inclusive/end-exclusive time semantics.
     *
     * @param requested optional client-selected origin and/or historical interval
     * @param scope verified root-Role boundary from the permitting Themis revision
     * @return the bounded effective query, or empty when the valid requested subset has no overlap
     * @throws NullPointerException if request or verified scope is absent
     */
    public static Optional<LogEventQuery> intersect(
            RoleRetrievalScope scope, RequestedLogEventFilters requested) {
        if (scope == null || requested == null) {
            throw new IllegalArgumentException("verified Role scope and requested filters are required");
        }
        Set<UUID> origins = requested.originatingNodeId() == null
                ? scope.originatingNodeIds()
                : scope.originatingNodeIds().contains(requested.originatingNodeId())
                        ? Set.of(requested.originatingNodeId()) : Set.of();
        if (origins.isEmpty()) {
            return Optional.empty();
        }
        Instant from = requested.fromInclusive() == null || scope.fromInclusive().isAfter(requested.fromInclusive())
                ? scope.fromInclusive() : requested.fromInclusive();
        Instant to = requested.toExclusive() == null || scope.toExclusive().isBefore(requested.toExclusive())
                ? scope.toExclusive() : requested.toExclusive();
        if (!from.isBefore(to)) {
            return Optional.empty();
        }
        return Optional.of(new LogEventQuery(origins, from, to));
    }
}