/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Sender, scope, freshness, and replay checks for transient essential-service evidence. */
class EssentialServiceEvidenceRegistryTest {
    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 missing evidence remains indeterminate")
    void missingEvidenceDoesNotBecomeHealthy() {
        EssentialServiceEvidenceRegistry registry = registry();

        List<ServiceAssessment> assessments = registry.currentAssessments(NOW);

        assertEquals(5, assessments.size());
        assertTrue(assessments.stream().allMatch(result -> result.condition() == ServiceCondition.INDETERMINATE));
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 trusted current scoped reports are assessed")
    void trustedReportsProduceCurrentAssessments() {
        EssentialServiceEvidenceRegistry registry = registry();
        for (String service : EssentialServiceAssessor.REQUIRED_SERVICE_IDS) {
            String observer = trustedObservers().get(service).iterator().next();
            for (String member : expectedMembers().get(service)) {
                assertTrue(registry.record(observer, evidence(service, member, observer, "Harmonia", NOW)));
            }
        }

        assertTrue(registry.currentAssessments(NOW).stream()
                .allMatch(result -> result.condition() == ServiceCondition.AVAILABLE));
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 untrusted, wrong-scope, expired and replayed reports are rejected")
    void invalidReportsCannotSatisfyServiceReadiness() {
        EssentialServiceEvidenceRegistry registry = registry();
        ServiceMemberEvidence base = evidence("echo-sync", "satellite-a", "observer-a", "Harmonia", NOW);

        assertFalse(registry.record("attacker", base));
        assertFalse(registry.record("observer-a", evidence("echo-sync", "satellite-a", "observer-a",
                "OtherSolution", NOW)));
        assertFalse(registry.record("observer-a", evidence("echo-sync", "satellite-a", "observer-a",
                "Harmonia", NOW.minusSeconds(6))));
        assertTrue(registry.record("observer-a", base));
        assertFalse(registry.record("observer-a", evidence("echo-sync", "satellite-a", "observer-a",
                "Harmonia", NOW.minusSeconds(1))));
        assertEquals(ServiceCondition.INDETERMINATE,
                registry.currentAssessments(NOW).stream().filter(row -> row.serviceId().equals("echo-async"))
                        .findFirst().orElseThrow().condition());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 conflicting same-time evidence invalidates the prior sample")
    void equalTimeConflictRemovesPreviouslyTrustedSample() {
        EssentialServiceEvidenceRegistry registry = registry();
        ServiceMemberEvidence available = evidence("echo-sync", "satellite-a", "observer-a", "Harmonia", NOW);
        ServiceMemberEvidence contradictory = new ServiceMemberEvidence("echo-sync", "Harmonia", "satellite-a",
                "observer-a", false, NOW, NOW.plusSeconds(5), true);
        assertTrue(registry.record("observer-a", available));

        assertFalse(registry.record("observer-a", contradictory));
        assertFalse(registry.record("observer-a", available),
                "replaying either side of an equal-time conflict cannot resolve it");

        assertEquals(ServiceCondition.INDETERMINATE, registry.currentAssessments(NOW).stream()
                .filter(row -> row.serviceId().equals("echo-sync")).findFirst().orElseThrow().condition());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 post-cause assessment excludes equal-time evidence")
    void assessmentSinceCauseRequiresStrictlyNewerEvidence() {
        EssentialServiceEvidenceRegistry registry = registry();
        ServiceMemberObservation auditOutcome = new ServiceMemberObservation(EssentialServiceAssessor.AUDIT_CAPTURE,
                "Harmonia", "themis-central-a", ServiceEvidenceType.AUDIT_CAPTURE_OUTCOME, true,
                NOW, NOW.plusSeconds(5), ServiceMemberObservation.MANDATORY_AUDIT_CAPTURE_PATH, 1);
        assertTrue(registry.record("themis-central-a", auditOutcome));

        ServiceMemberObservation unrelatedPath = new ServiceMemberObservation(EssentialServiceAssessor.AUDIT_CAPTURE,
                "Harmonia", "themis-central-a", ServiceEvidenceType.AUDIT_CAPTURE_OUTCOME, true,
                NOW, NOW.plusSeconds(5), "unrelated-capture", 1);
        assertFalse(registry.record("themis-central-a", unrelatedPath));

        assertEquals(1, registry.assessSince(EssentialServiceAssessor.AUDIT_CAPTURE,
                NOW.minusSeconds(1), NOW).size());
        assertTrue(registry.assessSince(EssentialServiceAssessor.AUDIT_CAPTURE, NOW, NOW).isEmpty());
        assertEquals(1, registry.evidenceSince(EssentialServiceAssessor.AUDIT_CAPTURE,
                ServiceMemberObservation.MANDATORY_AUDIT_CAPTURE_PATH, 1, NOW.minusSeconds(1), NOW).size());
        assertTrue(registry.evidenceSince(EssentialServiceAssessor.AUDIT_CAPTURE,
                ServiceMemberObservation.MANDATORY_AUDIT_CAPTURE_PATH, 2, NOW.minusSeconds(1), NOW).isEmpty());
        assertTrue(registry.evidenceSince(EssentialServiceAssessor.AUDIT_CAPTURE,
                "unrelated-path", 1, NOW.minusSeconds(1), NOW).isEmpty());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 viewer availability remains advisory")
    void viewerFailureIsRetainedAsAdvisoryEvidence() {
        EssentialServiceEvidenceRegistry registry = registry();
        ServiceMemberObservation viewer = new ServiceMemberObservation("echo-viewer", "Harmonia",
                "log-central-a", ServiceEvidenceType.ECHO_VIEWER_ADVISORY, false,
                NOW, NOW.plusSeconds(5));

        assertTrue(registry.record("observer-a", viewer));
        ServiceAssessment assessment = registry.currentAssessments(NOW).stream()
                .filter(row -> row.serviceId().equals("echo-viewer")).findFirst().orElseThrow();

        assertEquals(ServiceCondition.INDETERMINATE, assessment.condition());
        assertFalse(assessment.authoritative());
    }

    private static EssentialServiceEvidenceRegistry registry() {
        return new EssentialServiceEvidenceRegistry("Harmonia", expectedMembers(), trustedObservers(),
                Duration.ofSeconds(5), new EssentialServiceAssessor(), Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static Map<String, Set<String>> expectedMembers() {
        return Map.of("echo-sync", Set.of("satellite-a"), "echo-async", Set.of("satellite-a"),
                "echo-persistence", Set.of("log-central-a"), "kybernetes", Set.of("central-a", "central-b"),
                EssentialServiceAssessor.AUDIT_CAPTURE, Set.of("themis-central-a"));
    }

    private static Map<String, Set<String>> trustedObservers() {
        return Map.of("echo-sync", Set.of("observer-a", "observer-b"),
                "echo-async", Set.of("observer-a", "observer-b"),
                "echo-persistence", Set.of("observer-a", "observer-b"),
                "kybernetes", Set.of("central-a", "central-b"),
                EssentialServiceAssessor.AUDIT_CAPTURE, Set.of("themis-central-a"));
    }

    private static ServiceMemberEvidence evidence(String service, String member, String observer,
                                                  String scope, Instant at) {
        boolean auditCapture = EssentialServiceAssessor.AUDIT_CAPTURE.equals(service);
        return new ServiceMemberEvidence(service, scope, member, observer, true,
                at, at.plusSeconds(5), true,
                auditCapture ? ServiceMemberObservation.MANDATORY_AUDIT_CAPTURE_PATH : service,
                auditCapture ? 1 : 0);
    }
}