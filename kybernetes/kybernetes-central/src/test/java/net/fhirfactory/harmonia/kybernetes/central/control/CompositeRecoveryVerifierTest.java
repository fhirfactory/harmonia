/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import net.fhirfactory.harmonia.kybernetes.api.domain.AuditRecoveryPath;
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
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport;
import net.fhirfactory.harmonia.themis.core.management.valuesets.CentralManagementStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetAuthoritySnapshot;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.service.ServiceMemberEvidence;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Automatic, evidence-verified recovery conditions (KYBERNETES recovery contract; SA direction on Themis; DR-8.3
 * cause-specific evidence). Unless a test says otherwise, the restriction carries one operator cause, which is
 * resolved under the general contract, so the general conditions can be exercised in isolation.
 */
class CompositeRecoveryVerifierTest {
    private static final Instant START = Instant.parse("2026-12-14T08:00:00Z");
    private static final Duration BOUND = Duration.ofSeconds(4);
    private static final Map<String, Boolean> RESTORED = Map.of("authoritativeRepositoryAvailable", true,
            "repositoryIntegrityVerified", true, "revisionEligibilityVerified", true,
            "haPairLossEstablished", false, "processingPermissionConfirmed", true,
            "mandatoryAuditCaptureAvailable", true);
    private final AtomicReference<List<ControlCause>> causes = new AtomicReference<>(
            List.of(cause(ControlCause.Source.OPERATOR, "OPERATOR_GLOBAL_HOLD", 1, START.minusSeconds(60))));
    private final Map<String, Object> readiness = new java.util.concurrent.ConcurrentHashMap<>(Map.of(
            "themis-a", report(RESTORED), "themis-b", report(RESTORED)));

    @Test
    @DisplayName("Resolved Themis integrity failure clears only after a post-hold Themis heartbeat is evidenced")
    void themisRestorationRequiresPostRestrictionEvidence() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.BLOCKED);
        CompositeRecoveryVerifier verifier = verifier(clock, themis, services(clock, null));

        assertEquals("THEMIS_INTEGRITY_NOT_EVIDENCED", verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 5))
                .reasonCode(), "first observation opens the window");
        themis.set(AuthorityState.OPERATIONAL);
        clock.advance(Duration.ofSeconds(2));
        assertFalse(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 5)),
                "an OPERATIONAL Satellite inside the window may still hold a pre-hold heartbeat");
        clock.advance(Duration.ofSeconds(3));
        assertTrue(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 5)),
                "after one bound, OPERATIONAL proves a heartbeat issued after the hold");
    }

    @Test
    @DisplayName("A later restriction epoch restarts the window; earlier verification cannot clear it")
    void laterRestrictionCannotBeClearedByEarlierEvidence() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.OPERATIONAL);
        CompositeRecoveryVerifier verifier = verifier(clock, themis, services(clock, null));
        verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 5));
        clock.advance(Duration.ofSeconds(5));
        assertTrue(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 5)));

        assertFalse(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 7)), "new epoch, new window");
        assertFalse(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 5)),
                "a lower epoch than the tracked restriction is never verified");
        clock.advance(Duration.ofSeconds(5));
        assertTrue(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 7)));
    }

    @Test
    @DisplayName("Non-functioning or stale essential services and stale authority block recovery")
    void serviceAndAuthorityConditionsFailClosed() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.OPERATIONAL);
        AtomicReference<ServiceCondition> echoSync = new AtomicReference<>(ServiceCondition.UNAVAILABLE);
        CompositeRecoveryVerifier verifier = verifier(clock, themis, services(clock, echoSync));
        ControlPlaneStateSnapshot held = snapshot(clock, ControlState.HOLD_GLOBAL, 3);

        assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING", verifier.assess(held).reasonCode());
        echoSync.set(ServiceCondition.INDETERMINATE);
        assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING", verifier.assess(held).reasonCode());
        echoSync.set(ServiceCondition.DEGRADED);
        verifier.assess(held);
        clock.advance(Duration.ofSeconds(5));
        assertEquals("AUTHORITY_NOT_CURRENT", verifier.assess(held).reasonCode(), "the old snapshot has expired");
        assertTrue(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 3)),
                "DEGRADED (functioning) services suffice once Themis evidence and fresh authority exist");

        CompositeRecoveryVerifier noEvidence = verifier(clock, themis, now -> null);
        assertEquals("ESSENTIAL_SERVICE_EVIDENCE_ABSENT", noEvidence.assess(snapshot(clock, ControlState.NONE, 3))
                .reasonCode());
        CompositeRecoveryVerifier throwing = verifier(clock, themis, now -> {
            throw new IllegalStateException("source down");
        });
        assertEquals("RECOVERY_EVIDENCE_UNAVAILABLE", throwing.assess(snapshot(clock, ControlState.NONE, 3))
                .reasonCode());
    }

    @Test
    @DisplayName("Unrestricted (rejoin) verification needs current Themis authority but no restoration window")
    void unrestrictedStateUsesCurrentThemisAuthority() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.OPERATIONAL);
        CompositeRecoveryVerifier verifier = verifier(clock, themis, services(clock, null));
        assertTrue(verifier.isVerified(snapshot(clock, ControlState.NONE, 2)));
        themis.set(AuthorityState.BLOCKED);
        assertFalse(verifier.isVerified(snapshot(clock, ControlState.NONE, 2)));
    }

    @Test
    @DisplayName("DR-8.3 service availability without a matching capture path does not clear an audit cause")
    void auditCauseNeedsCapturePathEvidenceBeyondServiceAvailability() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.OPERATIONAL);
        AtomicReference<ServiceCondition> captureFunction = new AtomicReference<>(ServiceCondition.UNAVAILABLE);
        CompositeRecoveryVerifier verifier = verifier(clock, themis, services(clock, null, captureFunction));
        causes.set(List.of(cause(ControlCause.Source.THEMIS, "THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE", 4,
                START.minusSeconds(1))));
        for (int minute = 0; minute < 10; minute++) {
            clock.advance(Duration.ofMinutes(1));
            assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING",
                    verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 4)).reasonCode());
        }
        captureFunction.set(ServiceCondition.AVAILABLE);
        assertEquals("THEMIS_INTEGRITY_NOT_EVIDENCED",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 4)).reasonCode());
        clock.advance(BOUND.plusSeconds(1));
        assertEquals("THEMIS_AUDIT_CAPTURE_PATH_EPOCH_EVIDENCE_ABSENT",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 4)).reasonCode(),
                "an AVAILABLE service summary does not substitute for matching path and epoch evidence");

        causes.set(List.of(cause(ControlCause.Source.THEMIS, "THEMIS_REPOSITORY_INTEGRITY_FAILURE", 3,
                        START.minusSeconds(2)),
                cause(ControlCause.Source.THEMIS, "THEMIS_REPOSITORY_AUDIT_UNAVAILABLE", 4, START.minusSeconds(1))));
        captureFunction.set(ServiceCondition.UNAVAILABLE);
        assertEquals("ESSENTIAL_SERVICE_NOT_FUNCTIONING",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 4)).reasonCode());
    }

    @Test
    @DisplayName("DR-8.3 all six audit causes require authoritative post-assertion capture evidence")
    void everyAuditCauseRequiresPostAssertionCaptureFunctionEvidence() {
        List<String> auditReasons = List.of("THEMIS_REPOSITORY_AUDIT_UNAVAILABLE",
                "THEMIS_REPOSITORY_AUDIT_UNCONFIRMED", "THEMIS_PASSPORT_AUDIT_UNAVAILABLE",
                "THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE", "THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE",
                "THEMIS_ROLE_ASSIGNMENT_RESULT_AUDIT_UNAVAILABLE");

        for (String reason : auditReasons) {
            MutableClock clock = new MutableClock(START);
            AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.OPERATIONAL);
            AtomicReference<List<ServiceMemberEvidence>> captureSamples = new AtomicReference<>(List.of());
            ThemisCauseResolutionVerifier verifier = causeResolution(clock, themis, now -> List.of(
                            auditAssessment(ServiceCondition.DEGRADED, true, now.minusSeconds(1),
                                    now.plusSeconds(10), "observer-a")),
                    now -> captureSamples.get());
            ControlCause cause = cause(ControlCause.Source.THEMIS, reason, 4, START.minusSeconds(1));

            assertFalse(verifier.assess(List.of(cause), 4).verified(), "the observation window must be opened");
            clock.advance(BOUND.plusSeconds(1));
            captureSamples.set(List.of(auditEvidence(cause, true, true, clock.instant().minusSeconds(1),
                    clock.instant().plusSeconds(10), "observer-a", 4)));

            assertTrue(verifier.assess(List.of(cause), 4).verified(), reason);
            var unrelated = new ControlCause(UUID.randomUUID(), 4, cause.source(), reason, "test", cause.assertedAt());
            assertFalse(verifier.assess(List.of(unrelated), 4).verified());
            assertFalse(verifier.assess(List.of(cause, unrelated), 4).verified());
        }
    }

    @Test
    @DisplayName("DR-8.3 stale, false, unauthoritative, pre-cause and conflicting audit evidence stays unresolved")
    void auditEvidenceGapsRemainExplicitAndCauseSpecific() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.OPERATIONAL);
        AtomicReference<List<ServiceAssessment>> samples = new AtomicReference<>(List.of());
        AtomicReference<List<ServiceMemberEvidence>> captureSamples = new AtomicReference<>(List.of());
        ThemisCauseResolutionVerifier verifier = causeResolution(clock, themis, now -> samples.get(),
                now -> captureSamples.get());
        ControlCause cause = cause(ControlCause.Source.THEMIS, "THEMIS_PASSPORT_AUDIT_UNAVAILABLE", 4,
                START.minusSeconds(1));

        assertFalse(verifier.assess(List.of(cause), 4).verified());
        clock.advance(BOUND.plusSeconds(1));
        Instant now = clock.instant();
        samples.set(List.of(auditAssessment(ServiceCondition.AVAILABLE, true, now.minusSeconds(1),
                now.plusSeconds(10), "observer-a")));
        assertEquals("THEMIS_AUDIT_CAPTURE_PATH_EPOCH_EVIDENCE_ABSENT",
                verifier.assess(List.of(cause), 4).reasonCode());

        samples.set(List.of(auditAssessment(ServiceCondition.UNAVAILABLE, true, now.minusSeconds(1),
                now.plusSeconds(10), "observer-a")));
        captureSamples.set(List.of(auditEvidence(cause, false, true, now.minusSeconds(1), now.plusSeconds(10),
                "observer-a", 4)));
        assertEquals("THEMIS_AUDIT_CAPTURE_NOT_RESTORED", verifier.assess(List.of(cause), 4).reasonCode());

        samples.set(List.of(auditAssessment(ServiceCondition.AVAILABLE, false, now.minusSeconds(1),
                now.plusSeconds(10), "observer-a")));
        captureSamples.set(List.of(auditEvidence(cause, true, true, now.minusSeconds(1), now.plusSeconds(10),
                "observer-a", 4)));
        assertEquals("THEMIS_AUDIT_CAPTURE_EVIDENCE_UNAUTHORITATIVE",
                verifier.assess(List.of(cause), 4).reasonCode());

        samples.set(List.of(auditAssessment(ServiceCondition.AVAILABLE, true, now.minusSeconds(1),
                now.plusSeconds(10), "observer-a")));
        captureSamples.set(List.of(auditEvidence(cause, true, true, cause.assertedAt(), now.plusSeconds(10),
                "observer-a", 4)));
        assertEquals("THEMIS_AUDIT_CAPTURE_PATH_EPOCH_EVIDENCE_ABSENT",
                verifier.assess(List.of(cause), 4).reasonCode());

        samples.set(List.of(auditAssessment(ServiceCondition.DEGRADED, true, now.minusSeconds(1),
                now.plusSeconds(10), "observer-a")));
        captureSamples.set(List.of(auditEvidence(cause, true, true, now.minusSeconds(1), now.plusSeconds(10),
                        "observer-a", 4),
                auditEvidence(cause, false, true, now.minusSeconds(1), now.plusSeconds(10), "observer-a", 4)));
        assertEquals("THEMIS_AUDIT_CAPTURE_EVIDENCE_CONFLICTING",
                verifier.assess(List.of(cause), 4).reasonCode());

        samples.set(List.of(auditAssessment(ServiceCondition.AVAILABLE, true, START.minusSeconds(1),
                now.plusSeconds(10), "observer-a")));
        captureSamples.set(List.of(auditEvidence(cause, true, true, now.minusSeconds(1), now.plusSeconds(10),
                "observer-a", 3)));
        assertEquals("THEMIS_AUDIT_CAPTURE_PATH_EPOCH_EVIDENCE_ABSENT",
                verifier.assess(List.of(cause(ControlCause.Source.THEMIS,
                        "THEMIS_REPOSITORY_AUDIT_UNAVAILABLE", 4, START.minusSeconds(2)),
                        cause(ControlCause.Source.THEMIS, "THEMIS_PASSPORT_AUDIT_UNAVAILABLE", 4, START)), 4)
                        .reasonCode());

        samples.set(List.of(auditAssessment(ServiceCondition.AVAILABLE, true, now.minusSeconds(1),
                now.plusSeconds(10), "observer-a")));
        captureSamples.set(List.of(auditEvidence(cause, true, true, now.minusSeconds(1),
                now.minusNanos(1), "observer-a", 4)));
        assertEquals("THEMIS_AUDIT_CAPTURE_EVIDENCE_STALE", verifier.assess(List.of(cause), 4).reasonCode());
    }

    @Test
    @DisplayName("DR-8.3 Repository cause clears only on complete, current, non-contradictory readiness plus heartbeat")
    void repositoryCauseNeedsCorrespondingReadinessEvidence() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.BLOCKED);
        CompositeRecoveryVerifier verifier = verifier(clock, themis, services(clock, null));
        causes.set(List.of(cause(ControlCause.Source.THEMIS, "THEMIS_REPOSITORY_INTEGRITY_FAILURE", 6,
                START.plusSeconds(1))));
        verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 6));
        clock.advance(Duration.ofSeconds(5));
        assertEquals("THEMIS_INTEGRITY_NOT_EVIDENCED", verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 6))
                .reasonCode(), "positive readiness without a fresh heartbeat is insufficient");
        themis.set(AuthorityState.OPERATIONAL);

        readiness.put("themis-a", report(with(RESTORED, "repositoryIntegrityVerified", false)));
        assertEquals("THEMIS_REPOSITORY_NOT_RESTORED",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 6)).reasonCode());
        Map<String, Boolean> partial = new java.util.HashMap<>(RESTORED);
        partial.remove("revisionEligibilityVerified");
        readiness.put("themis-a", report(partial));
        assertEquals("THEMIS_REPOSITORY_EVIDENCE_PARTIAL",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 6)).reasonCode());
        readiness.put("themis-a", report(with(RESTORED, "haPairLossEstablished", true)));
        assertEquals("THEMIS_REPOSITORY_EVIDENCE_CONTRADICTORY",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 6)).reasonCode());
        readiness.put("themis-a", new IllegalStateException("member down"));
        readiness.put("themis-b", new IllegalStateException("member down"));
        assertEquals("THEMIS_REPOSITORY_EVIDENCE_ABSENT",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 6)).reasonCode());
        readiness.put("themis-b", report(RESTORED));
        assertTrue(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 6)),
                "one surviving member with complete positive evidence and no contradiction suffices");
        readiness.put("themis-a", report(with(RESTORED, "authoritativeRepositoryAvailable", false)));
        assertFalse(verifier.isVerified(snapshot(clock, ControlState.HOLD_GLOBAL, 6)),
                "a contradicting member blocks restoration even when the other is positive");
    }

    @Test
    @DisplayName("DR-8.3 Stale, unattributed, unrecognised or later causes are rejected")
    void invalidOrStaleCauseEvidenceIsRejected() {
        MutableClock clock = new MutableClock(START);
        AtomicReference<AuthorityState> themis = new AtomicReference<>(AuthorityState.OPERATIONAL);
        CompositeRecoveryVerifier verifier = verifier(clock, themis, services(clock, null));
        verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 8));
        clock.advance(Duration.ofSeconds(5));

        causes.set(List.of());
        assertEquals("CONTROL_CAUSE_UNATTRIBUTED", verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 8))
                .reasonCode());
        causes.set(null);
        assertEquals("CONTROL_CAUSE_EVIDENCE_UNAVAILABLE",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 8)).reasonCode());
        causes.set(List.of(cause(ControlCause.Source.THEMIS, "THEMIS_NEW_UNMAPPED_CONDITION", 8, START)));
        assertEquals("THEMIS_CAUSE_UNRECOGNISED", verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 8))
                .reasonCode());
        causes.set(List.of(cause(ControlCause.Source.OPERATOR, "OPERATOR_GLOBAL_HOLD", 9, START)));
        assertEquals("CONTROL_CAUSE_NEWER_THAN_SNAPSHOT",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 8)).reasonCode(),
                "a cause asserted after the verified snapshot means the snapshot is stale");
        causes.set(List.of(cause(ControlCause.Source.THEMIS, "THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE", 8,
                clock.instant().plusSeconds(30))));
        assertEquals("THEMIS_READINESS_NOT_AFTER_CAUSE",
                verifier.assess(snapshot(clock, ControlState.HOLD_GLOBAL, 8)).reasonCode(),
                "readiness requested before the cause assertion cannot evidence its resolution");

        causes.set(List.of());
        verifier.assess(snapshot(clock, ControlState.SYSTEM_HALT, 10));
        clock.advance(Duration.ofSeconds(5));
        assertTrue(verifier.isVerified(snapshot(clock, ControlState.SYSTEM_HALT, 10)),
                "an unattributed SYSTEM_HALT keeps the existing general recovery contract");
    }

    private CompositeRecoveryVerifier verifier(MutableClock clock, AtomicReference<AuthorityState> themis,
                                               java.util.function.Function<Instant, List<ServiceAssessment>> svc) {
        ThemisIntegrityRestorationEvidence participation =
                new ThemisIntegrityRestorationEvidence(themis::get, BOUND, clock);
        ThemisCauseResolutionVerifier causeResolution = causeResolution(clock, themis, svc::apply, participation);
        return new CompositeRecoveryVerifier(svc::apply, participation, themis::get, causes::get,
                causeResolution, clock);
    }

    private ThemisCauseResolutionVerifier causeResolution(MutableClock clock,
                                                          AtomicReference<AuthorityState> themis,
                                                          java.util.function.Function<Instant,
                                                                  List<ServiceAssessment>> serviceEvidence) {
        return causeResolution(clock, themis, serviceEvidence, now -> List.of());
    }

    private ThemisCauseResolutionVerifier causeResolution(MutableClock clock,
                                                          AtomicReference<AuthorityState> themis,
                                                          java.util.function.Function<Instant,
                                                                  List<ServiceAssessment>> serviceEvidence,
                                                          java.util.function.Function<Instant,
                                                                  List<ServiceMemberEvidence>> captureEvidence) {
        return causeResolution(clock, themis, serviceEvidence, new ThemisIntegrityRestorationEvidence(
                themis::get, BOUND, clock), captureEvidence);
    }

    private ThemisCauseResolutionVerifier causeResolution(MutableClock clock,
                                                          AtomicReference<AuthorityState> themis,
                                                          java.util.function.Function<Instant,
                                                                  List<ServiceAssessment>> serviceEvidence,
                                                          ThemisIntegrityRestorationEvidence participation) {
        return causeResolution(clock, themis, serviceEvidence, participation, now -> List.of());
    }

    private ThemisCauseResolutionVerifier causeResolution(MutableClock clock,
                                                          AtomicReference<AuthorityState> themis,
                                                          java.util.function.Function<Instant,
                                                                  List<ServiceAssessment>> serviceEvidence,
                                                          ThemisIntegrityRestorationEvidence participation,
                                                          java.util.function.Function<Instant,
                                                                  List<ServiceMemberEvidence>> captureEvidence) {
        EssentialServiceEvidenceSource evidenceSource = new EssentialServiceEvidenceSource() {
            /** Supply the fixture’s complete service assessment at the requested evaluation time. */
            @Override
            public List<ServiceAssessment> currentAssessments(Instant now) {
                return serviceEvidence.apply(now);
            }

            /** Supply path-specific observations separately from general service availability. */
            @Override
            public List<ServiceMemberEvidence> evidenceSince(String serviceId, String capabilityPath,
                                                              long decisionEpoch, Instant notBefore, Instant now) {
                return captureEvidence.apply(now).stream()
                        .filter(evidence -> evidence.serviceId().equals(serviceId)
                                && evidence.capabilityPath().equals(capabilityPath)
                                && evidence.decisionEpoch() == decisionEpoch
                                && evidence.observedAt().isAfter(notBefore))
                        .toList();
            }
        };
        return new ThemisCauseResolutionVerifier(member -> {
            Object value = readiness.get(member);
            if (value instanceof RuntimeException failure) {
                throw failure;
            }
            return (CentralManagementStatusReport) value;
        }, Set.of("themis-a", "themis-b"), participation, evidenceSource, clock);
    }

    private static ServiceAssessment auditAssessment(ServiceCondition condition, boolean authoritative,
                                                     Instant observedAt, Instant validUntil, String observer) {
        int expected = condition == ServiceCondition.AVAILABLE ? 1 : 2;
        int functional = condition == ServiceCondition.UNAVAILABLE ? 0 : 1;
        Set<String> observers = condition == ServiceCondition.UNAVAILABLE
                ? Set.of(observer, observer + "-peer") : Set.of(observer);
        return new ServiceAssessment(EssentialServiceAssessor.AUDIT_CAPTURE, condition, functional, expected,
                authoritative, observedAt, validUntil, observers, "AUDIT_CAPTURE_OUTCOME");
    }

    private static ServiceMemberEvidence auditEvidence(ControlCause cause, boolean functional, boolean authoritative,
                                                       Instant observedAt, Instant validUntil,
                                                       String observer, long decisionEpoch) {
        return new ServiceMemberEvidence(EssentialServiceAssessor.AUDIT_CAPTURE, "Harmonia", "themis-central-a",
                observer, functional, observedAt, validUntil, authoritative,
                AuditRecoveryPath.forCause(cause.causeId(), cause.reasonCode()).path(), decisionEpoch);
    }

    private static ControlCause cause(ControlCause.Source source, String reason, long epoch, Instant assertedAt) {
        return new ControlCause(UUID.randomUUID(), epoch, source, reason, "test", assertedAt);
    }

    private static CentralManagementStatusReport report(Map<String, Boolean> facts) {
        return new CentralManagementStatusReport(CentralManagementStatus.INDETERMINATE, true, facts);
    }

    private static Map<String, Boolean> with(Map<String, Boolean> base, String fact, boolean value) {
        Map<String, Boolean> copy = new java.util.HashMap<>(base);
        copy.put(fact, value);
        return copy;
    }

    private static java.util.function.Function<Instant, List<ServiceAssessment>> services(
            MutableClock clock, AtomicReference<ServiceCondition> echoSyncCondition) {
        return services(clock, echoSyncCondition, null);
    }

    private static java.util.function.Function<Instant, List<ServiceAssessment>> services(
            MutableClock clock, AtomicReference<ServiceCondition> echoSyncCondition,
            AtomicReference<ServiceCondition> auditCaptureCondition) {
        return now -> {
            List<ServiceAssessment> result = new ArrayList<>();
            for (String id : EssentialServiceAssessor.REQUIRED_SERVICE_IDS) {
                ServiceCondition condition = id.equals(EssentialServiceAssessor.ECHO_SYNCHRONOUS)
                        && echoSyncCondition != null ? echoSyncCondition.get()
                        : id.equals(EssentialServiceAssessor.AUDIT_CAPTURE) && auditCaptureCondition != null
                                ? auditCaptureCondition.get() : ServiceCondition.AVAILABLE;
                int functional = switch (condition) {
                    case AVAILABLE -> 2;
                    case DEGRADED, INDETERMINATE -> 1;
                    case UNAVAILABLE -> 0;
                };
                result.add(new ServiceAssessment(id, condition, functional, 2, true, now.minusSeconds(1),
                        now.plusSeconds(30), Set.of("central-a", "central-b"), "QUALIFIED"));
            }
            return result;
        };
    }

    private static ControlPlaneStateSnapshot snapshot(MutableClock clock, ControlState control, long epoch) {
        Instant now = clock.instant();
        CurrentStateSnapshot current = new CurrentStateSnapshot(9, now, now.plusSeconds(3), true, List.of());
        TargetAuthoritySnapshot authority = new TargetAuthoritySnapshot(null, null, control, epoch, now,
                now.plusSeconds(3));
        return new ControlPlaneStateSnapshot(authority, current, now);
    }

    /** Deterministic test clock. */
    private static final class MutableClock extends Clock {
        private Instant now;

        private MutableClock(Instant start) {
            now = start;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        /** Identify the zone used for deterministic evidence timestamps. */
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        /** Keep the fixture clock’s time source independent of presentation zone. */
        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        /** Sample the current test time at this enforcement boundary. */
        @Override
        public Instant instant() {
            return now;
        }
    }
}
