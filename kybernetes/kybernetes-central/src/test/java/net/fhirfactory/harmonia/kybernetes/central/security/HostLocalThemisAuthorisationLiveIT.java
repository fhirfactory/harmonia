/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.agent.control.ThemisProcessingAuthorizer;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec;
import net.fhirfactory.harmonia.kybernetes.central.control.CompositeRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlStateRecoveryMonitor;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlStateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostLocalThemisSatellite;
import net.fhirfactory.harmonia.kybernetes.host.themis.ProvisionedAgentIdentityBinding;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Integrated DR-7 verification: Kybernetes CentralEngine and Agent hosts enforce decisions of their host-local
 * Themis Satellite, using live Keycloak identity evidence and the live PostgreSQL Themis policy repository,
 * Passport ledger, role eligibility and {@link PassportService}.
 *
 * <p><b>Live elements.</b> Keycloak 26 (OIDC evidence and JWKS verification), PostgreSQL 16.5 (Themis repository,
 * eligibility and Passport ledger tables plus the Kybernetes control tables), real Ed25519 snapshot, heartbeat and
 * Passport signatures, real {@link PassportService} issuance and revocation, the real Satellite PDP composed by
 * {@link HostLocalThemisSatellite}, and the real Kybernetes PEPs ({@link KybernetesThemisAuthorizer} on the
 * CentralEngine host, {@link HostProcessingGate} with {@link ThemisProcessingAuthorizer} on the Agent host).</p>
 *
 * <p><b>Qualification.</b> Signed heartbeats and snapshots reach the Satellites through
 * {@link LiveAuthorityChannel}, an in-process implementation of the Themis {@link SatelliteControlChannel} contract
 * that verifies registration evidence through the live Keycloak verifier and serves the live ledger's revocation
 * currency. The JGroups Themis Central distribution leg is not re-executed here; it is covered by Themis's own
 * accepted {@code ThemisCentralSatelliteLiveIT}.</p>
 */
public class HostLocalThemisAuthorisationLiveIT extends HostAuthorisationFixture {
    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7/KYBERNETES-SECURITY privilege separation and identity binding on the CentralEngine host")
    void agentAndAdministrativePrivilegesAreSeparatedAndIdentityBound() {
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        SignedPassport operator = passports.issue(keycloak.administratorEvidence, ROLE_OPERATOR,
                Duration.ofMinutes(10));
        Set<KybernetesOperation> agentOperations = EnumSet.of(KybernetesOperation.AGENT_REGISTER,
                KybernetesOperation.AGENT_DEREGISTER, KybernetesOperation.AGENT_HEARTBEAT,
                KybernetesOperation.AGENT_OBSERVATION, KybernetesOperation.AGENT_STATE_READ);
        Set<KybernetesOperation> administrativeOperations = EnumSet.of(KybernetesOperation.TARGET_READ,
                KybernetesOperation.TARGET_ACTIVATE, KybernetesOperation.TARGET_ROLLBACK,
                KybernetesOperation.GLOBAL_HOLD, KybernetesOperation.GLOBAL_RECOVERY,
                KybernetesOperation.SYSTEM_STATE_READ, KybernetesOperation.METRICS_READ);
        for (KybernetesOperation operation : agentOperations) {
            assertTrue(centralPep.permits(agent, operation), "Agent should hold " + operation);
            assertFalse(centralPep.permits(operator, operation), "operator must not hold " + operation);
        }
        for (KybernetesOperation operation : administrativeOperations) {
            assertTrue(centralPep.permits(operator, operation), "operator should hold " + operation);
            assertFalse(centralPep.permits(agent, operation), "Agent must not hold " + operation);
        }

        SignedPassport viaHeader = SignedPassportHeaderCodec.decode(SignedPassportHeaderCodec.encode(agent),
                new PassportCodec(new CanonicalJsonCodec())::decode);
        assertTrue(centralPep.permits(viaHeader, KybernetesOperation.AGENT_HEARTBEAT));

        ProvisionedAgentIdentityBinding binding = new ProvisionedAgentIdentityBinding(Map.of(
                keycloak.user.identityId(), Set.of(AGENT_INSTANCE)));
        assertTrue(binding.test(agent, AGENT_INSTANCE));
        assertFalse(binding.test(agent, OTHER_INSTANCE), "an Agent Passport cannot speak for another instance");
        assertFalse(binding.test(operator, AGENT_INSTANCE), "an unbound identity cannot speak for an instance");
    }

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7/DR-5 Themis refuses Kybernetes Roles to ineligible and bootstrap identities")
    void roleIssuanceRemainsGovernedByThemisEligibility() {
        assertThrows(RuntimeException.class,
                () -> passports.issue(keycloak.userEvidence, ROLE_OPERATOR, Duration.ofMinutes(5)),
                "an Agent identity cannot select the administrative Role");
        assertThrows(RuntimeException.class,
                () -> passports.issue(keycloak.bootstrapEvidence, ROLE_AGENT, Duration.ofMinutes(5)),
                "the bootstrap identity has no Kybernetes Role in normal operation");
        assertThrows(RuntimeException.class,
                () -> passports.issue("not-a-valid-oidc-token", ROLE_AGENT, Duration.ofMinutes(5)));
    }

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7 revocation stops CentralEngine admission and Agent host processing; reissue restores")
    void revocationIsEnforcedOnBothHostRolesAndReissueRestores() {
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        java.util.concurrent.atomic.AtomicReference<SignedPassport> current =
                new java.util.concurrent.atomic.AtomicReference<>(agent);
        HostProcessingGate gate = agentGate(current);
        assertTrue(centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT));
        var initial = gate.evaluate(ProcessingWorkClass.NORMAL);
        assertTrue(initial.permitted(), "Agent host work initially permitted; decision=" + initial);

        passports.revoke(agent, keycloak.userEvidence, "OPERATOR_REQUEST");

        await(() -> !centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT),
                "CentralEngine Satellite applies revocation currency");
        await(() -> !gate.evaluate(ProcessingWorkClass.NORMAL).permitted(),
                "Agent host processing stops after revocation");
        assertFalse(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted()
                && gate.evaluate(ProcessingWorkClass.NORMAL).permitted());

        SignedPassport reissued = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        current.set(reissued);
        await(() -> centralPep.permits(reissued, KybernetesOperation.AGENT_HEARTBEAT), "reissued Passport accepted");
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted(), "Agent host work restored by reissue");
        assertFalse(centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT), "revoked Passport stays revoked");
    }

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-8.3 audit-capture failure holds Kybernetes until post-assertion capture succeeds")
    void auditCaptureFailureHoldsUntilPostAssertionCaptureOutcome() throws Exception {
        SignedPassport operator = passports.issue(keycloak.administratorEvidence, ROLE_OPERATOR,
                Duration.ofMinutes(10));
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        SignedPassport sacrificial = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        resetControlFixture();
        assertEquals(ControlState.NONE, controls.current().state(),
                "control state before the induced failure; signal trace=" + controlSignalTrace);
        int noticesBefore = controlNotices.size();
        int invalidationsBefore = cacheInvalidations.get();
        revocationAuditAvailable.set(false);
        try {
            assertThrows(RuntimeException.class,
                    () -> passports.revoke(sacrificial, keycloak.userEvidence, "OPERATOR_REQUEST"));
        } finally {
            revocationAuditAvailable.set(true);
        }
        JdbcControlStateStore.ControlStateValue held = controls.current();
        assertEquals(ControlState.HOLD_GLOBAL, held.state(), "Themis integrity signal must persist HOLD_GLOBAL");
        assertEquals(noticesBefore + 1, controlNotices.size(),
                "one invalidation notice after persistence; signal trace=" + controlSignalTrace);
        assertEquals(invalidationsBefore + 1, cacheInvalidations.get(), "local cache invalidated after persistence");
        assertEquals(null, controlNotices.getLast().targetRevision(), "no active target is carried as absent");

        boolean agentMayRecover = centralPep.permits(agent, KybernetesOperation.GLOBAL_RECOVERY);
        assertFalse(agentMayRecover, "an Agent Passport cannot clear a global hold");
        assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());

        assertTrue(centralPep.permits(operator, KybernetesOperation.GLOBAL_RECOVERY),
                "the operator may request reassessment; that privilege does not itself clear anything");

        // The live Themis and PostgreSQL boundaries use the candidate verifier and monitor. The audit observation
        // reporter and remaining Echo service assessments are supplied through controlled test ports.
        java.util.concurrent.atomic.AtomicReference<Map<String, Boolean>> readiness =
                new java.util.concurrent.atomic.AtomicReference<>(REPOSITORY_RESTORED);
        ThemisIntegrityRestorationEvidence themisEvidence = new ThemisIntegrityRestorationEvidence(
                centralHost::authorityState, Duration.ofSeconds(4), CLOCK);
        CompositeRecoveryVerifier verifier = recoveryVerifier(themisEvidence, readiness);
        ControlStateRecoveryMonitor monitor = new ControlStateRecoveryMonitor(controls, verifier, CLOCK);
        List<ControlCause> causes = controls.activeCauses();
        assertEquals(1, causes.size(), "the Themis hold is attributed");
        assertEquals(ControlCause.Source.THEMIS, causes.getFirst().source());
        assertEquals("THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE", causes.getFirst().reasonCode());
        assertEquals(held.controlEpoch(), causes.getFirst().controlEpoch(), "cause bound to the hold decision");

        // Themis Central stops publishing signed heartbeats while its integrity gate is closed.
        centralChannel.muted.set(true);
        try {
            assertEquals(null, monitor.check(snapshotReader.read()), "first observation opens the evidence window");
            await(() -> centralHost.authorityState() != AuthorityState.OPERATIONAL,
                    "CentralEngine Satellite blocks without Themis heartbeats");
            Thread.sleep(4_500);
            assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING", verifier.assess(snapshotReader.read()).reasonCode(),
                    "the failed capture outcome blocks recovery before Themis participation is considered");
            ControlStateResult early = monitor.reassess(UUID.randomUUID(), held.controlEpoch(), "passport-operator",
                    snapshotReader.read());
            assertEquals(ControlStateResult.Status.REJECTED, early.status());
            assertEquals("RECOVERY_NOT_VERIFIED", early.reasonCode(), "operator reassessment cannot bypass evidence");
            assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());
        } finally {
            centralChannel.muted.set(false);
        }

        // A live Themis heartbeat alone is not capture evidence. The failed MandatoryAuditCapture outcome is
        // indeterminate service evidence, so neither automatic nor operator recovery can clear the cause.
        await(() -> centralHost.authorityState() == AuthorityState.OPERATIONAL, "Themis currency restored");
        Thread.sleep(4_500);
        for (int attempt = 0; attempt < 3; attempt++) {
            assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING",
                    verifier.assess(snapshotReader.read()).reasonCode());
            assertEquals(null, monitor.check(snapshotReader.read()), "no automatic clearance on heartbeat alone");
            Thread.sleep(500);
        }
        ControlStateResult reassessed = monitor.reassess(UUID.randomUUID(), held.controlEpoch(), "passport-operator",
                snapshotReader.read());
        assertEquals("RECOVERY_NOT_VERIFIED", reassessed.reasonCode());
        assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());

        // Successful issuance cannot establish restoration of the revocation function.
        passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(5));
        assertEquals(null, monitor.check(snapshotReader.read()));
        assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());
        // Drive a separate revocation capture probe for this exact cause using the controlled test port.
        var cause = causes.getFirst();
        var path = net.fhirfactory.harmonia.kybernetes.api.domain.AuditRecoveryPath
                .forCause(cause.causeId(), cause.reasonCode());
        var pending = java.util.Objects.requireNonNull(withheldRevocation.getAndSet(null));
        assertTrue(auditCaptureObserver.capture(path, () -> revocationAuditAvailable.get()
                && "PASSPORT_REVOKED".equals(pending.outcomeCode())));
        java.util.concurrent.atomic.AtomicReference<ControlStateResult> automatic =
                new java.util.concurrent.atomic.AtomicReference<>();
        await(() -> {
            try {
                automatic.set(monitor.check(snapshotReader.read()));
                return automatic.get() != null;
            } catch (Exception unavailable) {
                return false;
            }
        }, "automatic audit-capture-function recovery");
        assertEquals(ControlStateResult.Status.APPLIED, automatic.get().status(), automatic.get().reasonCode());
        assertEquals(ControlState.NONE, controls.current().state());
        assertTrue(auditCaptureObserver.lastObservationAccepted());
        assertTrue(controls.activeCauses().isEmpty());
        assertTrue(controls.current().controlEpoch() > held.controlEpoch(), "verified recovery advances the epoch");
    }

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-8.3 Repository-integrity hold clears automatically only on corresponding current evidence")
    void repositoryIntegrityHoldClearsOnlyOnCorrespondingEvidence() throws Exception {
        resetControlFixture();
        await(() -> centralHost.authorityState() == AuthorityState.OPERATIONAL, "Themis currency before the hold");
        themisSink.request(net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal.HOLD_GLOBAL,
                "THEMIS_REPOSITORY_INTEGRITY_FAILURE");
        JdbcControlStateStore.ControlStateValue held = controls.current();
        assertEquals(ControlState.HOLD_GLOBAL, held.state());

        java.util.concurrent.atomic.AtomicReference<Map<String, Boolean>> readiness =
                new java.util.concurrent.atomic.AtomicReference<>(new java.util.HashMap<>(REPOSITORY_RESTORED));
        readiness.get().put("repositoryIntegrityVerified", false);
        ThemisIntegrityRestorationEvidence themisEvidence = new ThemisIntegrityRestorationEvidence(
                centralHost::authorityState, Duration.ofSeconds(4), CLOCK);
        CompositeRecoveryVerifier verifier = recoveryVerifier(themisEvidence, readiness);
        ControlStateRecoveryMonitor monitor = new ControlStateRecoveryMonitor(controls, verifier, CLOCK);
        assertEquals(null, monitor.check(snapshotReader.read()), "first observation opens the evidence window");
        Thread.sleep(4_500);
        assertEquals("THEMIS_REPOSITORY_NOT_RESTORED", verifier.assess(snapshotReader.read()).reasonCode(),
                "a live heartbeat with the repository still failing does not clear");

        // Repository repaired, but Themis re-asserts the same cause concurrently with verification.
        readiness.set(REPOSITORY_RESTORED);
        net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot before = snapshotReader.read();
        themisSink.request(net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal.HOLD_GLOBAL,
                "THEMIS_REPOSITORY_INTEGRITY_FAILURE");
        JdbcControlStateStore.ControlStateValue reasserted = controls.current();
        assertTrue(reasserted.controlEpoch() > before.authority().controlEpoch(), "re-assertion advances the epoch");
        assertEquals(1, controls.activeCauses().size(), "re-assertion keeps one attributed cause");
        assertEquals(null, monitor.check(before), "verification of the earlier snapshot cannot clear");
        ControlStateResult staleClear = controls.clearAfterVerifiedRecovery(UUID.randomUUID(),
                before.authority().controlEpoch(), "kybernetes.automatic-recovery", () -> true);
        assertEquals("STALE_CONTROL_EPOCH", staleClear.reasonCode());
        ControlStateResult staleOperator = monitor.reassess(UUID.randomUUID(), before.authority().controlEpoch(),
                "passport-operator", snapshotReader.read());
        assertEquals("STALE_CONTROL_EPOCH", staleOperator.reasonCode());

        // Current, corresponding evidence after the re-assertion: automatic clearance, causes resolved atomically.
        java.util.concurrent.atomic.AtomicReference<ControlStateResult> automatic =
                new java.util.concurrent.atomic.AtomicReference<>();
        await(() -> {
            try {
                automatic.set(monitor.check(snapshotReader.read()));
                return automatic.get() != null;
            } catch (Exception unavailable) {
                return false;
            }
        }, "automatic verified recovery");
        assertEquals(ControlStateResult.Status.APPLIED, automatic.get().status(), automatic.get().reasonCode());
        assertEquals(ControlState.NONE, controls.current().state());
        assertTrue(controls.current().controlEpoch() > reasserted.controlEpoch(), "recovery advances the epoch");
        assertTrue(controls.activeCauses().isEmpty(), "the verified clear resolved the attributed cause");
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    @DisplayName("KYBERNETES-HALT-0002 independent recovery epoch advance is idempotent and restriction-safe")
    void independentHaltRecoveryUsesDurableCompareAndSetWithoutClearingHolds() throws Exception {
        resetControlFixture();
        try {
            JdbcControlStateStore.ControlStateValue initial = controls.current();
            UUID operationId = UUID.randomUUID();

            ControlStateResult advanced = controls.recordIndependentHaltRecovery(operationId,
                    initial.controlEpoch(), "central-a", true);

            assertEquals(ControlStateResult.Status.APPLIED, advanced.status(), advanced.reasonCode());
            assertEquals(initial.controlEpoch() + 1, advanced.controlEpoch());
            ControlStateResult replay = controls.recordIndependentHaltRecovery(operationId,
                    initial.controlEpoch(), "central-a", true);
            assertEquals(ControlStateResult.Status.APPLIED, replay.status());
            assertEquals(advanced.controlEpoch(), controls.current().controlEpoch(),
                    "idempotent retry does not consume another epoch");

            ControlStateResult stale = controls.recordIndependentHaltRecovery(UUID.randomUUID(),
                    initial.controlEpoch(), "central-a", true);
            assertEquals(ControlStateResult.Status.REJECTED, stale.status());
            assertEquals("STALE_CONTROL_EPOCH", stale.reasonCode());

            JdbcControlStateStore.ControlStateValue beforeUnverified = controls.current();
            ControlStateResult unverified = controls.recordIndependentHaltRecovery(UUID.randomUUID(),
                    beforeUnverified.controlEpoch(), "central-a", false);
            assertEquals(ControlStateResult.Status.REJECTED, unverified.status());
            assertEquals("RECOVERY_NOT_VERIFIED", unverified.reasonCode());
            assertEquals(beforeUnverified.controlEpoch(), controls.current().controlEpoch());

            ControlStateResult hold = controls.recordThemisCause(UUID.randomUUID(),
                    "THEMIS_REPOSITORY_AUDIT_UNAVAILABLE", "themis-central-a");
            assertEquals(ControlStateResult.Status.APPLIED, hold.status());
            ControlStateResult blocked = controls.recordIndependentHaltRecovery(UUID.randomUUID(),
                    hold.controlEpoch(), "central-a", true);
            assertEquals(ControlStateResult.Status.REJECTED, blocked.status());
            assertEquals("DURABLE_RESTRICTION_ACTIVE", blocked.reasonCode());
            assertEquals(ControlState.HOLD_GLOBAL, controls.current().state());
            assertEquals(1, controls.activeCauses().size());
        } finally {
            resetControlFixture();
        }
    }

    @Test
    @Timeout(value = 4, unit = TimeUnit.MINUTES)
    @DisplayName("DR-7 unregistered Satellite and lost Themis currency deny; restored currency resumes")
    void satelliteRegistrationAndCurrencyBoundAuthority() throws Exception {
        SignedPassport agent = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(10));
        LiveAuthorityChannel rejectedChannel = new LiveAuthorityChannel(keycloak.user.identityId(),
                centralChannel.snapshot, centralChannel.heartbeatSigner, centralChannel.ledger);
        // A genuine Keycloak token for an identity that deployment did not provision as this Satellite.
        try (HostLocalThemisSatellite impostor = new HostLocalThemisSatellite(
                settings("kyb-impostor-host", keycloak.administratorEvidence), () -> trustAnchors,
                rejectedChannel, CLOCK)) {
            impostor.start();
            await(() -> rejectedChannel.rejectedRegistrations.get() > 0, "impostor registration rejected");
            KybernetesThemisAuthorizer impostorPep = new KybernetesThemisAuthorizer(impostor.localAuthoriser(),
                    impostor.operations(), CLOCK);
            assertFalse(impostorPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT));
        }

        centralChannel.muted.set(true);
        try {
            await(() -> !centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT),
                    "lost Themis heartbeat currency blocks CentralEngine decisions");
        } finally {
            centralChannel.muted.set(false);
        }
        await(() -> centralPep.permits(agent, KybernetesOperation.AGENT_HEARTBEAT),
                "restored verified currency resumes decisions");
    }

}
