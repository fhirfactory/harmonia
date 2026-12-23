/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.RequirementAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.RequirementOutcome;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.api.domain.SynkrisisAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fail-closed overall status tests for essential service evidence. */
class EssentialServiceAssessorTest {
    private static final Instant NOW = Instant.parse("2026-12-13T10:00:00Z");
    private final EssentialServiceAssessor assessor = new EssentialServiceAssessor();

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 target match is operational only with all current essential evidence")
    void targetMatchRequiresCompleteFunctionalServiceEvidence() {
        assertEquals(OperationalStatus.OPERATIONAL,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), availableServices(), NOW));
        assertEquals(OperationalStatus.INDETERMINATE,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), availableServices().subList(0, 3), NOW));
    }

    @Test
    @DisplayName("KYBERNETES-INGRESS-0001 STARTING remains distinct while required service evidence is incomplete")
    void startupStatusRemainsStartingUntilVerifiedUnavailableServiceExists() {
        List<ServiceAssessment> partial = availableServices().subList(0, 3);

        assertEquals(OperationalStatus.STARTING,
                assessor.overallStatus(target(SystemReadiness.STARTING), partial, NOW));
        assertEquals(OperationalStatus.NO_TARGET,
                assessor.overallStatus(target(SystemReadiness.NO_TARGET), partial, NOW));

        List<ServiceAssessment> unavailable = new ArrayList<>(partial);
        unavailable.set(0, assessment("echo-sync", ServiceCondition.UNAVAILABLE, 0, 2, NOW.plusSeconds(5)));
        assertEquals(OperationalStatus.DOWN,
                assessor.overallStatus(target(SystemReadiness.STARTING), unavailable, NOW));
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 degraded, unavailable and stale evidence stay distinct")
    void serviceImpairmentAndUncertaintyRemainDistinct() {
        List<ServiceAssessment> degraded = new ArrayList<>(availableServices());
        degraded.set(0, assessment("echo-sync", ServiceCondition.DEGRADED, 1, 2, NOW.plusSeconds(5)));
        assertEquals(OperationalStatus.DEGRADED,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), degraded, NOW));

        List<ServiceAssessment> unavailable = new ArrayList<>(availableServices());
        unavailable.set(0, assessment("echo-sync", ServiceCondition.UNAVAILABLE, 0, 2, NOW.plusSeconds(5)));
        assertEquals(OperationalStatus.DOWN,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), unavailable, NOW));

        List<ServiceAssessment> stale = new ArrayList<>(availableServices());
        stale.set(0, assessment("echo-sync", ServiceCondition.AVAILABLE, 2, 2, NOW));
        assertEquals(OperationalStatus.INDETERMINATE,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), stale, NOW));

        assertEquals(OperationalStatus.DOWN,
                assessor.overallStatus(target(SystemReadiness.NO_TARGET), unavailable, NOW),
                "confirmed required-service loss outranks absence of an active target");
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0002 assessment validity is clamped by the configured evidence age")
    void assessmentExpiryCannotOutliveItsEvidenceAge() {
        ServiceAssessment assessment = assessor.assessMembers("kybernetes", "prod", Set.of("central-a"),
                List.of(new ServiceMemberEvidence("kybernetes", "prod", "central-a", "observer-a", true,
                        NOW.minusSeconds(4), NOW.plusSeconds(10), true)), NOW, Duration.ofSeconds(5));

        assertEquals(NOW.plusSeconds(1), assessment.validUntil());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 conflicting service summaries are not averaged")
    void conflictingServiceSummariesAreIndeterminate() {
        List<ServiceAssessment> conflict = new ArrayList<>(availableServices());
        conflict.add(assessment("echo-sync", ServiceCondition.UNAVAILABLE, 0, 2, NOW.plusSeconds(5)));

        assertEquals(OperationalStatus.INDETERMINATE,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), conflict, NOW));
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 optional viewer advisory does not change essential status")
    void viewerAdvisoryCannotDegradeEssentialOperationalStatus() {
        List<ServiceAssessment> services = new ArrayList<>(availableServices());
        services.add(new ServiceAssessment("echo-viewer", ServiceCondition.INDETERMINATE, 0, 1,
                false, NOW.minusSeconds(1), NOW.plusSeconds(5), Set.of("observer-a"),
                "VIEWER_ADVISORY_UNAVAILABLE"));

        assertEquals(OperationalStatus.OPERATIONAL,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), services, NOW));
    }

    @Test
    @DisplayName("KYBERNETES-HA-0001 one observer cannot establish complete service loss")
    void oneObserverCannotEstablishLogicalUnavailability() {
        ServiceAssessment assessment = assessor.assessMembers("kybernetes", "prod",
                Set.of("central-a", "central-b"), List.of(
                        member("central-a", "observer-a", false),
                        member("central-b", "observer-a", false)), NOW, Duration.ofSeconds(5));

        assertEquals(ServiceCondition.INDETERMINATE, assessment.condition());
        assertEquals("UNAVAILABILITY_UNCONFIRMED", assessment.reasonCode());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0002 two qualified observers establish logical loss")
    void independentCompleteObservationsEstablishLogicalUnavailability() {
        List<ServiceMemberEvidence> evidence = List.of(
                member("central-a", "observer-a", false), member("central-b", "observer-a", false),
                member("central-a", "observer-b", false), member("central-b", "observer-b", false));

        ServiceAssessment assessment = assessor.assessMembers("kybernetes", "prod",
                Set.of("central-a", "central-b"), evidence, NOW, Duration.ofSeconds(5));

        assertEquals(ServiceCondition.UNAVAILABLE, assessment.condition());
        assertEquals(OperationalStatus.DOWN,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), replaceKybernetes(assessment), NOW));
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0002 one failed member with a functioning survivor is degraded")
    void availableSurvivorProducesDegradedService() {
        List<ServiceMemberEvidence> evidence = List.of(
                member("central-a", "observer-a", true), member("central-b", "observer-a", false),
                member("central-a", "observer-b", true), member("central-b", "observer-b", false));

        ServiceAssessment assessment = assessor.assessMembers("kybernetes", "prod",
                Set.of("central-a", "central-b"), evidence, NOW, Duration.ofSeconds(5));

        assertEquals(ServiceCondition.DEGRADED, assessment.condition());
        assertEquals(OperationalStatus.DEGRADED,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), replaceKybernetes(assessment), NOW));
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0002 wrong-scope evidence cannot establish availability")
    void wrongScopeEvidenceIsIndeterminate() {
        ServiceAssessment assessment = assessor.assessMembers("kybernetes", "prod",
                Set.of("central-a", "central-b"), List.of(
                        new ServiceMemberEvidence("kybernetes", "test", "central-a", "observer-a",
                                true, NOW.minusSeconds(1), NOW.plusSeconds(5), true)),
                NOW, Duration.ofSeconds(5));

        assertEquals(ServiceCondition.INDETERMINATE, assessment.condition());
        assertEquals(OperationalStatus.INDETERMINATE,
                assessor.overallStatus(target(SystemReadiness.OPERATIONAL), replaceKybernetes(assessment), NOW));
    }

    private static SynkrisisAssessment target(SystemReadiness readiness) {
        if (readiness == SystemReadiness.NO_TARGET) {
            return new SynkrisisAssessment(readiness, null, 3, true, ControlState.NONE, NOW, List.of());
        }
        return new SynkrisisAssessment(readiness, 1L, 3, true, ControlState.NONE, NOW,
                List.of(new RequirementAssessment("gateway", "gateway", RequirementOutcome.SATISFIED, 1, 1)));
    }

    private static List<ServiceAssessment> availableServices() {
        return List.of(assessment("echo-sync", ServiceCondition.AVAILABLE, 2, 2, NOW.plusSeconds(5)),
                assessment("echo-async", ServiceCondition.AVAILABLE, 2, 2, NOW.plusSeconds(5)),
                assessment("echo-persistence", ServiceCondition.AVAILABLE, 1, 1, NOW.plusSeconds(5)),
                assessment("kybernetes", ServiceCondition.AVAILABLE, 2, 2, NOW.plusSeconds(5)),
                assessment(EssentialServiceAssessor.AUDIT_CAPTURE, ServiceCondition.AVAILABLE, 1, 1,
                        NOW.plusSeconds(5)));
    }

    private static ServiceAssessment assessment(String serviceId, ServiceCondition condition,
                                                int functionalMembers, int expectedMembers, Instant validUntil) {
        return new ServiceAssessment(serviceId, condition, functionalMembers, expectedMembers,
                true, NOW.minusSeconds(1), validUntil, Set.of("observer-a", "observer-b"), "QUALIFIED");
    }

    private static ServiceMemberEvidence member(String memberId, String observerId, boolean functional) {
        return new ServiceMemberEvidence("kybernetes", "prod", memberId, observerId, functional,
                NOW.minusSeconds(1), NOW.plusSeconds(5), true);
    }

    private static List<ServiceAssessment> replaceKybernetes(ServiceAssessment assessment) {
        List<ServiceAssessment> services = new ArrayList<>(availableServices());
        services.set(3, assessment);
        return services;
    }
}