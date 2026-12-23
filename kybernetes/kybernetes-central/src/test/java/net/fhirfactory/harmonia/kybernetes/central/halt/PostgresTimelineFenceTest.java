/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Writer-fencing vectors for failover timeline monotonicity and split-brain prevention. */
class PostgresTimelineFenceTest {
    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");
    private static final Set<String> MEMBERS = Set.of("pg-primary", "pg-standby");
    private static final Set<String> OBSERVERS = Set.of("central-a", "central-b");

    @Test
    @DisplayName("KYBERNETES-STATE-0001 former primary is fenced below the promoted timeline")
    void lowerTimelineFormerPrimaryCannotWrite() {
        PostgresTimelineFence fence = fence();
        fence.observe(List.of(primary("central-a", "pg-primary", 4),
                standby("central-a", "pg-standby", 4)));
        assertTrue(fence.authorizeWriter("pg-primary", 4).permitted());

        fence.observe(List.of(fenced("central-a", "pg-primary", 4),
                primary("central-a", "pg-standby", 5),
                fenced("central-b", "pg-primary", 4), primary("central-b", "pg-standby", 5)));

        assertEquals("WRITER_TIMELINE_FENCED", fence.authorizeWriter("pg-primary", 4).reasonCode());
        assertTrue(fence.authorizeWriter("pg-standby", 5).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-STATE-0001 both writers are refused on a shared writable timeline")
    void splitBrainWritersAreBothRefused() {
        PostgresTimelineFence fence = fence();
        fence.observe(List.of(primary("central-a", "pg-primary", 8),
                primary("central-a", "pg-standby", 8),
                primary("central-b", "pg-primary", 8), primary("central-b", "pg-standby", 8)));

        assertEquals("MULTIPLE_WRITERS_ON_TIMELINE", fence.authorizeWriter("pg-primary", 8).reasonCode());
        assertEquals("MULTIPLE_WRITERS_ON_TIMELINE", fence.authorizeWriter("pg-standby", 8).reasonCode());
    }

    @Test
    @DisplayName("KYBERNETES-STATE-0001 writer evidence is rechecked for freshness at use")
    void expiredEvidenceCannotAuthorizeWriter() {
        MutableClock clock = new MutableClock(NOW);
        PostgresTimelineFence fence = new PostgresTimelineFence("prod", MEMBERS, OBSERVERS,
                Duration.ofSeconds(5), clock);
        fence.observe(List.of(primary("central-a", "pg-primary", 4),
                standby("central-a", "pg-standby", 4)));
        assertTrue(fence.authorizeWriter("pg-primary", 4).permitted());

        clock.advance(Duration.ofSeconds(6));

        assertEquals("WRITER_EVIDENCE_UNRESOLVED", fence.authorizeWriter("pg-primary", 4).reasonCode());
    }

    @Test
    @DisplayName("KYBERNETES-STATE-0001 non-authoritative samples cannot clear the writer fence")
    void unqualifiedEvidenceCannotAuthorizeWriter() {
        PostgresTimelineFence fence = fence();
        DatabaseMemberEvidence primary = new DatabaseMemberEvidence("prod", "pg-primary", "central-a",
                true, true, true, DatabaseMemberRole.PRIMARY, 4, false,
                NOW.minusSeconds(1), NOW.plusSeconds(5), false);
        DatabaseMemberEvidence standby = new DatabaseMemberEvidence("prod", "pg-standby", "central-a",
                true, true, false, DatabaseMemberRole.STANDBY, 4, false,
                NOW.minusSeconds(1), NOW.plusSeconds(5), false);

        fence.observe(List.of(primary, standby));

        assertEquals("WRITER_EVIDENCE_UNRESOLVED", fence.authorizeWriter("pg-primary", 4).reasonCode());
    }

    private static PostgresTimelineFence fence() {
        return new PostgresTimelineFence("prod", MEMBERS, OBSERVERS, Duration.ofSeconds(5),
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static final class MutableClock extends Clock {
        private final AtomicReference<Instant> instant;

        private MutableClock(Instant initial) {
            instant = new AtomicReference<>(initial);
        }

        private void advance(Duration duration) {
            instant.updateAndGet(current -> current.plus(duration));
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant.get();
        }
    }

    private static DatabaseMemberEvidence primary(String observer, String member, long timeline) {
        return evidence(observer, member, DatabaseMemberRole.PRIMARY, timeline, true, true, false);
    }

    private static DatabaseMemberEvidence standby(String observer, String member, long timeline) {
        return evidence(observer, member, DatabaseMemberRole.STANDBY, timeline, true, false, false);
    }

    private static DatabaseMemberEvidence fenced(String observer, String member, long timeline) {
        return evidence(observer, member, DatabaseMemberRole.FENCED, timeline, false, false, true);
    }

    private static DatabaseMemberEvidence evidence(String observer, String member, DatabaseMemberRole role,
                                                  long timeline, boolean read, boolean write, boolean fenced) {
        return new DatabaseMemberEvidence("prod", member, observer, true, read, write, role, timeline,
                fenced, NOW.minusSeconds(1), NOW.plusSeconds(5), true);
    }
}