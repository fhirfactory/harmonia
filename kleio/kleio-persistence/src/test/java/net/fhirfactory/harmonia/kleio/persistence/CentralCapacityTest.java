/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.CentralCapacity.Work.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;
import org.junit.jupiter.api.*;

/** Exercise fixed shares without relying on the current cluster view or a database scheduler. */
class CentralCapacityTest {
    /** No peer can take the other's share, and a fenced holder cannot keep operating. */
    @Test @Timeout(5)
    void aggregateAndReservations() {
        var owner = new AtomicBoolean(true);
        var all = new ArrayList<CentralCapacity.Ticket>();
        for (int member = 0; member < 2; member++) {
            var capacity = new CentralCapacity(AuditTiming.supplied(), member, 2, owner::get);
            for (int i = 0; i < 2; i++) all.add(capacity.enter(OPTIONAL, 1));
            assertNull(capacity.enter(OPTIONAL, 1));
            for (int i = 0; i < 4; i++) all.add(capacity.enter(LIVE, 1));
            assertNull(capacity.enter(LIVE, 1));
            for (int i = 0; i < 2; i++) all.add(capacity.enter(RECOVERY, 1));
            assertNull(capacity.enter(RECOVERY, 1));
        }
        assertEquals(16, all.size());
        all.forEach(CentralCapacity.Ticket::check);
        owner.set(false);
        all.forEach(ticket -> assertThrows(SecurityException.class, ticket::check));
        all.forEach(CentralCapacity.Ticket::close);
    }

    /** A large assertion may bypass the queue only while execution resources are available. */
    @Test void directAdmission() {
        var capacity = new CentralCapacity(AuditTiming.supplied(), 0, 1, () -> true);
        try (var direct = capacity.enter(LIVE, 300L << 20)) {
            assertNotNull(direct);
            assertNull(capacity.enter(RECOVERY, 300L << 20));
        }
        try (var direct = capacity.enter(RECOVERY, 300L << 20)) { assertNotNull(direct); }
    }

    /** No peer can spend historical memory twice, including after a caller has abandoned its wait. */
    @Test @Timeout(5) void historicalReservations() {
        var capacity = new CentralCapacity(AuditTiming.supplied(), 0, 2, () -> true);
        var first = capacity.enter(LIVE, 0);
        try (var second = capacity.enter(RECOVERY, 0)) {
            assertThrows(CentralCapacity.Pressure.class, () ->
                    first.resolve(OptionalLong.empty(), limit -> fail("must refuse before allocation")));
            first.resolve(OptionalLong.of(140L << 20), limit -> {
                assertEquals(140L << 20, limit);
                first.close();
                assertThrows(CentralCapacity.Pressure.class, () ->
                        second.resolve(OptionalLong.empty(), ignored -> fail("worker still active")));
                return null;
            });
            second.resolve(OptionalLong.empty(), limit -> {
                assertEquals((512L << 20) / 3, limit);
                return null;
            });
            assertThrows(CentralCapacity.Pressure.class, () ->
                    second.resolve(OptionalLong.of(Long.MAX_VALUE), ignored -> fail()));
        }
        assertThrows(SecurityException.class, first::check);
    }

    /** Independent reservation and delivered size must agree even when a provider ignores its budget. */
    @Test void inaccurateHistoricalSize() {
        var until = java.time.Instant.parse("2090-01-01T00:00:00Z");
        var binding = new HistoricalEvidence.Binding(java.net.URI.create("urn:uuid:" + UUID.randomUUID()),
                "owner", null, null, null, java.time.Instant.EPOCH, "source", "proof", until, until, false);
        var history = new HistoricalEvidence() {
            /** Select this one controlled historical revision. */
            public Optional<Binding> select(net.fhirfactory.harmonia.model.core.information.entity.AuditParcel source) {
                return Optional.of(binding);
            }
            /** Underestimate the actual owner bytes deliberately. */
            public OptionalLong length(Binding ignored) { return OptionalLong.of(1); }
            /** This execution must use the bounded route. */
            public Resolution resolve(Binding ignored) { throw new AssertionError(); }
            /** Return an oversized answer despite explicit limits. */
            public Resolution resolve(Binding ignored, long limit) { return new Resolution(binding, new byte[2]); }
        };
        var capacity = new CentralCapacity(AuditTiming.supplied(), 0, 2, () -> true);
        try (var ticket = capacity.enter(LIVE, 0)) {
            assertThrows(CentralCapacity.Pressure.class, () ->
                    HistoricalEvidence.charged(history, binding, "unused", ticket));
        }
    }
}
