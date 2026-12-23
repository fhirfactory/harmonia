/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.time.Instant;
import java.util.UUID;

/**
 * Optional, untrusted filters from an operator request. A null origin means the client did not narrow the node set;
 * null interval endpoints mean it did not narrow historical time. Neither omission removes the mandatory Themis Role
 * bound: {@link RetrievalScopeIntersection} forms the effective query exclusively from the verified scope and these
 * filters. This type is request data, not an authority representation.
 */
record RequestedLogEventFilters(UUID originatingNodeId, Instant fromInclusive, Instant toExclusive) {
    /** Rejects a partial interval and malformed time ordering before an effective query can be formed. */
    RequestedLogEventFilters {
        if ((fromInclusive == null) != (toExclusive == null)) {
            throw new IllegalArgumentException("time filtering requires a complete interval");
        }
        if (originatingNodeId != null && originatingNodeId.version() != 4) {
            throw new IllegalArgumentException("requested origin must be an opaque UUIDv4");
        }
        if (fromInclusive != null && !fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("requested interval must be non-empty and ordered");
        }
    }
}