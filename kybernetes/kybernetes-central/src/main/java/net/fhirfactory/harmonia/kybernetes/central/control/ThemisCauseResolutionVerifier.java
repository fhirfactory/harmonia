/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import net.fhirfactory.harmonia.kybernetes.api.domain.AuditRecoveryPath;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.service.ServiceMemberEvidence;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport;

/**
 * Decides, cause by cause, whether every recorded restriction cause has current, qualified evidence of resolution
 * (HCRL software-0.0.2 DR-8.3).
 *
 * <p><b>Principle.</b> A restriction is never cleared merely because the subsystem that reported it is alive. The
 * timed host-local Satellite evidence from {@link ThemisIntegrityRestorationEvidence} establishes current Themis
 * participation for a restriction epoch; under DR-8.3 it is not sufficient on its own. Each cause additionally needs
 * evidence specific to its condition, classified by {@link ThemisCauseCatalogue}:</p>
 * <ul>
 *   <li><b>Repository authority.</b> Every configured Themis Central member is queried through the existing
 *       management {@code Readiness} operation. The request must be issued strictly after the cause was asserted.
 *       At least one member must return all three repository facts as {@code true}; any member returning a repository
 *       fact as {@code false}, reporting HA pair loss, or omitting a required fact makes the evidence contradictory or
 *       partial and the cause stays unresolved. Members that cannot be reached contribute nothing (neither positive
 *       nor negative), so a single surviving member can evidence restoration when the other is down.</li>
 *   <li><b>Audit capture.</b> A qualified, authoritative {@code audit-capture} assessment and a functional observation
 *       from the exact mandatory-capture path must both be current and strictly post-assertion. The observation's
 *       decision epoch must equal the snapshot epoch being cleared. This establishes only that the capture function
 *       is operational; it does not acknowledge an individual earlier AuditEvent, reverse an operation such as
 *       revocation, or authorise its retry. Kleio retains audit ownership.</li>
 *   <li><b>Operator directed.</b> The existing general recovery contract (participation plus the essential-service
 *       and authority checks performed by {@link CompositeRecoveryVerifier}).</li>
 *   <li><b>Unrecognised.</b> Always unresolved.</li>
 * </ul>
 *
 * <p><b>Correspondence and concurrency.</b> Every cause must have been asserted at or before the snapshot epoch being
 * verified; a cause asserted later means the snapshot is stale. The clear that follows a positive result is submitted
 * at that same epoch, and any cause recorded meanwhile advances the epoch, so the clear is rejected as stale.</p>
 *
 * <p><b>Failure behaviour.</b> Any exception from a probe is treated as missing evidence for that member. This class
 * never clears anything and records no state other than what {@link ThemisIntegrityRestorationEvidence} keeps.</p>
 */
public final class ThemisCauseResolutionVerifier {
    /** Readiness facts that together evidence restored authoritative repository availability and integrity. */
    public static final Set<String> REPOSITORY_FACTS = Set.of("authoritativeRepositoryAvailable",
            "repositoryIntegrityVerified", "revisionEligibilityVerified");
    private static final String PAIR_LOSS_FACT = "haPairLossEstablished";

    private final ThemisCentralReadinessProbe readiness;
    private final Set<String> themisCentralIds;
    private final ThemisIntegrityRestorationEvidence participation;
    private final EssentialServiceEvidenceSource serviceEvidence;
    private final Clock clock;

    /**
     * Binds Themis readiness, host-local participation evidence and the configured Central member set.
     *
     * @param readiness existing Themis Central management readiness port
     * @param themisCentralIds deployment-configured Themis Central member identities; at least one
     * @param participation epoch-bound fresh-heartbeat evidence from the host-local Satellite
     * @param serviceEvidence qualified Kybernetes operational service assessments
     * @param clock trusted CentralEngine clock
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if no Themis Central identity is configured
     */
    public ThemisCauseResolutionVerifier(ThemisCentralReadinessProbe readiness, Set<String> themisCentralIds,
                                         ThemisIntegrityRestorationEvidence participation,
                                         EssentialServiceEvidenceSource serviceEvidence, Clock clock) {
        this.readiness = Objects.requireNonNull(readiness, "readiness");
        this.themisCentralIds = Set.copyOf(Objects.requireNonNull(themisCentralIds, "themisCentralIds"));
        this.participation = Objects.requireNonNull(participation, "participation");
        this.serviceEvidence = Objects.requireNonNull(serviceEvidence, "serviceEvidence");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (this.themisCentralIds.isEmpty()) {
            throw new IllegalArgumentException("at least one Themis Central member must be configured");
        }
    }

    /**
     * Assesses all active causes for one verified snapshot epoch.
     *
     * @param causes every active cause read from the current writer; must be non-empty
     * @param snapshotEpoch control epoch of the snapshot that will be cleared if this succeeds
     * @return {@code VERIFIED} or the first unmet, non-sensitive reason code
     * Evidence-source failures are reported as unmet evidence rather than propagated.
     */
    public CompositeRecoveryVerifier.Outcome assess(List<ControlCause> causes, long snapshotEpoch) {
        if (causes == null || causes.isEmpty()) {
            return CompositeRecoveryVerifier.Outcome.unmet("CONTROL_CAUSE_UNATTRIBUTED");
        }
        // Keep the original audit expiry through all later repository probes.
        var deadlines = new java.util.ArrayList<Instant>();
        boolean participationChecked = false;
        for (ControlCause cause : causes) {
            if (cause == null) {
                return CompositeRecoveryVerifier.Outcome.unmet("CONTROL_CAUSE_EVIDENCE_MALFORMED");
            }
            if (cause.controlEpoch() > snapshotEpoch) {
                return CompositeRecoveryVerifier.Outcome.unmet("CONTROL_CAUSE_NEWER_THAN_SNAPSHOT");
            }
            if (!participationChecked) {
                if (!participation.restoredSince(snapshotEpoch)) {
                    return CompositeRecoveryVerifier.Outcome.unmet("THEMIS_INTEGRITY_NOT_EVIDENCED");
                }
                participationChecked = true;
            }
            String unmet = switch (ThemisCauseCatalogue.classify(cause)) {
                case REPOSITORY_AUTHORITY -> repositoryRestoredAfter(cause.assertedAt());
                case AUDIT_CAPTURE_FUNCTION -> auditCaptureRestoredAfter(cause, snapshotEpoch, deadlines);
                case OPERATOR_DIRECTED -> null;
                case UNRECOGNISED -> "THEMIS_CAUSE_UNRECOGNISED";
            };
            if (unmet != null) {
                return CompositeRecoveryVerifier.Outcome.unmet(unmet);
            }
        }
        Instant finished = clock.instant();
        if (deadlines.stream().anyMatch(expiry -> !expiry.isAfter(finished))) {
            return CompositeRecoveryVerifier.Outcome.unmet("THEMIS_AUDIT_CAPTURE_EVIDENCE_STALE");
        }
        return new CompositeRecoveryVerifier.Outcome(true, "VERIFIED",
                deadlines.stream().min(Instant::compareTo).orElse(Instant.MAX));
    }

    /** Requires current service status plus actual capture-port evidence bound to this cause and decision epoch. */
    private String auditCaptureRestoredAfter(ControlCause cause, long decisionEpoch, List<Instant> deadlines) {
        Instant now = clock.instant();
        if (!now.isAfter(cause.assertedAt())) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_NOT_AFTER_CAUSE";
        }
        List<ServiceAssessment> assessments;
        try {
            assessments = serviceEvidence.assessSince(EssentialServiceAssessor.AUDIT_CAPTURE,
                    cause.assertedAt(), now);
        } catch (RuntimeException unavailable) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_UNAVAILABLE";
        }
        if (assessments == null || assessments.isEmpty()) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_ABSENT";
        }
        if (assessments.size() != 1 || assessments.getFirst() == null) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_CONFLICTING";
        }
        ServiceAssessment assessment = assessments.getFirst();
        if (!EssentialServiceAssessor.AUDIT_CAPTURE.equals(assessment.serviceId())
                || !assessment.observedAt().isAfter(cause.assertedAt())) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_NOT_AFTER_CAUSE";
        }
        if (assessment.observedAt().isAfter(now) || !assessment.validUntil().isAfter(now)) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_STALE";
        }
        if (!assessment.authoritative()) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_UNAUTHORITATIVE";
        }
        String path = AuditRecoveryPath.forCause(cause.causeId(), cause.reasonCode()).path();
        List<ServiceMemberEvidence> captureEvidence;
        try {
            captureEvidence = serviceEvidence.evidenceSince(EssentialServiceAssessor.AUDIT_CAPTURE,
                    path,
                    decisionEpoch, cause.assertedAt(), now);
        } catch (RuntimeException unavailable) {
            return "THEMIS_AUDIT_CAPTURE_PATH_EVIDENCE_UNAVAILABLE";
        }
        if (captureEvidence == null || captureEvidence.isEmpty()) {
            return "THEMIS_AUDIT_CAPTURE_PATH_EPOCH_EVIDENCE_ABSENT";
        }
        if (captureEvidence.stream().anyMatch(evidence ->
                !path.equals(evidence.capabilityPath())
                        || evidence.decisionEpoch() != decisionEpoch)) {
            return "THEMIS_AUDIT_CAPTURE_PATH_EPOCH_MISMATCH";
        }
        if (captureEvidence.stream().anyMatch(evidence -> !evidence.observedAt().isAfter(cause.assertedAt()))) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_NOT_AFTER_CAUSE";
        }
        List<ServiceMemberEvidence> current = captureEvidence.stream()
                .filter(evidence -> !evidence.observedAt().isAfter(now) && evidence.validUntil().isAfter(now))
                .toList();
        Instant completedAt = clock.instant();
        if (current.isEmpty() || current.size() != captureEvidence.size() || completedAt.isBefore(now)
                || !assessment.validUntil().isAfter(completedAt)
                || current.stream().anyMatch(evidence -> !evidence.isCurrentAt(completedAt))) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_STALE";
        }
        if (current.stream().anyMatch(evidence -> !evidence.authoritative())) {
            return "THEMIS_AUDIT_CAPTURE_EVIDENCE_UNAUTHORITATIVE";
        }
        deadlines.add(assessment.validUntil());
        current.forEach(sample -> deadlines.add(sample.validUntil()));
        Map<EvidenceSource, Boolean> outcomes = new HashMap<>();
        for (ServiceMemberEvidence evidence : current) {
            Boolean previous = outcomes.putIfAbsent(new EvidenceSource(evidence.memberId(), evidence.observerId()),
                    evidence.functional());
            if (previous != null && previous != evidence.functional()) {
                return "THEMIS_AUDIT_CAPTURE_EVIDENCE_CONFLICTING";
            }
        }
        boolean functionalPath = current.stream().anyMatch(ServiceMemberEvidence::functional);
        if (!functionalPath) {
            return "THEMIS_AUDIT_CAPTURE_NOT_RESTORED";
        }
        if (assessment.condition() == ServiceCondition.AVAILABLE
                || assessment.condition() == ServiceCondition.DEGRADED) {
            if (current.stream().anyMatch(evidence -> !evidence.functional())) {
                return "THEMIS_AUDIT_CAPTURE_EVIDENCE_CONFLICTING";
            }
            return null;
        }
        return assessment.condition() == ServiceCondition.UNAVAILABLE
                ? "THEMIS_AUDIT_CAPTURE_NOT_RESTORED" : "THEMIS_AUDIT_CAPTURE_EVIDENCE_UNRESOLVED";
    }

    /** Identify a member and its observer together so reports from distinct sources remain distinguishable. */
    private record EvidenceSource(String memberId, String observerId) {
    }

    /** Requires at least one post-cause positive repository report and rejects contradictory or partial reports. */
    private String repositoryRestoredAfter(Instant assertedAt) {
        int positive = 0;
        for (String member : themisCentralIds.stream().sorted().toList()) {
            Instant requestedAt = clock.instant();
            if (!requestedAt.isAfter(assertedAt)) {
                return "THEMIS_READINESS_NOT_AFTER_CAUSE";
            }
            CentralManagementStatusReport report;
            try {
                report = readiness.readiness(member);
            } catch (Exception unavailable) {
                continue;
            }
            if (report == null) {
                continue;
            }
            Boolean pairLost = report.readinessFacts().get(PAIR_LOSS_FACT);
            if (Boolean.TRUE.equals(pairLost)) {
                return "THEMIS_REPOSITORY_EVIDENCE_CONTRADICTORY";
            }
            for (String fact : REPOSITORY_FACTS) {
                Boolean value = report.readinessFacts().get(fact);
                if (value == null) {
                    return "THEMIS_REPOSITORY_EVIDENCE_PARTIAL";
                }
                if (!value) {
                    return "THEMIS_REPOSITORY_NOT_RESTORED";
                }
            }
            positive++;
        }
        return positive > 0 ? null : "THEMIS_REPOSITORY_EVIDENCE_ABSENT";
    }
}
