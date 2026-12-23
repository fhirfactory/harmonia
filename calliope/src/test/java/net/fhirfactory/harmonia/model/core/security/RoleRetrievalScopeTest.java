/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import org.junit.jupiter.api.Test;

class RoleRetrievalScopeTest {
    private static final UUID NODE = UUID.fromString("123e4567-e89b-42d3-a456-426614174000");
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant END = Instant.parse("2027-01-01T00:00:00Z");

    @Test
    void intervalIncludesStartAndExcludesEnd() {
        RoleRetrievalScope scope = new RoleRetrievalScope(Set.of(NODE), START, END);

        assertTrue(scope.contains(NODE, START));
        assertTrue(scope.contains(NODE, END.minusNanos(1)));
        assertFalse(scope.contains(NODE, END));
        assertFalse(scope.contains(UUID.fromString("223e4567-e89b-42d3-a456-426614174000"), START));
    }

    @Test
    void rejectsEmptyOversizedAndNonV4NodeSets() {
        assertThrows(IllegalArgumentException.class, () -> new RoleRetrievalScope(Set.of(), START, END));
        assertThrows(IllegalArgumentException.class, () -> new RoleRetrievalScope(
                java.util.stream.IntStream.range(0, RoleRetrievalScope.MAX_ORIGINATING_NODES + 1)
                        .mapToObj(index -> new UUID(0x4000000000000000L | index, 0x8000000000000000L | index))
                        .collect(java.util.stream.Collectors.toSet()), START, END));
        assertThrows(IllegalArgumentException.class, () -> new RoleRetrievalScope(
                Set.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000")), START, END));
    }

    @Test
    void rejectsEmptyOrInvertedIntervals() {
        assertThrows(IllegalArgumentException.class, () -> new RoleRetrievalScope(Set.of(NODE), START, START));
        assertThrows(IllegalArgumentException.class, () -> new RoleRetrievalScope(Set.of(NODE), END, START));
    }
}