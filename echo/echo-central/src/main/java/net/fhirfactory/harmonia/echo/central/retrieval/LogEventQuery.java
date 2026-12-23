/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * Canonical effective query created only after intersecting untrusted request filters with a verified Role scope.
 * Every query has a bounded non-empty UUIDv4 origin set and one absolute half-open interval, so persistence always
 * receives explicit limits rather than interpreting missing client fields as authority. This value selects records;
 * it does not carry or create the Themis permit that authorises retrieval.
 */
public record LogEventQuery(Set<UUID> originatingNodeIds, Instant fromInclusive, Instant toExclusive) {
    /**
     * Canonicalises the node set and rejects values that cannot safely represent a bounded effective query.
     *
     * @throws NullPointerException if a required query field or node is null
     * @throws IllegalArgumentException if nodes are not a non-empty UUIDv4 set of at most 256 entries or the interval
     * is not a non-empty start-inclusive/end-exclusive interval
     */
    public LogEventQuery {
        Objects.requireNonNull(originatingNodeIds, "originatingNodeIds");
        TreeSet<UUID> sorted = new TreeSet<>(Comparator.comparing(UUID::toString));
        for (UUID originatingNodeId : originatingNodeIds) {
            Objects.requireNonNull(originatingNodeId, "originatingNodeId");
            if (originatingNodeId.version() != 4) {
                throw new IllegalArgumentException("originating node identity must be an opaque UUIDv4");
            }
            sorted.add(originatingNodeId);
        }
        if (sorted.isEmpty() || sorted.size() > 256) {
            throw new IllegalArgumentException("effective query requires a bounded non-empty authorized node set");
        }
        originatingNodeIds = Collections.unmodifiableSet(sorted);
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toExclusive, "toExclusive");
        if (!fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("time interval must be non-empty and ordered");
        }
    }

}