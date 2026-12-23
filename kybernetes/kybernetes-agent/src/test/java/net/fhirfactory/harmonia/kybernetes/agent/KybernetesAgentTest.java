/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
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
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;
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
            awaitNormalPermission(agent, 2, TimeUnit.SECONDS);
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
    @DisplayName("KYBERNETES-BOOT-0001 channel startup failure is degraded while HTTPS permission polling continues")
    void channelStartupFailureIsObservableAndDoesNotStopHttpPolling() throws Exception {
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174104"));
        FakeControlClient controlClient = new FakeControlClient(reference);
        KybernetesAgent agent = new KybernetesAgent(reference, "intermediary-ergon", controlClient,
                () -> new AgentHealthProvider.LocalComponentStatus(Availability.AVAILABLE, Set.of("process")),
                identity -> new HostProcessingGate(identity, Clock.fixed(NOW, ZoneOffset.UTC),
                        Duration.ofSeconds(5), work -> true, work -> true),
                consumer -> new AgentStateChangeChannel() {
                    @Override
                    public void setControlDirectiveHandler(Consumer<ControlDirective> handler) {
                        Objects.requireNonNull(handler, "handler");
                    }

                    @Override
                    public void start() {
                        throw new IllegalStateException("test startup failure");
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

            assertEquals("DEGRADED", agent.lifecycleStatus());
            assertTrue(controlClient.polls.get() >= 1, "HTTPS polling remains active without notice transport");
            assertTrue(agent.admit(ProcessingWorkClass.NORMAL).permitted());
        } finally {
            agent.close();
        }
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

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    @DisplayName("KYBERNETES-HALT-0002.03 recovery response clears halt then acquires a fresh grant")
    void grantBearingRecoveryResponseClearsHaltAndRepolls() throws Exception {
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174103"));
        FakeControlClient controlClient = new FakeControlClient(reference);
        AtomicReference<Consumer<ControlDirective>> directiveHandler = new AtomicReference<>();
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
                    public void setControlDirectiveHandler(Consumer<ControlDirective> handler) {
                        directiveHandler.set(handler);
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

            directiveHandler.get().accept(new ControlDirective(UUID.randomUUID(), reference.solutionName(),
                    "central-primary", ControlDirective.Action.SYSTEM_HALT, 2, 1, 1, NOW, "TEST_HALT"));
            assertTrue(controlClient.secondPoll.await(2, TimeUnit.SECONDS));
            assertTrue(createdGate.get().isLocallyHalted());

            controlClient.recoveryVerified.set(true);
            directiveHandler.get().accept(new ControlDirective(UUID.randomUUID(), reference.solutionName(),
                    "central-primary", ControlDirective.Action.SYSTEM_HALT_CLEAR, 2, 2, 2,
                    NOW.plusSeconds(1), "TEST_CLEAR"));

            assertTrue(controlClient.fourthPoll.await(2, TimeUnit.SECONDS));
            awaitNormalPermission(agent, 2, TimeUnit.SECONDS);
            assertEquals(4, controlClient.polls.get(), "the clear response must be followed by a fresh poll");
            assertEquals(AgentStatePollResult.Status.UNVERIFIED, controlClient.haltRecoveryResult.get().status());
            assertTrue(controlClient.haltRecoveryResult.get().recoveryVerified());
            assertFalse(createdGate.get().isLocallyHalted());
            assertEquals(AgentStatePollResult.Status.GRANT_INSTALLED,
                    agent.lastPollResult().orElseThrow().status());
            assertTrue(agent.admit(ProcessingWorkClass.NORMAL).permitted());
        } finally {
            agent.close();
        }
    }

    private static void awaitNormalPermission(KybernetesAgent agent, long timeout, TimeUnit unit)
            throws InterruptedException {
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        while (System.nanoTime() < deadline) {
            if (agent.admit(ProcessingWorkClass.NORMAL).permitted()) {
                return;
            }
            Thread.sleep(10);
        }
        assertTrue(agent.admit(ProcessingWorkClass.NORMAL).permitted(), "fresh host permission was not installed");
    }

    private static final class FakeControlClient implements AgentControlClient {
        private final SoftwareComponentInstanceReference reference;
        private final AtomicInteger polls = new AtomicInteger();
        private final AtomicInteger deregistrations = new AtomicInteger();
        private final CountDownLatch secondPoll = new CountDownLatch(1);
        private final CountDownLatch fourthPoll = new CountDownLatch(1);
        private final AtomicReference<AgentStatePollResult> haltRecoveryResult = new AtomicReference<>();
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
            int pollNumber = polls.incrementAndGet();
            long pollSequence = gate.beginAuthorityPoll();
            long authorityEpoch = recoveryVerified.get() ? 2 : 1;
            boolean authoritative = gate.applyAuthority(1, authorityEpoch, authorityEpoch, ControlState.NONE,
                    true, pollSequence);
            PermissionGrant grant = new PermissionGrant(UUID.randomUUID(), identity, PermissionScope.NORMAL,
                    1, authorityEpoch, NOW, NOW.plusSeconds(5));
            boolean installed = authoritative && gate.installGrant(grant, authorityEpoch, pollSequence);
            AgentStatePollResult result = new AgentStatePollResult(
                    installed ? AgentStatePollResult.Status.GRANT_INSTALLED : AgentStatePollResult.Status.UNVERIFIED,
                    installed ? "GRANT_INSTALLED" : "GRANT_REJECTED_BY_HOST", "central-primary", ControlState.NONE,
                    SystemReadiness.OPERATIONAL, authorityEpoch, authoritative, recoveryVerified.get(),
                    NOW.plusSeconds(5));
            if (gate.isLocallyHalted() && recoveryVerified.get()) {
                haltRecoveryResult.set(result);
            }
            if (pollNumber == 2) {
                secondPoll.countDown();
            }
            if (pollNumber == 4) {
                fourthPoll.countDown();
            }
            return result;
        }
    }
}