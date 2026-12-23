/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentRequirement;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.halt.ControlDirectivePublisher;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseIndependentHaltCoordinator;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseMemberEvidence;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseMemberRole;
import net.fhirfactory.harmonia.kybernetes.central.halt.HaltPropagationState;
import net.fhirfactory.harmonia.kybernetes.central.halt.PairLossQualifier;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlStateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetAuthoritySnapshot;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconciler;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves the Central recovery orchestration advances once, reuses peer state, and retries clear publication. */
class DatabaseIndependentHaltRecoveryTest {
    private static final Instant NOW = Instant.parse("2026-12-15T08:00:00Z");
    private static final Duration PROBE_LIFETIME = Duration.ofSeconds(10);

    @Test
    @DisplayName("KYBERNETES-HALT-0002 recovery retries failed clear and reuses the already advanced epoch")
    void failedClearRetriesWithoutAdvancingTheEpochTwice() {
        TestControlStore controls = new TestControlStore(new JdbcControlStateStore.ControlStateValue(
                ControlState.NONE, 4));
        AtomicBoolean failFirstClear = new AtomicBoolean(true);
        List<ControlDirective> published = new ArrayList<>();
        MutableClock clock = new MutableClock(NOW);
        DatabaseIndependentHaltCoordinator coordinator = coordinator((directive) -> {
            if (directive.action() == ControlDirective.Action.SYSTEM_HALT_CLEAR
                    && failFirstClear.compareAndSet(true, false)) {
                throw new IllegalStateException("clear transport unavailable");
            }
            published.add(directive);
        }, clock);
        coordinator.evaluatePairLoss(pairEvidence(false), 4, 7);
        List<DatabaseMemberEvidence> survivorEvidence = pairEvidence(true);
        clock.advance(Duration.ofSeconds(1));
        coordinator.evaluatePairLoss(survivorEvidence, 4, 7);
        DatabaseIndependentHaltRecovery recovery = recovery(controls, coordinator, survivorEvidence, clock);

        HaltPropagationState failed = recovery.attempt();

        assertTrue(failed.halted());
        assertEquals("SYSTEM_HALT_CLEAR_PROPAGATION_UNRESOLVED", failed.reasonCode());
        assertEquals(1, controls.advances.get());
        assertEquals(5, controls.current().controlEpoch());
        assertEquals("SYSTEM_HALT", coordinator.currentState().directiveAction());

        coordinator.evaluatePairLoss(survivorEvidence, 5, 7);
        HaltPropagationState cleared = recovery.attempt();

        assertFalse(cleared.halted());
        assertFalse(coordinator.isHalted());
        assertEquals(1, controls.advances.get(), "retry reuses the epoch already advanced by the first attempt");
        assertEquals(ControlDirective.Action.SYSTEM_HALT_CLEAR, published.getLast().action());
        coordinator.evaluatePairLoss(survivorEvidence, 5, 7);
        assertEquals(ControlDirective.Action.SYSTEM_HALT_CLEAR, published.getLast().action(),
                "the existing clear frame is re-published for peer catch-up");
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002 a peer-advanced NONE epoch is reused without another CAS")
    void reusesPeerAdvancedControlEpoch() {
        TestControlStore controls = new TestControlStore(new JdbcControlStateStore.ControlStateValue(
                ControlState.NONE, 5));
        List<ControlDirective> published = new ArrayList<>();
        MutableClock clock = new MutableClock(NOW);
        DatabaseIndependentHaltCoordinator coordinator = coordinator(published::add, clock);
        coordinator.evaluatePairLoss(pairEvidence(false), 4, 7);
        List<DatabaseMemberEvidence> survivorEvidence = pairEvidence(true);
        clock.advance(Duration.ofSeconds(1));
        coordinator.evaluatePairLoss(survivorEvidence, 4, 7);

        HaltPropagationState result = recovery(controls, coordinator, survivorEvidence, clock).attempt();

        assertFalse(result.halted());
        assertEquals(0, controls.advances.get(), "the peer's epoch transition is not duplicated");
        assertEquals(5, controls.current().controlEpoch());
        assertEquals(ControlDirective.Action.SYSTEM_HALT_CLEAR, published.getLast().action());
    }

    private static DatabaseIndependentHaltRecovery recovery(TestControlStore controls,
                                                            DatabaseIndependentHaltCoordinator coordinator,
                                                            List<DatabaseMemberEvidence> probes, Clock clock) {
        CentralEngineSettings settings = settings();
        return new DatabaseIndependentHaltRecovery(settings, controls,
                () -> source(controls.current(), clock.instant()), coordinator, () -> probes,
                now -> services(now), snapshot -> true, clock,
                DatabaseIndependentHaltRecoveryTest::projection);
    }

    private static DatabaseIndependentHaltCoordinator coordinator(ControlDirectivePublisher publisher, Clock clock) {
        DatabaseIndependentHaltCoordinator coordinator = new DatabaseIndependentHaltCoordinator("central-a",
                "Harmonia", Set.of("pg-primary", "pg-standby"), PROBE_LIFETIME,
                new PairLossQualifier(), publisher, clock);
        coordinator.updateKnownRecipients(Set.of("agent-a:1"));
        return coordinator;
    }

    private static List<DatabaseMemberEvidence> pairEvidence(boolean survivor) {
        List<DatabaseMemberEvidence> evidence = new ArrayList<>();
        for (String observer : Set.of("central-a", "central-b")) {
            evidence.add(member(observer, "pg-primary", survivor, survivor
                    ? DatabaseMemberRole.PRIMARY : DatabaseMemberRole.FENCED));
            evidence.add(member(observer, "pg-standby", survivor, survivor
                    ? DatabaseMemberRole.STANDBY : DatabaseMemberRole.FENCED));
        }
        return List.copyOf(evidence);
    }

    private static DatabaseMemberEvidence member(String observer, String member, boolean functional,
                                                 DatabaseMemberRole role) {
        return new DatabaseMemberEvidence("Harmonia", member, observer, functional, functional,
                functional && role == DatabaseMemberRole.PRIMARY, role, 1, !functional,
                NOW.minusSeconds(1), NOW.plusSeconds(10), true);
    }

    private static ControlPlaneStateSnapshot source(JdbcControlStateStore.ControlStateValue control, Instant now) {
        OperationalTargetState target = new OperationalTargetState("target-1", List.of(
                new ComponentRequirement("control-function", "central-engine", "process", 1, Set.of())));
        TargetAuthoritySnapshot authority = new TargetAuthoritySnapshot(1L, target, ControlState.NONE,
                control.controlEpoch(), now, now.plusSeconds(10));
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=central-engine"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174211")), 1);
        ComponentObservation observation = new ComponentObservation(identity, "central-engine", Set.of("process"),
                Availability.AVAILABLE, EvidenceQuality.VERIFIED, now.minusSeconds(1), now.plusSeconds(10));
        CurrentStateSnapshot current = new CurrentStateSnapshot(7, now, now.plusSeconds(10), true,
                List.of(observation));
        return new ControlPlaneStateSnapshot(authority, current, now);
    }

    private static StateCacheSnapshot projection(ControlPlaneStateSnapshot source) {
        Instant now = source.readAt();
        OperationalTargetState target = source.authority().target();
        var assessment = new SynkrisisReconciler("Harmonia").reconcile(source.authority().targetRevision(), target,
                source.currentState(), ControlState.NONE, false, now);
        return new StateCacheSnapshot(source, assessment, now, false, services(now), OperationalStatus.OPERATIONAL);
    }

    private static List<ServiceAssessment> services(Instant now) {
        return EssentialServiceAssessor.REQUIRED_SERVICE_IDS.stream()
                .map(service -> new ServiceAssessment(service, ServiceCondition.AVAILABLE, 2, 2, true,
                        now.minusSeconds(1), now.plusSeconds(10), Set.of("central-a", "central-b"),
                        "MEMBERS_FUNCTIONAL"))
                .toList();
    }

    private static CentralEngineSettings settings() {
        return new CentralEngineSettings("central-a", "kybernetes-test",
                new InetSocketAddress("127.0.0.1", 8443), Set.of("central-a", "central-b"),
                Duration.ofSeconds(30), Duration.ofSeconds(20), Duration.ofSeconds(1), Duration.ofSeconds(20),
                Duration.ofSeconds(10), Duration.ofSeconds(30), Duration.ofSeconds(5), "Harmonia",
                Set.of("pg-primary", "pg-standby"), Duration.ofSeconds(2), PROBE_LIFETIME,
                Map.of("127.0.0.1/7800", "central-a", "127.0.0.1/7801", "central-b"));
    }

    private static final class MutableClock extends Clock {
        private final AtomicReference<Instant> current;

        private MutableClock(Instant initial) {
            this.current = new AtomicReference<>(initial);
        }

        private void advance(Duration duration) {
            current.updateAndGet(now -> now.plus(duration));
        }

        @Override
        public Instant instant() {
            return current.get();
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }

    private static final class TestControlStore implements DatabaseIndependentHaltRecovery.ControlStateOperations {
        private final AtomicReference<JdbcControlStateStore.ControlStateValue> state;
        private final AtomicInteger advances = new AtomicInteger();

        private TestControlStore(JdbcControlStateStore.ControlStateValue initial) {
            this.state = new AtomicReference<>(initial);
        }

        @Override
        public JdbcControlStateStore.ControlStateValue current() {
            return state.get();
        }

        @Override
        public List<net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause> activeCauses() {
            return List.of();
        }

        @Override
        public ControlStateResult advance(UUID operationId, long expectedEpoch, String actorId, boolean verified) {
            JdbcControlStateStore.ControlStateValue before = state.get();
            if (before.controlEpoch() != expectedEpoch) {
                return new ControlStateResult(ControlStateResult.Status.REJECTED, operationId, before.state(),
                        before.controlEpoch(), "STALE_CONTROL_EPOCH");
            }
            if (!verified || before.state() != ControlState.NONE) {
                return new ControlStateResult(ControlStateResult.Status.REJECTED, operationId, before.state(),
                        before.controlEpoch(), "RECOVERY_NOT_VERIFIED");
            }
            JdbcControlStateStore.ControlStateValue after = new JdbcControlStateStore.ControlStateValue(
                    ControlState.NONE, before.controlEpoch() + 1);
            state.set(after);
            advances.incrementAndGet();
            return new ControlStateResult(ControlStateResult.Status.APPLIED, operationId, after.state(),
                    after.controlEpoch(), "INDEPENDENT_HALT_EPOCH_ADVANCED");
        }
    }
}