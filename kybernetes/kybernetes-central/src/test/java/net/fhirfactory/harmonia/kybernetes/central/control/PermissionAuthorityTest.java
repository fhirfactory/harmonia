/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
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
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetAuthoritySnapshot;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconciler;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Controlled permission decisions for startup admission, complete readiness and global hold. */
class PermissionAuthorityTest {
    private static final Instant NOW = Instant.parse("2026-12-13T08:00:00Z");
    private final PermissionAuthority authority = new PermissionAuthority(
            Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(3));

    @Test
    @DisplayName("KYBERNETES-INGRESS-0001 STARTING grant requires admission and durability obligations")
    void startupIngressGetsOnlyNarrowGrantWhenBothObligationsAreSatisfied() {
        OperationalTargetState target = target(false);
        ComponentIdentity gateway = identity("gateway", 1);
        StateCacheSnapshot completeIngress = snapshot(target, ControlState.NONE, true,
                List.of(observation(gateway, "gateway", Set.of("admission", "durability"))));

        var grant = authority.issue(completeIngress, gateway, false).orElseThrow();

        assertEquals(PermissionScope.INGRESS_ONLY, grant.scope());
        assertEquals(7L, grant.targetRevision());
        assertEquals(NOW.plusSeconds(3), grant.validUntil());
        StateCacheSnapshot startupWithIncompleteServiceEvidence = snapshot(target, ControlState.NONE, true,
                List.of(observation(gateway, "gateway", Set.of("admission", "durability"))),
                completeIngress.serviceAssessments().subList(0, 3));
        var boundedIngress = authority.issue(startupWithIncompleteServiceEvidence, gateway, false).orElseThrow();
        assertEquals(PermissionScope.INGRESS_ONLY, boundedIngress.scope());
        assertEquals(NOW.plusSeconds(3), boundedIngress.validUntil());

        StateCacheSnapshot noDurability = snapshot(target, ControlState.NONE, true,
                List.of(observation(gateway, "gateway", Set.of("admission"))));
        assertTrue(authority.issue(noDurability, gateway, false).isEmpty());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001 full target readiness permits normal work")
    void normalGrantRequiresCompleteTargetReadiness() {
        OperationalTargetState target = target(true);
        ComponentIdentity gateway = identity("gateway", 2);
        ComponentIdentity ergon = identity("intermediary-ergon", 3);
        StateCacheSnapshot complete = snapshot(target, ControlState.NONE, false, List.of(
                observation(gateway, "gateway", Set.of("admission", "durability")),
                observation(ergon, "intermediary-ergon", Set.of("process"))));

        assertEquals(PermissionScope.NORMAL, authority.issue(complete, gateway, false).orElseThrow().scope());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001 target match without essential service evidence grants nothing")
    void targetMatchAloneCannotGrantNormalWork() {
        ComponentIdentity gateway = identity("gateway", 7);
        StateCacheSnapshot completeTarget = snapshot(target(true), ControlState.NONE, false, List.of(
                observation(gateway, "gateway", Set.of("admission", "durability")),
                observation(identity("intermediary-ergon", 8), "intermediary-ergon", Set.of("process"))));
        StateCacheSnapshot missingServices = new StateCacheSnapshot(completeTarget.source(),
                completeTarget.assessment(), NOW, false);

        assertTrue(authority.issue(missingServices, gateway, false).isEmpty());
    }

    @Test
    @DisplayName("KYBERNETES-CONTROL-0001 global hold narrows grants to declared essential work")
    void globalHoldAllowsOnlyDeclaredEssentialCapability() {
        OperationalTargetState target = target(true);
        target = new OperationalTargetState(target.targetId(), java.util.stream.Stream.concat(
                target.requirements().stream(), java.util.stream.Stream.of(
                        new ComponentRequirement("essential-function", "essential-worker", "essential", 1, Set.of())))
                .toList());
        ComponentIdentity essential = identity("essential-worker", 4);
        StateCacheSnapshot held = snapshot(target, ControlState.HOLD_GLOBAL, false, List.of(
                observation(identity("gateway", 5), "gateway", Set.of("admission", "durability")),
                observation(identity("intermediary-ergon", 6), "intermediary-ergon", Set.of("process")),
                observation(essential, "essential-worker", Set.of("essential"))));

        assertEquals(PermissionScope.ESSENTIAL, authority.issue(held, essential, false).orElseThrow().scope());
        assertTrue(authority.issue(held, essential, false).orElseThrow().essentialDesignated());
        assertTrue(authority.issue(held, identity("gateway", 5), false).isEmpty(),
                "ordinary participants are withheld");

        // DR-8.2: a durable SYSTEM_HALT narrows grants in exactly the same way; nothing else is granted.
        StateCacheSnapshot halted = snapshot(target, ControlState.SYSTEM_HALT, false, List.of(
                observation(identity("gateway", 5), "gateway", Set.of("admission", "durability")),
                observation(identity("intermediary-ergon", 6), "intermediary-ergon", Set.of("process")),
                observation(essential, "essential-worker", Set.of("essential"))));
        assertEquals(PermissionScope.ESSENTIAL, authority.issue(halted, essential, false).orElseThrow().scope());
        assertTrue(authority.issue(halted, identity("gateway", 5), false).isEmpty());
        assertTrue(authority.issue(halted, identity("intermediary-ergon", 6), false).isEmpty());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002 independent halt restricts grants and bounds their lease by service evidence")
    void independentHaltAllowsOnlyDeclaredEssentialWorkAndClampsExpiry() {
        OperationalTargetState target = target(true);
        target = new OperationalTargetState(target.targetId(), java.util.stream.Stream.concat(
                target.requirements().stream(), java.util.stream.Stream.of(
                        new ComponentRequirement("essential-function", "essential-worker", "essential", 1, Set.of())))
                .toList());
        ComponentIdentity essential = identity("essential-worker", 9);
        StateCacheSnapshot healthy = snapshot(target, ControlState.NONE, false, List.of(
                observation(identity("gateway", 10), "gateway", Set.of("admission", "durability")),
                observation(identity("intermediary-ergon", 11), "intermediary-ergon", Set.of("process")),
                observation(essential, "essential-worker", Set.of("essential"))));
        PermissionAuthority longLeaseAuthority = new PermissionAuthority(Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(30));

        var grant = longLeaseAuthority.issue(healthy, essential, true).orElseThrow();

        assertEquals(PermissionScope.ESSENTIAL, grant.scope());
        assertEquals(NOW.plusSeconds(5), grant.validUntil());
        assertTrue(longLeaseAuthority.issue(healthy, identity("gateway", 10), true).isEmpty());
    }

    private static StateCacheSnapshot snapshot(OperationalTargetState target, ControlState control,
                                               boolean startup, List<ComponentObservation> observations) {
        return snapshot(target, control, startup, observations, List.of(
                service("echo-sync", 2, 2), service("echo-async", 2, 2),
                service("echo-persistence", 1, 1), service("kybernetes", 2, 2),
                service(EssentialServiceAssessor.AUDIT_CAPTURE, 1, 1)));
    }

    private static StateCacheSnapshot snapshot(OperationalTargetState target, ControlState control,
                                               boolean startup, List<ComponentObservation> observations,
                                               List<ServiceAssessment> services) {
        CurrentStateSnapshot current = new CurrentStateSnapshot(9, NOW, NOW.plusSeconds(10), true, observations);
        TargetAuthoritySnapshot targetAuthority = new TargetAuthoritySnapshot(7L, target, control, 12,
                NOW, NOW.plusSeconds(10));
        ControlPlaneStateSnapshot source = new ControlPlaneStateSnapshot(targetAuthority, current, NOW);
        var assessment = new SynkrisisReconciler().reconcile(7L, target, current, control, startup, NOW);
        var operationalStatus = new EssentialServiceAssessor().overallStatus(assessment, services, NOW);
        return new StateCacheSnapshot(source, assessment, NOW, startup, services, operationalStatus);
    }

    private static ServiceAssessment service(String serviceId, int functionalMembers, int expectedMembers) {
        ServiceCondition condition = functionalMembers == expectedMembers ? ServiceCondition.AVAILABLE
                : functionalMembers == 0 ? ServiceCondition.UNAVAILABLE : ServiceCondition.DEGRADED;
        return new ServiceAssessment(serviceId, condition, functionalMembers, expectedMembers,
                true, NOW.minusSeconds(1), NOW.plusSeconds(5), Set.of("central-a", "central-b"), "QUALIFIED");
    }

    private static OperationalTargetState target(boolean requireErgon) {
        List<ComponentRequirement> requirements = new java.util.ArrayList<>(List.of(
                new ComponentRequirement("gateway-admission", "gateway", "admission", 1, Set.of()),
                new ComponentRequirement("gateway-durability", "gateway", "durability", 1,
                        Set.of("gateway-admission"))));
        if (requireErgon) {
            requirements.add(new ComponentRequirement("intermediary-process", "intermediary-ergon", "process", 1,
                    Set.of("gateway-durability")));
        } else {
            requirements.add(new ComponentRequirement("intermediary-process", "intermediary-ergon", "process", 1,
                    Set.of("gateway-durability")));
        }
        return new OperationalTargetState("harmonia", requirements);
    }

    private static ComponentObservation observation(ComponentIdentity identity, String componentId,
                                                    Set<String> capabilities) {
        return new ComponentObservation(identity, componentId, capabilities, Availability.AVAILABLE,
                EvidenceQuality.VERIFIED, NOW.minusSeconds(1), NOW.plusSeconds(9));
    }

    private static ComponentIdentity identity(String componentId, int id) {
        Topic topic = Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=" + componentId);
        return new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia", topic,
                UUID.nameUUIDFromBytes(componentId.getBytes(java.nio.charset.StandardCharsets.UTF_8))), id);
    }
}