/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentControlClient;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentRegistrationResponse;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentStatePollResult;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentUpdateResponse;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Verifies that Central reachability loss is distinct from authoritative SYSTEM_HALT. */
class KybernetesAgentCentralLossTest {
    private static final Instant START = Instant.parse("2026-12-13T08:00:00Z");
    private static final Set<String> CENTRAL_IDS = Set.of("central-a", "central-b");

    @Test
    @DisplayName("KYBERNETES-HALT-0002.01 Central loss expires permission without declaring SYSTEM_HALT")
    void centralLossDoesNotDeclareSystemHaltAndGrantExpiresAtItsBound() throws Exception {
        MutableClock clock = new MutableClock(START);
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174102"));
        FakeControlClient client = new FakeControlClient(reference, clock);
        KybernetesAgent agent = new KybernetesAgent(reference, "intermediary-ergon", client,
                () -> new AgentHealthProvider.LocalComponentStatus(Availability.AVAILABLE,
                        Set.of("process", "admission", "durability")),
                identity -> new HostProcessingGate(identity, clock, Duration.ofSeconds(5),
                        work -> true, work -> true),
                consumer -> {
                    return new AgentStateChangeChannel() {
                        @Override
                        public void setControlDirectiveHandler(
                                java.util.function.Consumer<net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective> handler) {
                            java.util.Objects.requireNonNull(handler, "handler");
                        }

                        @Override
                        public void start() {
                        }

                        @Override
                        public void close() {
                        }
                    };
                }, clock, CENTRAL_IDS, Duration.ofMillis(600),
                Duration.ofHours(1), Duration.ofHours(1), Duration.ofSeconds(2), Duration.ofHours(1));
        try {
            agent.start();
            assertTrue(agent.admit(ProcessingWorkClass.NORMAL).permitted());
            assertFalse(client.gate.get().isLocallyHalted());

            clock.advance(Duration.ofSeconds(5));
            assertFalse(agent.admit(ProcessingWorkClass.NORMAL).permitted());
            assertFalse(client.gate.get().isLocallyHalted());
        } finally {
            agent.close();
        }
    }

    private static final class FakeControlClient implements AgentControlClient {
        private final SoftwareComponentInstanceReference reference;
        private final MutableClock clock;
        private final AtomicReference<HostProcessingGate> gate = new AtomicReference<>();

        private FakeControlClient(SoftwareComponentInstanceReference reference, MutableClock clock) {
            this.reference = reference;
            this.clock = clock;
        }

        @Override
        public AgentRegistrationResponse register(UUID operationId,
                                                  SoftwareComponentInstanceReference requested,
                                                  String componentId) {
            return new AgentRegistrationResponse(AgentRegistrationResponse.Status.ACCEPTED,
                    new ComponentIdentity(reference, 1), "REGISTERED");
        }

        @Override
        public AgentUpdateResponse heartbeat(ComponentIdentity identity) {
            return new AgentUpdateResponse(AgentUpdateResponse.Status.ACCEPTED, "HEARTBEAT_RENEWED");
        }

        @Override
        public AgentUpdateResponse observe(ComponentIdentity identity, ComponentObservation observation) {
            return new AgentUpdateResponse(AgentUpdateResponse.Status.ACCEPTED, "OBSERVATION_STORED");
        }

        @Override
        public AgentRegistrationResponse deregister(UUID operationId, ComponentIdentity identity,
                                                    String componentId) {
            return new AgentRegistrationResponse(AgentRegistrationResponse.Status.ACCEPTED,
                    identity, "DEREGISTERED");
        }

        @Override
        public AgentStatePollResult pollAndApply(ComponentIdentity identity, HostProcessingGate hostGate) {
            gate.set(hostGate);
            hostGate.applyAuthority(1, 1, ControlState.NONE, true);
            boolean installed = hostGate.installGrant(new PermissionGrant(UUID.randomUUID(), identity,
                    PermissionScope.NORMAL, 1, 1, clock.instant(), clock.instant().plusSeconds(5)));
            return new AgentStatePollResult(installed ? AgentStatePollResult.Status.GRANT_INSTALLED
                    : AgentStatePollResult.Status.UNVERIFIED, installed ? "GRANT_INSTALLED" : "GRANT_REJECTED",
                    "central-a", ControlState.NONE, SystemReadiness.OPERATIONAL,
                    1, true, false, clock.instant().plusSeconds(5));
        }
    }

    private static final class MutableClock extends Clock {
        private final AtomicReference<Instant> current;

        private MutableClock(Instant initial) {
            current = new AtomicReference<>(initial);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current.get();
        }

        private void advance(Duration interval) {
            current.updateAndGet(value -> value.plus(interval));
        }
    }
}