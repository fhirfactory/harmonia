/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import org.junit.jupiter.api.Test;

class RetrievalScopeIntersectionTest {
    private static final UUID FIRST_NODE = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final UUID SECOND_NODE = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant END = Instant.parse("2027-01-01T00:00:00Z");
    private static final RoleRetrievalScope SCOPE = new RoleRetrievalScope(Set.of(FIRST_NODE, SECOND_NODE), START, END);

    @Test
    void noFiltersUseExactlyTheAuthorizedScope() {
        LogEventQuery query = RetrievalScopeIntersection.intersect(
                SCOPE, new RequestedLogEventFilters(null, null, null)).orElseThrow();

        assertEquals(Set.of(FIRST_NODE, SECOND_NODE), query.originatingNodeIds());
        assertEquals(START, query.fromInclusive());
        assertEquals(END, query.toExclusive());
    }

    @Test
    void partialOriginAndTimeFiltersNarrowButNeverExpandScope() {
        Instant requestedStart = START.plusSeconds(60);
        Instant requestedEnd = END.plusSeconds(60);
        LogEventQuery query = RetrievalScopeIntersection.intersect(SCOPE,
                new RequestedLogEventFilters(FIRST_NODE, requestedStart, requestedEnd)).orElseThrow();

        assertEquals(Set.of(FIRST_NODE), query.originatingNodeIds());
        assertEquals(requestedStart, query.fromInclusive());
        assertEquals(END, query.toExclusive());
    }

    @Test
    void disjointOriginOrTimeReturnsNoQuery() {
        UUID foreign = UUID.fromString("223e4567-e89b-42d3-a456-426614174001");
        assertTrue(RetrievalScopeIntersection.intersect(SCOPE,
                new RequestedLogEventFilters(foreign, null, null)).isEmpty());
        assertTrue(RetrievalScopeIntersection.intersect(SCOPE,
                new RequestedLogEventFilters(null, END, END.plusSeconds(1))).isEmpty());
    }

    @Test
    void intervalIntersectionPreservesInclusiveStartAndExclusiveEnd() {
        LogEventQuery query = RetrievalScopeIntersection.intersect(SCOPE,
                new RequestedLogEventFilters(null, START, END)).orElseThrow();

        assertEquals(START, query.fromInclusive());
        assertEquals(END, query.toExclusive());
    }
}