/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Exercises the production HTTP state response parser against host permission withdrawal. */
class KybernetesHttpStateClientTest {
    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001.01 HTTP NO_GRANT withdraws an installed same-epoch grant")
    void noGrantResponseImmediatelyWithdrawsPermission() {
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174211")), 1);
        HostProcessingGate gate = new HostProcessingGate(identity, Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(5), work -> true, work -> true);
        KybernetesHttpStateClient client = client();

        long grantPoll = gate.beginAuthorityPoll();
        assertTrue(gate.applyAuthority(1, 1, 1, ControlState.NONE, true, grantPoll));
        PermissionGrant grant = new PermissionGrant(UUID.randomUUID(), identity, PermissionScope.NORMAL,
                1, 1, NOW, NOW.plusSeconds(5));
        assertTrue(gate.installGrant(grant, 1, grantPoll));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());

        long denialPoll = gate.beginAuthorityPoll();
        AgentStatePollResult result = client.applyState(noGrantState(identity), identity, gate, denialPoll);

        assertEquals(AgentStatePollResult.Status.NO_GRANT, result.status());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertFalse(gate.installGrant(grant, 1, denialPoll));
    }

    @Test
    @DisplayName("KYBERNETES-REGISTRY-0001 HTTP 409 preserves expired-registration reason")
    void registrationExpiryReasonIsPreservedForReRegistration() {
        CanonicalJsonCodec codec = new CanonicalJsonCodec();
        KybernetesHttpStateClient client = client();

        AgentUpdateResponse result = client.update(new KybernetesHttpStateClient.HttpReply(409,
                codec.encode(Map.of("reasonCode", "REGISTRATION_NOT_CURRENT"))));

        assertEquals(AgentUpdateResponse.Status.REJECTED, result.status());
        assertEquals("REGISTRATION_NOT_CURRENT", result.reasonCode());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 HTTP 202 is accepted for typed service evidence")
    void acceptedServiceObservationResponseIsRecognized() {
        CanonicalJsonCodec codec = new CanonicalJsonCodec();
        KybernetesHttpStateClient client = client();

        AgentUpdateResponse result = client.update(new KybernetesHttpStateClient.HttpReply(202,
                codec.encode(Map.of("status", "ACCEPTED", "reasonCode", "SERVICE_OBSERVATION_ACCEPTED"))));

        assertEquals(AgentUpdateResponse.Status.ACCEPTED, result.status());
        assertEquals("SERVICE_OBSERVATION_ACCEPTED", result.reasonCode());
    }

    private static KybernetesHttpStateClient client() {
        return new KybernetesHttpStateClient(HttpClient.newHttpClient(),
                URI.create("https://central.example"), () -> "passport", new CanonicalJsonCodec(),
                Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(2));
    }

    private static Map<String, Object> noGrantState(ComponentIdentity identity) {
        Map<String, Object> response = new HashMap<>();
        response.put("sourceCentralId", "central-a");
        response.put("targetRevision", 1);
        response.put("targetId", "target-1");
        response.put("readiness", SystemReadiness.OPERATIONAL.name());
        response.put("controlState", ControlState.NONE.name());
        response.put("controlEpoch", 1);
        response.put("stateEpoch", 1);
        response.put("currentStateAuthoritative", true);
        response.put("readAt", NOW.minusSeconds(1).toString());
        response.put("validUntil", NOW.plusSeconds(5).toString());
        response.put("requirements", List.of());
        response.put("participantIncarnation", identity.incarnation());
        response.put("permissionGrant", null);
        response.put("recoveryVerified", false);
        return response;
    }
}