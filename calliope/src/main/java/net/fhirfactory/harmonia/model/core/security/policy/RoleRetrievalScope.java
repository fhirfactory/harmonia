/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy;

import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * Immutable data-selection boundary attached directly to a Themis Role root. It limits which Echo records a separately
 * permitted retrieval operation may select; it is not an authorisation decision, does not inherit from composed
 * profiles, and cannot grant authority by itself. Originating nodes are opaque UUIDv4 identities, and the continuous
 * absolute historical interval includes its start and excludes its end. Invalid, empty or over-sized bounds are
 * rejected at construction so downstream retrieval code receives only a canonical scope value.
 */
public record RoleRetrievalScope(Set<UUID> originatingNodeIds, Instant fromInclusive, Instant toExclusive) {
    public static final int MAX_ORIGINATING_NODES = 256;

    /**
     * Validates and defensively orders the scope at its trust boundary.
     *
     * @throws NullPointerException if a required value or node identity is null
     * @throws IllegalArgumentException if nodes are not a non-empty bounded UUIDv4 set or the interval is not ordered
     */
    public RoleRetrievalScope {
        Objects.requireNonNull(originatingNodeIds, "originatingNodeIds");
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toExclusive, "toExclusive");
        TreeSet<UUID> sorted = new TreeSet<>(Comparator.comparing(UUID::toString));
        for (UUID nodeId : originatingNodeIds) {
            Objects.requireNonNull(nodeId, "originatingNodeId");
            if (nodeId.version() != 4) {
                throw new IllegalArgumentException("originating node identity must be UUIDv4");
            }
            sorted.add(nodeId);
        }
        if (sorted.isEmpty() || sorted.size() > MAX_ORIGINATING_NODES) {
            throw new IllegalArgumentException("originating node set must be non-empty and bounded");
        }
        if (!fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("retrieval interval must have a start before its exclusive end");
        }
        originatingNodeIds = Collections.unmodifiableSet(sorted);
    }

    /**
     * Checks exact node membership and start-inclusive/end-exclusive time membership without widening the scope.
     *
     * @param originatingNodeId record's source node
     * @param occurredAt record's absolute event time
     * @return true only when both values lie within this scope; null values never match
     */
    public boolean contains(UUID originatingNodeId, Instant occurredAt) {
        return originatingNodeId != null && occurredAt != null && originatingNodeIds.contains(originatingNodeId)
                && !occurredAt.isBefore(fromInclusive)
                && occurredAt.isBefore(toExclusive);
    }
}