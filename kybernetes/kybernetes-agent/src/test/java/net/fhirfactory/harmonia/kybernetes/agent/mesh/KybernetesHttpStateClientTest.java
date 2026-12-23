/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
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
        HostProcessingGate gate = new HostProcessingGate(identity, Clock.offset(Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(1)),
                Duration.ofSeconds(5), work -> true, work -> true);
        KybernetesHttpStateClient client = client();

        long grantPoll = gate.beginAuthorityPoll();
        assertTrue(gate.applyAuthority(1, 1, 1, ControlState.NONE, true, grantPoll));
        PermissionGrant grant = new PermissionGrant(UUID.randomUUID(), identity, PermissionScope.NORMAL,
                1, 1, NOW.minusSeconds(2), NOW.plusSeconds(3));
        assertTrue(gate.installGrant(grant, 1, grantPoll));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());

        long denialPoll = gate.beginAuthorityPoll();
        AgentStatePollResult result = client.applyState(noGrantState(identity), identity, gate, denialPoll);

        assertEquals(AgentStatePollResult.Status.NO_GRANT, result.status());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertFalse(gate.installGrant(grant, 1, denialPoll));
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001 expired grant fences later positive data at the same authority tuple")
    void expiredGrantCannotBeReinstatedBySameTuple() {
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174211")), 1);
        HostProcessingGate gate = new HostProcessingGate(identity, Clock.offset(Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(3)),
                Duration.ofSeconds(5), work -> true, work -> true);
        KybernetesHttpStateClient client = client(Clock.offset(Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(3)));
        Map<String, Object> expired = noGrantState(identity);
        expired.put("permissionGrant", grant(identity, NOW.minusSeconds(2), NOW.minusSeconds(1)));

        AgentStatePollResult expiredResult = client.applyState(expired, identity, gate, gate.beginAuthorityPoll());

        assertEquals("GRANT_EXPIRED", expiredResult.reasonCode());
        Map<String, Object> stalePositive = noGrantState(identity);
        stalePositive.put("permissionGrant", grant(identity, NOW.minusSeconds(1), NOW.plusSeconds(4)));
        AgentStatePollResult staleResult = client.applyState(stalePositive, identity, gate, gate.beginAuthorityPoll());

        assertEquals("NEGATIVE_DECISION_STALE", staleResult.reasonCode());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());

        Map<String, Object> freshPositive = noGrantState(identity);
        freshPositive.put("permissionGrant", grant(identity, NOW.plusSeconds(1), NOW.plusSeconds(4)));
        AgentStatePollResult freshResult = client.applyState(freshPositive, identity, gate, gate.beginAuthorityPoll());

        assertEquals("GRANT_INSTALLED", freshResult.reasonCode());
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001 rejected candidate fences later positive data at the same authority tuple")
    void rejectedGrantCannotBeReinstatedBySameTuple() {
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174211")), 1);
        HostProcessingGate gate = new HostProcessingGate(identity, Clock.offset(Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(3)),
                Duration.ofSeconds(5), work -> true, work -> true);
        KybernetesHttpStateClient client = client(Clock.offset(Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(3)));
        Map<String, Object> restricted = noGrantState(identity);
        restricted.put("controlEpoch", 2);
        restricted.put("stateEpoch", 2);
        restricted.put("controlState", "HOLD_GLOBAL");
        Map<String, Object> normalGrant = new HashMap<>(grant(identity, NOW.minusSeconds(1), NOW.plusSeconds(4)));
        normalGrant.put("controlEpoch", 2);
        restricted.put("permissionGrant", normalGrant);

        AgentStatePollResult rejected = client.applyState(restricted, identity, gate, gate.beginAuthorityPoll());

        assertEquals("GRANT_REJECTED_HOST_CONTROL_SCOPE_RESTRICTED", rejected.reasonCode());
        Map<String, Object> stalePositive = noGrantState(identity);
        stalePositive.put("controlEpoch", 2);
        stalePositive.put("stateEpoch", 2);
        stalePositive.put("controlState", "HOLD_GLOBAL");
        Map<String, Object> essentialGrant = new HashMap<>(grant(identity, NOW.minusSeconds(1), NOW.plusSeconds(4)));
        essentialGrant.put("controlEpoch", 2);
        essentialGrant.put("scope", "ESSENTIAL");
        essentialGrant.put("essentialDesignated", true);
        stalePositive.put("permissionGrant", essentialGrant);
        AgentStatePollResult stale = client.applyState(stalePositive, identity, gate, gate.beginAuthorityPoll());

        assertEquals("NEGATIVE_DECISION_STALE", stale.reasonCode());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());

        Map<String, Object> freshEssential = noGrantState(identity);
        freshEssential.put("controlEpoch", 2);
        freshEssential.put("stateEpoch", 2);
        freshEssential.put("controlState", "HOLD_GLOBAL");
        Map<String, Object> freshGrant = new HashMap<>(grant(identity, NOW.plusSeconds(1), NOW.plusSeconds(4)));
        freshGrant.put("controlEpoch", 2);
        freshGrant.put("scope", "ESSENTIAL");
        freshGrant.put("essentialDesignated", true);
        freshEssential.put("permissionGrant", freshGrant);
        AgentStatePollResult fresh = client.applyState(freshEssential, identity, gate, gate.beginAuthorityPoll());

        assertEquals("GRANT_INSTALLED", fresh.reasonCode());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted());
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

    @Test
    @DisplayName("KYBERNETES-REGISTRY-0001 a stalled response body is cancelled within the request bound")
    void stalledResponseBodyIsClosedAtDeadline() {
        CountDownLatch released = new CountDownLatch(1);
        AtomicBoolean closed = new AtomicBoolean();
        InputStream stalled = new InputStream() {
            @Override
            public int read() throws IOException {
                try {
                    if (!released.await(5, TimeUnit.SECONDS)) {
                        throw new IOException("test stream did not release");
                    }
                    return -1;
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException("test stream interrupted", interrupted);
                }
            }

            @Override
            public void close() {
                closed.set(true);
                released.countDown();
            }
        };

        IOException timeout = assertThrows(IOException.class,
                () -> KybernetesHttpStateClient.readBounded(stalled, Duration.ofMillis(50)));

        assertEquals("CP_MESH_RESPONSE_BODY_TIMEOUT", timeout.getMessage());
        assertTrue(closed.get(), "timeout must close the transport and release the reader");
    }

    private static KybernetesHttpStateClient client() {
        return client(Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static KybernetesHttpStateClient client(Clock clock) {
        return new KybernetesHttpStateClient(HttpClient.newHttpClient(),
                URI.create("https://central.example"), () -> "passport", new CanonicalJsonCodec(),
                clock, Duration.ofSeconds(2));
    }

    private static Map<String, Object> noGrantState(ComponentIdentity identity) {
        Map<String, Object> response = new HashMap<>();
        response.put("sourceCentralId", "central-a");
        response.put("targetRevision", 1);
        response.put("targetId", "target-1");
        response.put("readiness", SystemReadiness.OPERATIONAL.name());
        response.put("operationalStatus", OperationalStatus.OPERATIONAL.name());
        response.put("controlState", ControlState.NONE.name());
        response.put("controlEpoch", 1);
        response.put("stateEpoch", 1);
        response.put("currentStateAuthoritative", true);
        response.put("readAt", NOW.minusSeconds(1).toString());
        response.put("validUntil", NOW.plusSeconds(5).toString());
        response.put("requirements", List.of());
        response.put("essentialServices", List.of());
        response.put("participantIncarnation", identity.incarnation());
        response.put("permissionGrant", null);
        response.put("recoveryVerified", false);
        return response;
    }

    private static Map<String, Object> grant(ComponentIdentity identity, Instant issuedAt, Instant validUntil) {
        return Map.ofEntries(Map.entry("grantId", UUID.randomUUID().toString()),
                Map.entry("solutionName", identity.reference().solutionName()),
                Map.entry("componentConcept", identity.reference().concept().getCanonicalNameWithVersion()),
                Map.entry("instanceId", identity.reference().id().toString()),
                Map.entry("incarnation", identity.incarnation()), Map.entry("scope", "NORMAL"),
                Map.entry("targetRevision", 1), Map.entry("controlEpoch", 1),
                Map.entry("issuedAt", issuedAt.toString()), Map.entry("validUntil", validUntil.toString()),
                Map.entry("essentialDesignated", false));
    }
}