/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentStatePollResult;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesHttpStateClient;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentRequirement;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetAuthoritySnapshot;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconciler;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves the Central HTTP state document survives canonical encoding and the production Agent decoder. */
class KybernetesHttpStateContractTest {
    private static final Instant NOW = Instant.parse("2026-12-15T08:00:00Z");
    private static final CanonicalJsonCodec CODEC = new CanonicalJsonCodec();

    @Test
    @DisplayName("KYBERNETES-MESH-0001 HTTP producer document is accepted by the Agent state decoder")
    void centralStateDocumentRoundTripsIntoTheAgentGrantGate() throws Exception {
        ComponentIdentity identity = identity();
        StateCacheSnapshot snapshot = snapshot(identity);
        PermissionGrant grant = new PermissionGrant(UUID.randomUUID(), identity, PermissionScope.NORMAL,
                7, 12, NOW.minusSeconds(1), NOW.plusSeconds(4));

        Map<String, Object> response = KybernetesHttpSupport.agentStateDocument(snapshot, "central-a", identity,
                grant, true);
        assertEquals(16, response.size(), "the current producer contract has 16 distinct fields");
        Map<String, Object> decoded = decode(CODEC.encode(response));
        HostProcessingGate gate = new HostProcessingGate(identity, Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(5), work -> true, work -> true);

        AgentStatePollResult result = applyState(new KybernetesHttpStateClient(HttpClient.newHttpClient(),
                URI.create("https://central.example"), () -> "passport", CODEC,
                Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(2)), decoded, identity, gate);

        assertEquals(AgentStatePollResult.Status.GRANT_INSTALLED, result.status(), result.reasonCode());
        assertTrue(result.recoveryVerified());
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-MESH-0001 HTTP no-grant response preserves recovery evidence")
    void noGrantResponseCarriesRecoveryEvidenceWithoutInstallingPermission() throws Exception {
        ComponentIdentity identity = identity();
        HostProcessingGate gate = gate(identity);
        KybernetesHttpStateClient client = client();
        Map<String, Object> response = decode(CODEC.encode(KybernetesHttpSupport.agentStateDocument(
                snapshot(identity), "central-a", identity, null, true)));

        AgentStatePollResult result = applyState(client, response, identity, gate);

        assertEquals(AgentStatePollResult.Status.NO_GRANT, result.status());
        assertTrue(result.recoveryVerified());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-MESH-0001 HTTP essential scope remains distinct from normal scope")
    void essentialGrantAllowsOnlyEssentialWork() throws Exception {
        ComponentIdentity identity = identity();
        PermissionGrant grant = new PermissionGrant(UUID.randomUUID(), identity, PermissionScope.ESSENTIAL,
                7, 12, NOW.minusSeconds(1), NOW.plusSeconds(4), true);
        Map<String, Object> response = decode(CODEC.encode(KybernetesHttpSupport.agentStateDocument(
                snapshot(identity), "central-a", identity, grant, false)));
        HostProcessingGate gate = gate(identity);

        AgentStatePollResult result = applyState(client(), response, identity, gate);

        assertEquals(AgentStatePollResult.Status.GRANT_INSTALLED, result.status(), result.reasonCode());
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-MESH-0001 malformed status and essential-service rows fail closed")
    void malformedStatusAndServiceRowsAreRejected() throws Exception {
        ComponentIdentity identity = identity();
        Map<String, Object> malformedStatus = new java.util.LinkedHashMap<>(KybernetesHttpSupport.agentStateDocument(
                snapshot(identity), "central-a", identity, null, false));
        malformedStatus.put("operationalStatus", "UNRECOGNIZED");
        assertThrows(IllegalArgumentException.class, () -> applyState(client(),
                decode(CODEC.encode(malformedStatus)), identity, gate(identity)));

        Map<String, Object> malformedService = new java.util.LinkedHashMap<>(
                KybernetesHttpSupport.agentStateDocument(snapshot(identity), "central-a", identity, null, false));
        malformedService.put("essentialServices", List.of(Map.of("serviceId", "kybernetes", "unexpected", true)));
        assertThrows(IllegalArgumentException.class, () -> applyState(client(),
                decode(CODEC.encode(malformedService)), identity, gate(identity)));
    }

    /** Invokes the package-scoped production decoder without widening its runtime API for a cross-module contract test. */
    private static AgentStatePollResult applyState(KybernetesHttpStateClient client, Map<String, Object> response,
                                                   ComponentIdentity identity, HostProcessingGate gate)
            throws ReflectiveOperationException {
        Method decoder = KybernetesHttpStateClient.class.getDeclaredMethod("applyState", Map.class,
                ComponentIdentity.class, HostProcessingGate.class, long.class);
        decoder.setAccessible(true);
        try {
            return (AgentStatePollResult) decoder.invoke(client, response, identity, gate,
                    gate.beginAuthorityPoll());
        } catch (InvocationTargetException failure) {
            if (failure.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (failure.getCause() instanceof Error error) {
                throw error;
            }
            throw failure;
        }
    }

    private static KybernetesHttpStateClient client() {
        return new KybernetesHttpStateClient(HttpClient.newHttpClient(), URI.create("https://central.example"),
                () -> "passport", CODEC, Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(2));
    }

    private static HostProcessingGate gate(ComponentIdentity identity) {
        return new HostProcessingGate(identity, Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(5),
                work -> true, work -> true);
    }

    /** Decodes exactly the bytes produced by the Central's canonical JSON codec. */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> decode(byte[] bytes) {
        return (Map<String, Object>) CODEC.decodeCanonical(bytes);
    }

    private static StateCacheSnapshot snapshot(ComponentIdentity identity) {
        OperationalTargetState target = new OperationalTargetState("target-1", List.of(
                new ComponentRequirement("control-function", "control-agent", "process", 1, Set.of())));
        ComponentObservation observation = new ComponentObservation(identity, "control-agent", Set.of("process"),
                Availability.AVAILABLE, EvidenceQuality.VERIFIED, NOW.minusSeconds(1), NOW.plusSeconds(9));
        CurrentStateSnapshot current = new CurrentStateSnapshot(9, NOW, NOW.plusSeconds(10), true,
                List.of(observation));
        TargetAuthoritySnapshot authority = new TargetAuthoritySnapshot(7L, target, ControlState.NONE, 12,
                NOW, NOW.plusSeconds(10));
        ControlPlaneStateSnapshot source = new ControlPlaneStateSnapshot(authority, current, NOW);
        var assessment = new SynkrisisReconciler().reconcile(7L, target, current, ControlState.NONE, false, NOW);
        List<ServiceAssessment> services = List.of(new ServiceAssessment("kybernetes", ServiceCondition.AVAILABLE,
                1, 1, true, NOW.minusSeconds(1), NOW.plusSeconds(5), Set.of("central-a"), "QUALIFIED"));
        return new StateCacheSnapshot(source, assessment, NOW, false, services, OperationalStatus.OPERATIONAL);
    }

    private static ComponentIdentity identity() {
        Topic topic = Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=control-agent");
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia", topic,
                UUID.fromString("123e4567-e89b-42d3-a456-426614174211"));
        return new ComponentIdentity(reference, 3);
    }
}