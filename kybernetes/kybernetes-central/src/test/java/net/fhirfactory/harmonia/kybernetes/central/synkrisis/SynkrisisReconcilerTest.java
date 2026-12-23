/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.synkrisis;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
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
import net.fhirfactory.harmonia.kybernetes.api.domain.SynkrisisAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Controlled component tests for Synkrisis readiness and evidence qualification. */
class SynkrisisReconcilerTest {
    private static final Instant NOW = Instant.parse("2026-12-13T00:00:00Z");
    private final SynkrisisReconciler reconciler = new SynkrisisReconciler("Harmonia");
    private final OperationalTargetState target = new OperationalTargetState("harmonia", List.of(
            new ComponentRequirement("gateway", "admission", 1, Set.of()),
            new ComponentRequirement("intermediary-ergon", "process", 1, Set.of("gateway"))));

    @Test
    @DisplayName("KYBERNETES-RECONCILE-0001 missing required Ergon prevents OPERATIONAL")
    void missingRequiredErgonPreventsOperationalReadiness() {
        CurrentStateSnapshot current = snapshot(List.of(observation("gateway", "admission", 1)));

        SynkrisisAssessment result = reconciler.reconcile(1L, target, current, ControlState.NONE, false, NOW);

        assertEquals(SystemReadiness.NOT_OPERATIONAL, result.readiness());
        assertEquals(RequirementOutcome.MISSING, result.requirements().get(1).outcome());
    }

    @Test
    @DisplayName("KYBERNETES-RECONCILE-0002 restored required capability permits reassessment")
    void restoredErgonRestoresReadinessOnReassessment() {
        CurrentStateSnapshot current = snapshot(List.of(observation("gateway", "admission", 1),
                observation("intermediary-ergon", "process", 2)));

        SynkrisisAssessment result = reconciler.reconcile(1L, target, current, ControlState.NONE, false, NOW);

        assertEquals(SystemReadiness.OPERATIONAL, result.readiness());
    }

    @Test
    @DisplayName("KYBERNETES-RECONCILE-0003 stale observations remain UNVERIFIED")
    void staleObservationCannotEstablishReadiness() {
        ComponentObservation stale = new ComponentObservation(identity("gateway", 1), "gateway",
                Set.of("admission"), Availability.AVAILABLE, EvidenceQuality.VERIFIED,
                NOW.minusSeconds(20), NOW.minusSeconds(10));

        SynkrisisAssessment result = reconciler.reconcile(1L, target,
                snapshot(List.of(stale, observation("intermediary-ergon", "process", 2))),
                ControlState.NONE, false, NOW);

        assertEquals(SystemReadiness.INDETERMINATE, result.readiness());
        assertEquals(RequirementOutcome.UNVERIFIED, result.requirements().get(0).outcome());
    }

    @Test
    @DisplayName("KYBERNETES-RECONCILE-0001.01 out-of-scope instance cannot satisfy a declared capability")
    void outOfScopeSameNamedInstanceCannotSatisfyTarget() {
        ComponentObservation outOfScopeErgon = observation("OtherSolution", "intermediary-ergon",
                "intermediary-ergon", "process", 1);

        SynkrisisAssessment result = reconciler.reconcile(1L, target,
                snapshot(List.of(observation("gateway", "admission", 1), outOfScopeErgon)),
                ControlState.NONE, false, NOW);

        assertEquals(RequirementOutcome.MISSING, result.requirements().get(1).outcome());
        assertEquals(SystemReadiness.NOT_OPERATIONAL, result.readiness());
    }

    @Test
    @DisplayName("KYBERNETES-RECONCILE-0001.02 observation identity cannot claim another registered component")
    void mismatchedComponentIdCannotSatisfyTarget() {
        ComponentObservation misidentifiedGateway = observation("Harmonia", "gateway", "other-component",
                "admission", 1);

        SynkrisisAssessment result = reconciler.reconcile(1L, target,
                snapshot(List.of(misidentifiedGateway, observation("intermediary-ergon", "process", 2))),
                ControlState.NONE, false, NOW);

        assertEquals(RequirementOutcome.MISSING, result.requirements().get(0).outcome());
        assertEquals(SystemReadiness.NOT_OPERATIONAL, result.readiness());
    }

    @Test
    @DisplayName("KYBERNETES-STATUS-0002 control hold remains separate from readiness")
    void controlHoldDoesNotRewriteReconciledReadiness() {
        SynkrisisAssessment result = reconciler.reconcile(1L, target,
                snapshot(List.of(observation("gateway", "admission", 1),
                        observation("intermediary-ergon", "process", 2))),
                ControlState.HOLD_GLOBAL, false, NOW);

        assertEquals(SystemReadiness.OPERATIONAL, result.readiness());
        assertEquals(ControlState.HOLD_GLOBAL, result.controlState());
    }

    private static CurrentStateSnapshot snapshot(List<ComponentObservation> observations) {
        return new CurrentStateSnapshot(2, NOW.minusSeconds(1), NOW.plusSeconds(5), true, observations);
    }

    private static ComponentObservation observation(String id, String capability, int unique) {
        return observation("Harmonia", id, id, capability, unique);
    }

    private static ComponentObservation observation(String solutionName, String topicName, String componentId,
                                                    String capability, int unique) {
        Topic topic = Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=" + topicName);
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference(solutionName,
                topic, UUID.nameUUIDFromBytes((solutionName + topicName + unique)
                .getBytes(java.nio.charset.StandardCharsets.UTF_8))), unique);
        return new ComponentObservation(identity, componentId, Set.of(capability), Availability.AVAILABLE,
                EvidenceQuality.VERIFIED, NOW.minusSeconds(1), NOW.plusSeconds(5));
    }

    private static ComponentIdentity identity(String id, int unique) {
        Topic topic = Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=" + id);
        return new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia", topic,
                UUID.nameUUIDFromBytes(id.getBytes(java.nio.charset.StandardCharsets.UTF_8))), unique);
    }
}