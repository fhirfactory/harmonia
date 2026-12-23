/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Host-boundary tests proving that status alone never grants processing. */
class HostProcessingGateTest {
    private static final Instant START = Instant.parse("2026-12-13T00:00:00Z");
    private static final Duration HEARTBEAT = Duration.ofSeconds(10);
    private final MutableClock clock = new MutableClock(START);
    private final ComponentIdentity self = new ComponentIdentity(new SoftwareComponentInstanceReference(
            "Harmonia", Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=agent"),
            UUID.fromString("123e4567-e89b-42d3-a456-426614174001")), 1);

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001.01 host denies without an explicit valid grant")
    void defaultDenyAndGrantEnforcement() {
        HostProcessingGate gate = gate(work -> true);

        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1)));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001.01 a fresh no-grant decision withdraws same-epoch permission")
    void freshNoGrantWithdrawsPermissionUntilNewerState() {
        HostProcessingGate gate = gate(work -> true);
        long grantPoll = gate.beginAuthorityPoll();
        assertTrue(gate.applyAuthority(1, 1, 1, ControlState.NONE, true, grantPoll));
        assertTrue(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1), 1, grantPoll));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());

        long withdrawalPoll = gate.beginAuthorityPoll();
        assertTrue(gate.applyAuthority(1, 1, 1, ControlState.NONE, true, withdrawalPoll));
        gate.withdrawGrant(withdrawalPoll);

        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertFalse(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1), 1, withdrawalPoll));

        long restoredPoll = gate.beginAuthorityPoll();
        assertTrue(gate.applyAuthority(1, 1, 2, ControlState.NONE, true, restoredPoll));
        assertTrue(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1), 2, restoredPoll));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001.01 delayed and replayed polls cannot supersede a newer decision")
    void olderPollCannotRestoreSupersededGrant() {
        HostProcessingGate gate = gate(work -> true);
        long delayedPoll = gate.beginAuthorityPoll();
        long currentPoll = gate.beginAuthorityPoll();

        assertTrue(gate.applyAuthority(1, 2, 2, ControlState.NONE, true, currentPoll));
        gate.withdrawGrant(currentPoll);

        assertFalse(gate.applyAuthority(1, 2, 1, ControlState.NONE, true, delayedPoll));
        assertFalse(gate.installGrant(grant(PermissionScope.NORMAL, 1, 2), 1, delayedPoll));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001.02 isolated Agent remains bounded by heartbeat expiry")
    void isolatedAgentExpiresAtOriginalHeartbeatBound() {
        HostProcessingGate gate = gate(work -> true);
        gate.applyAuthority(1, 1, ControlState.NONE, true);
        gate.installGrant(grant(PermissionScope.NORMAL, 1, 1));
        gate.markTransportLost();
        assertFalse(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1)));

        clock.advance(Duration.ofSeconds(9));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        clock.advance(Duration.ofSeconds(1));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-INGRESS-0001 ingress-only grant cannot authorize general processing")
    void ingressOnlyDoesNotImplyProcessing() {
        HostProcessingGate gate = gate(work -> true, work -> true);
        gate.applyAuthority(1, 1, ControlState.NONE, true);
        gate.installGrant(grant(PermissionScope.INGRESS_ONLY, 1, 1));

        assertTrue(gate.evaluate(ProcessingWorkClass.INGRESS).permitted());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-CONTROL-0001 global hold and SYSTEM_HALT override permissions")
    void controlSignalsOverrideAnOtherwiseValidGrant() {
        HostProcessingGate gate = gate(work -> true);
        gate.applyAuthority(1, 1, ControlState.NONE, true);
        gate.installGrant(grant(PermissionScope.NORMAL, 1, 1));
        assertTrue(gate.applyControlSignal(ControlState.HOLD_GLOBAL, 2, clock.instant()));
        gate.applyAuthority(1, 2, ControlState.HOLD_GLOBAL, true);
        assertFalse(gate.installGrant(grant(PermissionScope.NORMAL, 1, 2)),
                "a normal-scope grant cannot cross HOLD_GLOBAL");
        assertTrue(gate.installGrant(designatedGrant(PermissionScope.ESSENTIAL, 1, 2)));

        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());
        assertTrue(gate.applyControlSignal(ControlState.SYSTEM_HALT, 3, clock.instant()));
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted(),
                "the designated host retains bounded essential continuation");
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002 legacy trusted control signals require recent, strictly newer issue time")
    void controlSignalHaltCannotBypassDirectiveFreshness() {
        HostProcessingGate gate = gate(work -> true);
        assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));

        assertFalse(gate.applyControlSignal(ControlState.SYSTEM_HALT, 2, START.minus(HEARTBEAT)));
        assertTrue(gate.applyControlSignal(ControlState.SYSTEM_HALT, 2, START));
        assertFalse(gate.applyControlSignal(ControlState.SYSTEM_HALT, 3, START),
                "an equal-time duplicate cannot renew continuation, even with a newer epoch");
        assertFalse(gate.applyControlSignal(ControlState.SYSTEM_HALT, 3, START.plusSeconds(1)),
                "a future issue time is rejected");
        assertTrue(gate.isLocallyHalted());
    }

    @Test
    @DisplayName("KYBERNETES-AUTH-0001 Themis denial and failure both block host admission")
    void themisMustPermitAndFailuresDeny() {
        HostProcessingGate denied = authorisedGate(work -> true, work -> false);
        HostProcessingGate failed = authorisedGate(work -> true, work -> {
            throw new IllegalStateException("sensitive failure detail");
        });

        assertFalse(denied.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertEqualsReason("THEMIS_DENY", denied.evaluate(ProcessingWorkClass.NORMAL));
        assertEqualsReason("LOCAL_POLICY_UNAVAILABLE", failed.evaluate(ProcessingWorkClass.NORMAL));
    }

    @Test
    @DisplayName("KYBERNETES-INGRESS-0001 ingress readiness does not imply normal-work readiness")
    void startupIngressUsesSeparateLocalReadiness() {
        HostProcessingGate gate = gate(work -> work == ProcessingWorkClass.INGRESS, work -> true);
        gate.applyAuthority(1, 1, ControlState.NONE, true);
        gate.installGrant(grant(PermissionScope.NORMAL, 1, 1));

        assertTrue(gate.evaluate(ProcessingWorkClass.INGRESS).permitted());
        assertEqualsReason("LOCAL_NOT_READY", gate.evaluate(ProcessingWorkClass.NORMAL));
    }

    @Test
    @DisplayName("KYBERNETES-RECOVERY-0001 rejoin waits for an authoritative check")
    void rejoinRequiresCurrentAuthority() {
        HostProcessingGate gate = authorisedGate(work -> true);
        gate.beginRejoin();
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1)));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-REGISTRY-0002 re-registration rebinds identity without clearing local restrictions")
    void reRegistrationRetainsRestrictionsAndRejectsOldIdentityGrant() {
        HostProcessingGate gate = authorisedGate(work -> true);
        ComponentIdentity replacement = new ComponentIdentity(self.reference(), 2);
        gate.revokeThemisAuthority();
        gate.reportIntegrityFailure();
        assertTrue(gate.latchSystemHalt(2, 1, 1, clock.instant()));

        gate.rebind(replacement);

        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertFalse(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1)));

        long firstRefresh = gate.beginAuthorityPoll();
        assertTrue(gate.applyAuthority(1, 2, 2, ControlState.NONE, true, firstRefresh));
        gate.restoreThemisAuthority(true);
        gate.clearIntegrityFailure(true);
        long verifiedRefresh = gate.beginAuthorityPoll();
        assertTrue(gate.applyAuthority(1, 2, 2, ControlState.NONE, true, verifiedRefresh));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.clearLocalSystemHalt(2, 2, 2, true));
        PermissionGrant replacementGrant = new PermissionGrant(UUID.randomUUID(), replacement,
                PermissionScope.NORMAL, 1, 2, clock.instant(), clock.instant().plusSeconds(5));

        assertTrue(gate.installGrant(replacementGrant, 2, verifiedRefresh));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-AUTH-0001 unverified zero-epoch authority immediately denies prior grants")
    void unverifiedAuthorityCannotBeSkippedByInvalidEpochFields() {
        HostProcessingGate gate = authorisedGate(work -> true);

        assertFalse(gate.applyAuthority(0, 0, ControlState.NONE, false));

        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertEqualsReason("NO_CURRENT_AUTHORITY", gate.evaluate(ProcessingWorkClass.NORMAL));
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.03 exact halt epoch requires verified newer recovery")
    void localHaltRequiresMatchingEpochAndFreshRecoveryGrant() {
        HostProcessingGate gate = authorisedGate(work -> true);

        assertTrue(gate.latchSystemHalt(2, 1, 0, clock.instant()));
        assertFalse(gate.latchSystemHalt(2, 1, 0, clock.instant()));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertFalse(gate.clearLocalSystemHalt(1, 2, true));
        assertFalse(gate.clearLocalSystemHalt(2, 1, true));
        assertTrue(gate.applyAuthority(1, 2, 2, ControlState.NONE, true, 0));
        assertFalse(gate.clearLocalSystemHalt(2, 2, 2, false));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.clearLocalSystemHalt(2, 2, 2, true));
        assertFalse(gate.clearLocalSystemHalt(2, 3, true));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.installGrant(grant(PermissionScope.NORMAL, 1, 2)));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.03 duplicate and stale confirmations cannot extend essential continuation")
    void haltConfirmationRequiresNewRecentIssueTime() {
        HostProcessingGate gate = gate(work -> true);
        assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(gate.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1)));
        assertTrue(gate.latchSystemHalt(2, 1, 0, clock.instant()));

        assertFalse(gate.confirmSystemHalt(2, clock.instant()), "the exact initial directive is a duplicate");
        assertFalse(gate.confirmSystemHalt(2, clock.instant().plusSeconds(1)), "future issue time is rejected");
        clock.advance(HEARTBEAT);
        assertFalse(gate.confirmSystemHalt(2, START.minusSeconds(1)), "an old directive is outside the bound");
        assertTrue(gate.confirmSystemHalt(2, clock.instant().minusSeconds(1)));
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001 negative and superseding authority clears essential designation")
    void authoritativeNegativeDecisionsClearEssentialDesignation() {
        HostProcessingGate superseded = gate(work -> true);
        assertTrue(superseded.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(superseded.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1)));
        long newerPoll = superseded.beginAuthorityPoll();
        assertTrue(superseded.applyAuthority(2, 2, 2, ControlState.NONE, true, newerPoll));
        assertFalse(superseded.isEssentialDesignated());

        HostProcessingGate noTarget = gate(work -> true);
        assertTrue(noTarget.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(noTarget.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1)));
        long noTargetPoll = noTarget.beginAuthorityPoll();
        assertTrue(noTarget.applyNoTarget(2, 2, ControlState.NONE, true, noTargetPoll));
        assertFalse(noTarget.isEssentialDesignated());

        HostProcessingGate withdrawn = gate(work -> true);
        assertTrue(withdrawn.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(withdrawn.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1)));
        long withdrawalPoll = withdrawn.beginAuthorityPoll();
        assertTrue(withdrawn.applyAuthority(1, 1, 0, ControlState.NONE, true, withdrawalPoll));
        assertTrue(withdrawn.withdrawGrant(withdrawalPoll));
        assertFalse(withdrawn.isEssentialDesignated());
    }

    @Test
    @DisplayName("DR-8.2 a halted host accepts only fresh ESSENTIAL grants")
    void haltedHostAcceptsOnlyEssentialGrant() {
        HostProcessingGate gate = gate(work -> true);
        assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(gate.latchSystemHalt(2, 1, 0, clock.instant()));

        assertFalse(gate.installGrant(grant(PermissionScope.NORMAL, 1, 1)));
        assertFalse(gate.installGrant(grant(PermissionScope.INGRESS_ONLY, 1, 1)));
        assertTrue(gate.installGrant(designatedGrant(PermissionScope.ESSENTIAL, 1, 1)));
        assertTrue(gate.isEssentialDesignated());
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertFalse(gate.evaluate(ProcessingWorkClass.INGRESS).permitted());
    }

    @Test
    @DisplayName("DR-8.2 host adapter exposes normal and essential permission independently")
    void essentialPermissionAdapterDoesNotGrantNormalProcessing() {
        HostProcessingGate gate = gate(work -> true);
        assertTrue(gate.applyAuthority(1, 1, ControlState.HOLD_GLOBAL, true));
        assertTrue(gate.installGrant(designatedGrant(PermissionScope.ESSENTIAL, 1, 1)));
        EssentialProcessingPermission permission = new EssentialProcessingPermission(gate);

        assertFalse(permission.normal().getAsBoolean());
        assertTrue(permission.essential().getAsBoolean());
        assertTrue(permission.getAsBoolean(), "legacy single-supplier compatibility remains essential scoped");
    }

    @Test
    @DisplayName("KYBERNETES-AUTH-0002 local revocation and integrity hold fail closed")
    void revocationAndIntegrityFailureInvalidatePermission() {
        HostProcessingGate gate = authorisedGate(work -> true);
        gate.revokeThemisAuthority();
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        gate.restoreThemisAuthority(true);
        gate.installGrant(grant(PermissionScope.NORMAL, 1, 1));
        gate.reportIntegrityFailure();
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        gate.clearIntegrityFailure(true);
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("DR-8.2 designated host keeps bounded ESSENTIAL work during a PostgreSQL-independent halt")
    void designatedHostKeepsBoundedEssentialWorkDuringHalt() {
        HostProcessingGate gate = gate(work -> true);
        assertTrue(gate.applyAuthority(1, 1, ControlState.NONE, true));
        assertTrue(gate.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1)));
        assertTrue(gate.isEssentialDesignated());
        assertTrue(gate.latchSystemHalt(7, 1, 0, clock.instant()));

        assertEqualsReason("SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.NORMAL));
        assertEqualsReason("SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.INGRESS));
        assertEqualsReason("ESSENTIAL_DURING_SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.ESSENTIAL));
        assertTrue(new EssentialProcessingPermission(gate).getAsBoolean(), "Themis Central permission source");

        clock.advance(HEARTBEAT);
        assertEqualsReason("SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.ESSENTIAL),
                "an isolated host without halt confirmations loses essential continuation within the bound");
        assertFalse(new EssentialProcessingPermission(gate).getAsBoolean());
        assertFalse(gate.confirmSystemHalt(6, clock.instant().minusSeconds(1)),
                "a confirmation for another halt epoch is ignored");
        assertFalse(gate.confirmSystemHalt(7, clock.instant().minus(HEARTBEAT)),
                "the original issue time cannot refresh the halt");
        assertTrue(gate.confirmSystemHalt(7, clock.instant().minusSeconds(1)));
        assertEqualsReason("ESSENTIAL_DURING_SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.ESSENTIAL));
        assertEqualsReason("SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.NORMAL),
                "a confirmation never restores ordinary work");
        assertFalse(gate.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1)),
                "no grant can be installed while the halt is latched");
    }

    @Test
    @DisplayName("DR-8.2 Themis denial, revocation and integrity latch take precedence over essential continuation")
    void securityRestrictionsPrecedeEssentialContinuation() {
        java.util.concurrent.atomic.AtomicBoolean themisPermits = new java.util.concurrent.atomic.AtomicBoolean(true);
        HostProcessingGate gate = gate(work -> themisPermits.get());
        gate.applyAuthority(1, 1, ControlState.NONE, true);
        gate.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1));
        gate.latchSystemHalt(3, 1, 0, clock.instant());
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());

        themisPermits.set(false);
        assertEqualsReason("THEMIS_DENY", gate.evaluate(ProcessingWorkClass.ESSENTIAL));
        themisPermits.set(true);
        gate.revokeThemisAuthority();
        assertEqualsReason("THEMIS_REVOKED", gate.evaluate(ProcessingWorkClass.ESSENTIAL));
        gate.restoreThemisAuthority(true);
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());
        gate.reportIntegrityFailure();
        assertEqualsReason("INTEGRITY_HOLD", gate.evaluate(ProcessingWorkClass.ESSENTIAL));
        gate.clearIntegrityFailure(true);
        assertEqualsReason("SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.ESSENTIAL),
                "an integrity failure withdraws the essential designation; only a new verified grant restores it");
    }

    @Test
    @DisplayName("DR-8.2 undesignated hosts, and new incarnations, have no essential continuation during halt")
    void undesignatedHostHasNoEssentialContinuation() {
        HostProcessingGate gate = gate(work -> true);
        gate.applyAuthority(1, 1, ControlState.NONE, true);
        gate.installGrant(grant(PermissionScope.NORMAL, 1, 1));
        assertFalse(gate.isEssentialDesignated());
        gate.latchSystemHalt(2, 1, 0, clock.instant());
        assertEqualsReason("SYSTEM_HALT", gate.evaluate(ProcessingWorkClass.ESSENTIAL));

        HostProcessingGate designated = gate(work -> true);
        designated.applyAuthority(1, 1, ControlState.NONE, true);
        designated.installGrant(designatedGrant(PermissionScope.NORMAL, 1, 1));
        designated.rebind(new ComponentIdentity(self.reference(), 2));
        assertFalse(designated.isEssentialDesignated(), "a new incarnation must be designated afresh");
    }

    @Test
    @DisplayName("DR-8.2 HOLD_GLOBAL admits only ESSENTIAL work under an ESSENTIAL grant")
    void globalHoldAdmitsOnlyEssentialWork() {
        HostProcessingGate gate = gate(work -> true);
        assertTrue(gate.applyAuthority(1, 2, ControlState.HOLD_GLOBAL, true));
        assertTrue(gate.installGrant(designatedGrant(PermissionScope.ESSENTIAL, 1, 2)));
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());
        assertEqualsReason("GLOBAL_HOLD", gate.evaluate(ProcessingWorkClass.NORMAL));
        assertEqualsReason("GLOBAL_HOLD", gate.evaluate(ProcessingWorkClass.INGRESS));
    }

    private PermissionGrant designatedGrant(PermissionScope scope, long revision, long epoch) {
        return new PermissionGrant(UUID.randomUUID(), self, scope, revision, epoch,
                clock.instant(), clock.instant().plus(HEARTBEAT), true);
    }

    private static void assertEqualsReason(String expected, ProcessingDecision actual, String message) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual.reasonCode(), message);
    }

    private HostProcessingGate authorisedGate(ProcessingAuthorizer authorizer) {
        return authorisedGate(work -> true, authorizer);
    }

    private HostProcessingGate authorisedGate(LocalProcessingReadiness readiness, ProcessingAuthorizer authorizer) {
        HostProcessingGate gate = gate(readiness, authorizer);
        gate.applyAuthority(1, 1, ControlState.NONE, true);
        gate.installGrant(grant(PermissionScope.NORMAL, 1, 1));
        return gate;
    }

    private HostProcessingGate gate(ProcessingAuthorizer authorizer) {
        return gate(work -> true, authorizer);
    }

    private HostProcessingGate gate(LocalProcessingReadiness readiness, ProcessingAuthorizer authorizer) {
        return new HostProcessingGate(self, clock, HEARTBEAT, readiness, authorizer);
    }

    private PermissionGrant grant(PermissionScope scope, long revision, long epoch) {
        return new PermissionGrant(UUID.randomUUID(), self, scope, revision, epoch,
                clock.instant(), clock.instant().plus(HEARTBEAT));
    }

    private static void assertEqualsReason(String expected, ProcessingDecision actual) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual.reasonCode());
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        private MutableClock(Instant initial) {
            now = initial;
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
            return now;
        }

        private void advance(Duration duration) {
            now = now.plus(duration);
        }
    }
}