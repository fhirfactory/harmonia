/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies PostgreSQL-independent halt propagation, unknown recipients and evidence-bound recovery. */
class DatabaseIndependentHaltCoordinatorTest {
    private static final Instant START = Instant.parse("2026-12-13T12:00:00Z");
    private static final Set<String> MEMBERS = Set.of("pg-primary", "pg-standby");

    @Test
    @DisplayName("KYBERNETES-HALT-0002.03 qualified pair loss broadcasts a halt without claiming recipient delivery")
    void pairLossPublishesDirectiveAndLeavesRecipientsUnknown() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<ControlDirective> published = new AtomicReference<>();
        DatabaseIndependentHaltCoordinator coordinator = coordinator(clock, published::set);
        Set<String> recipients = Set.of("agent-a:1", "agent-b:1");
        coordinator.updateKnownRecipients(recipients);

        HaltPropagationState result = coordinator.evaluatePairLoss(confirmedPair(START), 4, 7);

        assertTrue(result.halted());
        assertEquals(ControlDirective.Action.SYSTEM_HALT.name(), result.directiveAction());
        assertEquals(recipients, result.unconfirmedRecipientIds());
        assertEquals(ControlDirective.Action.SYSTEM_HALT, published.get().action());
        assertEquals(8, published.get().haltEpoch());
    }

    @Test
    @DisplayName("KYBERNETES-RECOVERY-0001 clear waits for recovered pair and newer independent authority")
    void clearRequiresFreshWriterAndPostHaltEvidence() {
        MutableClock clock = new MutableClock(START);
        List<ControlDirective> published = new ArrayList<>();
        DatabaseIndependentHaltCoordinator coordinator = coordinator(clock, published::add);
        coordinator.updateKnownRecipients(Set.of("agent-a:1"));
        coordinator.evaluatePairLoss(confirmedPair(START), 4, 7);

        RecoveryEvidence recovery = recovery(5, 8, START.plusSeconds(1));
        assertTrue(coordinator.clearAfterVerifiedRecovery(recovery).halted());

        clock.advance(Duration.ofSeconds(2));
        List<DatabaseMemberEvidence> survivor = List.of(
                member("observer-a", "pg-primary", true, START.plusSeconds(1)),
                member("observer-a", "pg-standby", false, START.plusSeconds(1)));
        coordinator.evaluatePairLoss(survivor, 5, 8);
        HaltPropagationState staleEpoch = coordinator.clearAfterVerifiedRecovery(
                recovery(4, 8, START.plusSeconds(1)));
        assertTrue(staleEpoch.halted());
        assertEquals("RECOVERY_EVIDENCE_UNQUALIFIED", staleEpoch.reasonCode());

        HaltPropagationState cleared = coordinator.clearAfterVerifiedRecovery(
                recovery(5, 8, START.plusSeconds(1)));

        assertFalse(cleared.halted());
        assertEquals(ControlDirective.Action.SYSTEM_HALT_CLEAR, published.getLast().action());
    }

    @Test
    @DisplayName("DR-8.2 an active halt keeps being confirmed until verified recovery, even after pair loss eases")
    void activeHaltIsReconfirmedUntilVerifiedRecovery() {
        MutableClock clock = new MutableClock(START);
        List<ControlDirective> published = new ArrayList<>();
        DatabaseIndependentHaltCoordinator coordinator = coordinator(clock, published::add);
        coordinator.evaluatePairLoss(confirmedPair(START), 4, 7);
        clock.advance(Duration.ofSeconds(1));
        coordinator.evaluatePairLoss(confirmedPair(START.plusSeconds(1)), 4, 7);
        clock.advance(Duration.ofSeconds(10));
        coordinator.evaluatePairLoss(confirmedPair(START.plusSeconds(11)), 4, 7);
        clock.advance(Duration.ofSeconds(1));
        List<DatabaseMemberEvidence> survivor = List.of(
                member("observer-a", "pg-primary", true, START.plusSeconds(12)),
                member("observer-a", "pg-standby", false, START.plusSeconds(12)));
        assertTrue(coordinator.evaluatePairLoss(survivor, 4, 7).halted(), "a survivor alone does not clear");

        assertEquals(4, published.size(), "the halt remains published through the sustained outage");
        assertTrue(published.stream().allMatch(directive -> directive.action() == ControlDirective.Action.SYSTEM_HALT
                && directive.haltEpoch() == 8));
        assertTrue(published.get(2).issuedAt().isAfter(published.get(1).issuedAt()),
                "sustained-halt confirmation must carry a fresh issue time");
        DatabaseIndependentHaltCoordinator idle = coordinator(clock, published::add);
        idle.evaluatePairLoss(survivor, 4, 7);
        assertEquals(4, published.size(), "nothing is published when no halt is active");
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002 failed clear restores halt frame and retries with clear catch-up")
    void failedClearRestoresHaltAndClearIsRepublishedForCatchUp() {
        MutableClock clock = new MutableClock(START);
        List<ControlDirective> published = new ArrayList<>();
        java.util.concurrent.atomic.AtomicBoolean failClear = new java.util.concurrent.atomic.AtomicBoolean(true);
        DatabaseIndependentHaltCoordinator coordinator = coordinator(clock, directive -> {
            if (directive.action() == ControlDirective.Action.SYSTEM_HALT_CLEAR
                    && failClear.compareAndSet(true, false)) {
                throw new IllegalStateException("clear transport unavailable");
            }
            published.add(directive);
        });
        coordinator.evaluatePairLoss(confirmedPair(START), 4, 7);
        assertTrue(coordinator.isHalted());
        assertEquals(4, coordinator.haltControlEpoch());
        clock.advance(Duration.ofSeconds(1));
        List<DatabaseMemberEvidence> survivor = List.of(
                member("observer-a", "pg-primary", true, START.plusSeconds(1)),
                member("observer-a", "pg-standby", false, START.plusSeconds(1)),
                member("observer-b", "pg-primary", true, START.plusSeconds(1)),
                member("observer-b", "pg-standby", false, START.plusSeconds(1)));
        coordinator.evaluatePairLoss(survivor, 4, 7);

        HaltPropagationState failed = coordinator.clearAfterVerifiedRecovery(recovery(5, 8, START.plusSeconds(1)));

        assertTrue(failed.halted());
        assertEquals("SYSTEM_HALT_CLEAR_PROPAGATION_UNRESOLVED", failed.reasonCode());
        assertTrue(coordinator.isHalted());
        assertTrue(coordinator.evaluatePairLoss(survivor, 4, 7).halted());
        assertEquals(ControlDirective.Action.SYSTEM_HALT, published.getLast().action(),
                "the halt frame is restored and republished after the failed clear");

        HaltPropagationState cleared = coordinator.clearAfterVerifiedRecovery(recovery(5, 8, START.plusSeconds(1)));
        assertFalse(cleared.halted());
        assertFalse(coordinator.isHalted());
        assertEquals(ControlDirective.Action.SYSTEM_HALT_CLEAR, published.getLast().action());

        coordinator.evaluatePairLoss(survivor, 5, 8);
        assertEquals(ControlDirective.Action.SYSTEM_HALT_CLEAR, published.getLast().action(),
                "the latest clear remains available for peers that missed its first publication");
    }

    private static DatabaseIndependentHaltCoordinator coordinator(MutableClock clock,
                                                                   ControlDirectivePublisher publisher) {
        return new DatabaseIndependentHaltCoordinator("central-a", "Harmonia", MEMBERS,
                Duration.ofSeconds(5), new PairLossQualifier(), publisher, clock);
    }

    private static List<DatabaseMemberEvidence> pair(String observer, boolean functional, Instant time) {
        return List.of(member(observer, "pg-primary", functional, time),
                member(observer, "pg-standby", functional, time));
    }

    private static List<DatabaseMemberEvidence> confirmedPair(Instant time) {
        List<DatabaseMemberEvidence> evidence = new ArrayList<>(pair("observer-a", false, time));
        evidence.addAll(pair("observer-b", false, time));
        return evidence;
    }

    private static DatabaseMemberEvidence member(String observer, String member, boolean functional, Instant time) {
        DatabaseMemberRole role = functional && member.equals("pg-primary")
                ? DatabaseMemberRole.PRIMARY : functional ? DatabaseMemberRole.STANDBY : DatabaseMemberRole.UNKNOWN;
        return new DatabaseMemberEvidence("Harmonia", member, observer, functional, functional,
                functional && role == DatabaseMemberRole.PRIMARY, role, functional ? 8 : 0,
                false, time, time.plusSeconds(5), true);
    }

    private static RecoveryEvidence recovery(long controlEpoch, long stateEpoch, Instant time) {
        return new RecoveryEvidence(member("observer-a", "pg-primary", true, time), true, true, true,
                ControlState.NONE, controlEpoch, stateEpoch, time, time.plusSeconds(5),
                Set.of("observer-a", "observer-b"));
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