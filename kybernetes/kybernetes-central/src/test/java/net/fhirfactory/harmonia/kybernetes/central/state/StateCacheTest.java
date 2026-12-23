/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentRequirement;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import net.fhirfactory.harmonia.kybernetes.api.domain.RequirementOutcome;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetAuthoritySnapshot;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconciler;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Time-controlled tests for lease expiry and cached readiness re-evaluation. */
class StateCacheTest {
    private static final Instant START = Instant.parse("2026-12-13T00:00:00Z");

    @Test
    @DisplayName("KYBERNETES-STATUS-0002 expired observation withdraws cached target readiness")
    void cachedReadinessIsReevaluatedWhenObservationExpires() {
        MutableClock clock = new MutableClock(START);
        StateCache cache = new StateCache(new SynkrisisReconciler("Harmonia"), clock);
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=gateway"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174333")), 1);
        ComponentObservation observation = new ComponentObservation(identity, "gateway", Set.of("admission"),
                Availability.AVAILABLE, EvidenceQuality.VERIFIED, START.minusSeconds(1), START.plusSeconds(1));
        Instant readAt = START.minusSeconds(1);
        Instant validUntil = START.plusSeconds(10);
        CurrentStateSnapshot current = new CurrentStateSnapshot(1, readAt, validUntil, true,
                List.of(observation));
        OperationalTargetState target = new OperationalTargetState("harmonia", List.of(
                new ComponentRequirement("gateway", "admission", 1, Set.of())));
        TargetAuthoritySnapshot authority = new TargetAuthoritySnapshot(1L, target, ControlState.NONE,
                1, readAt, validUntil);

        assertTrue(cache.refresh(new ControlPlaneStateSnapshot(authority, current, readAt), false));
        assertEquals(SystemReadiness.OPERATIONAL, cache.current().orElseThrow().assessment().readiness());

        clock.advance(Duration.ofSeconds(2));

        var expired = cache.current().orElseThrow().assessment();
        assertEquals(SystemReadiness.INDETERMINATE, expired.readiness());
        assertEquals(RequirementOutcome.UNVERIFIED, expired.requirements().getFirst().outcome());
    }

    private static final class MutableClock extends Clock {
        private Instant current;

        private MutableClock(Instant current) {
            this.current = current;
        }

        private void advance(Duration duration) {
            current = current.plus(duration);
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
            return current;
        }
    }
}