/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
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
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Controlled Agent lifecycle check for registration, gate enforcement, polling and shutdown. */
class KybernetesAgentTest {
    private static final Instant NOW = Instant.parse("2026-12-13T08:00:00Z");

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    @DisplayName("KYBERNETES-BOOT-0001 Agent registers, polls and enforces the local grant")
    void agentLifecycleUsesCentralIdentityAndHostGate() throws Exception {
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174101"));
        FakeControlClient controlClient = new FakeControlClient(reference);
        AtomicReference<Consumer<StateChangeNotice>> noticeConsumer = new AtomicReference<>();
        KybernetesAgent agent = new KybernetesAgent(reference, "intermediary-ergon", controlClient,
                () -> new AgentHealthProvider.LocalComponentStatus(Availability.AVAILABLE,
                        Set.of("process", "admission", "durability")),
                identity -> new HostProcessingGate(identity, Clock.fixed(NOW, ZoneOffset.UTC),
                        Duration.ofSeconds(5), work -> true, work -> true),
                consumer -> {
                    noticeConsumer.set(consumer);
                    return new AgentStateChangeChannel() {
                        @Override
                        public void setControlDirectiveHandler(
                                java.util.function.Consumer<net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective> handler) {
                            Objects.requireNonNull(handler, "handler");
                        }

                        @Override
                        public void start() {
                        }

                        @Override
                        public void close() {
                        }
                    };
                },
                Clock.fixed(NOW, ZoneOffset.UTC), Set.of("central-primary", "central-secondary"),
                Duration.ofMinutes(1), Duration.ofHours(1), Duration.ofHours(1),
                Duration.ofSeconds(2), Duration.ofHours(1));
        try {
            agent.start();

            assertEquals(1L, agent.identity().orElseThrow().incarnation());
            assertTrue(agent.admit(ProcessingWorkClass.NORMAL).permitted());
            noticeConsumer.get().accept(new StateChangeNotice(UUID.randomUUID(), "central-primary", 1L,
                    2, 1, NOW, "STATE_CHANGED"));
            assertTrue(controlClient.secondPoll.await(2, TimeUnit.SECONDS));
            assertEquals(2, controlClient.polls.get());
            assertEquals(AgentStatePollResult.Status.GRANT_INSTALLED,
                    agent.lastPollResult().orElseThrow().status());
        } finally {
            agent.close();
        }
        assertEquals(1, controlClient.deregistrations.get());
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    @DisplayName("KYBERNETES-RECOV integrity latch clears automatically only on Central-verified recovery")
    void integrityLatchRestoresAutomaticallyFromVerifiedAuthority() throws Exception {
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174102"));
        FakeControlClient controlClient = new FakeControlClient(reference);
        AtomicReference<HostProcessingGate> createdGate = new AtomicReference<>();
        KybernetesAgent agent = new KybernetesAgent(reference, "intermediary-ergon", controlClient,
                () -> new AgentHealthProvider.LocalComponentStatus(Availability.AVAILABLE, Set.of("process")),
                identity -> {
                    HostProcessingGate gate = new HostProcessingGate(identity, Clock.fixed(NOW, ZoneOffset.UTC),
                            Duration.ofSeconds(5), work -> true, work -> true);
                    createdGate.set(gate);
                    return gate;
                },
                consumer -> new AgentStateChangeChannel() {
                    @Override
                    public void setControlDirectiveHandler(
                            java.util.function.Consumer<net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective> handler) {
                        Objects.requireNonNull(handler, "handler");
                    }

                    @Override
                    public void start() {
                    }

                    @Override
                    public void close() {
                    }
                },
                Clock.fixed(NOW, ZoneOffset.UTC), Set.of("central-primary", "central-secondary"),
                Duration.ofMinutes(1), Duration.ofHours(1), Duration.ofHours(1),
                Duration.ofSeconds(2), Duration.ofHours(1));
        try {
            agent.start();
            assertTrue(agent.admit(ProcessingWorkClass.NORMAL).permitted());

            createdGate.get().reportIntegrityFailure();
            assertFalse(agent.admit(ProcessingWorkClass.NORMAL).permitted(), "integrity failure denies work");

            agent.pollNow();
            assertFalse(agent.admit(ProcessingWorkClass.NORMAL).permitted(),
                    "a fresh grant without Central-verified recovery does not clear the latch");

            controlClient.recoveryVerified.set(true);
            agent.pollNow();
            assertFalse(createdGate.get().isIntegrityHeld(), "verified recovery clears the latch automatically");
            assertTrue(agent.admit(ProcessingWorkClass.NORMAL).permitted(),
                    "work resumes on the fresh grant installed after the clear, without operator action");
        } finally {
            agent.close();
        }
    }

    private static final class FakeControlClient implements AgentControlClient {
        private final SoftwareComponentInstanceReference reference;
        private final AtomicInteger polls = new AtomicInteger();
        private final AtomicInteger deregistrations = new AtomicInteger();
        private final CountDownLatch secondPoll = new CountDownLatch(1);
        private final java.util.concurrent.atomic.AtomicBoolean recoveryVerified =
                new java.util.concurrent.atomic.AtomicBoolean();

        private FakeControlClient(SoftwareComponentInstanceReference reference) {
            this.reference = reference;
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
            deregistrations.incrementAndGet();
            return new AgentRegistrationResponse(AgentRegistrationResponse.Status.ACCEPTED,
                    identity, "DEREGISTERED");
        }


        @Override
        public AgentStatePollResult pollAndApply(ComponentIdentity identity, HostProcessingGate gate) {
            if (polls.incrementAndGet() == 2) {
                secondPoll.countDown();
            }
            gate.applyAuthority(1, 1, ControlState.NONE, true);
            gate.installGrant(new PermissionGrant(UUID.randomUUID(), identity, PermissionScope.NORMAL,
                    1, 1, NOW, NOW.plusSeconds(5)));
            return new AgentStatePollResult(AgentStatePollResult.Status.GRANT_INSTALLED, "GRANT_INSTALLED",
                    "central-primary", ControlState.NONE, SystemReadiness.OPERATIONAL,
                    1, true, recoveryVerified.get(), NOW.plusSeconds(5));
        }
    }
}