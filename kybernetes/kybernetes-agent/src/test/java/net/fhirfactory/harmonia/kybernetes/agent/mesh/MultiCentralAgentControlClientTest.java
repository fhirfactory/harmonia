/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.Test;

/** Active Central retries preserve explicit unresolved outcomes and use independently configured clients. */
class MultiCentralAgentControlClientTest {
    @Test
    void unresolvedWriteRetriesTheSecondCentralAndUsesItsConfirmedOutcome() throws Exception {
        FakeClient first = new FakeClient(new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED,
                "REMOTE_OUTCOME_UNRESOLVED"), false);
        FakeClient second = new FakeClient(new AgentUpdateResponse(AgentUpdateResponse.Status.ACCEPTED, "ACCEPTED"),
                false);
        MultiCentralAgentControlClient client = new MultiCentralAgentControlClient(List.of(first, second));

        AgentUpdateResponse response = client.heartbeat(identity());

        assertEquals(AgentUpdateResponse.Status.ACCEPTED, response.status());
        assertEquals(1, first.heartbeatCalls);
        assertEquals(1, second.heartbeatCalls);
    }

    @Test
    void explicitUnresolvedOutcomeSurvivesTransportFailureOfOtherCentral() throws Exception {
        FakeClient first = new FakeClient(new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED,
                "REMOTE_OUTCOME_UNRESOLVED"), false);
        FakeClient second = new FakeClient(null, true);
        MultiCentralAgentControlClient client = new MultiCentralAgentControlClient(List.of(first, second));

        AgentUpdateResponse response = client.heartbeat(identity());

        assertEquals(AgentUpdateResponse.Status.UNRESOLVED, response.status());
    }

    @Test
    void fewerThanTwoCentralClientsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new MultiCentralAgentControlClient(List.of(new FakeClient(
                        new AgentUpdateResponse(AgentUpdateResponse.Status.ACCEPTED, "ACCEPTED"), false))));
    }

    @Test
    void serverErrorReasonCodeRemainsUnresolvedAndBounded() {
        byte[] body = "{\"error\":\"AUTHORITATIVE_STATE_UNAVAILABLE\"}"
                .getBytes(StandardCharsets.UTF_8);

        KybernetesHttpStateClient client = new KybernetesHttpStateClient(HttpClient.newHttpClient(),
                URI.create("https://localhost"), () -> "test-passport", new CanonicalJsonCodec(),
                Clock.systemUTC(), Duration.ofSeconds(1));
        AgentUpdateResponse response = client.update(new KybernetesHttpStateClient.HttpReply(503, body));

        assertEquals(AgentUpdateResponse.Status.UNRESOLVED, response.status());
        assertEquals("AUTHORITATIVE_STATE_UNAVAILABLE", response.reasonCode());
    }

    @Test
    void malformedServerErrorDoesNotExposeUntrustedReasonText() {
        byte[] body = "{\"error\":\"credential-value\"}".getBytes(StandardCharsets.UTF_8);
        KybernetesHttpStateClient client = new KybernetesHttpStateClient(HttpClient.newHttpClient(),
                URI.create("https://localhost"), () -> "test-passport", new CanonicalJsonCodec(),
                Clock.systemUTC(), Duration.ofSeconds(1));

        AgentUpdateResponse response = client.update(new KybernetesHttpStateClient.HttpReply(503, body));

        assertEquals(AgentUpdateResponse.Status.UNRESOLVED, response.status());
        assertEquals("REMOTE_OUTCOME_UNRESOLVED", response.reasonCode());
    }

    private static ComponentIdentity identity() {
        return new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Echo"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174987")), 1);
    }

    private static final class FakeClient implements AgentControlClient {
        private final AgentUpdateResponse heartbeat;
        private final boolean unavailable;
        private int heartbeatCalls;

        private FakeClient(AgentUpdateResponse heartbeat, boolean unavailable) {
            this.heartbeat = heartbeat;
            this.unavailable = unavailable;
        }

        @Override
        public AgentRegistrationResponse register(UUID operationId,
                                                  SoftwareComponentInstanceReference reference, String componentId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public AgentUpdateResponse heartbeat(ComponentIdentity identity) throws IOException {
            heartbeatCalls++;
            if (unavailable) {
                throw new IOException("transport unavailable");
            }
            return heartbeat;
        }

        @Override
        public AgentUpdateResponse observe(ComponentIdentity identity, ComponentObservation observation) {
            throw new UnsupportedOperationException();
        }

        @Override
        public AgentRegistrationResponse deregister(UUID operationId, ComponentIdentity identity, String componentId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public AgentStatePollResult pollAndApply(ComponentIdentity identity, HostProcessingGate gate) {
            throw new UnsupportedOperationException();
        }
    }
}