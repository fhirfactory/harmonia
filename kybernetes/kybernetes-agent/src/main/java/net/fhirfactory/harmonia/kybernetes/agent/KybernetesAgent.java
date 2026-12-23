/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingDecision;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentControlClient;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentRegistrationResponse;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentStatePollResult;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentUpdateResponse;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Deployment-local supervised Agent lifecycle. It registers before polling, renews bounded heartbeats, reports only
 * typed local observations, and routes every host admission decision through the local processing gate.
 *
 * <p>Separate scheduled tasks keep lease renewal, observation and authoritative permission refresh independent. A
 * poll lock serializes authority reads, while the gate's sequence fence rejects stale responses from any concurrent
 * implementation. Re-registration changes the process incarnation and retains local restrictions. JGroups notices
 * only prompt an HTTPS poll; a halt-clear directive also requires a fresh authoritative recovery response before the
 * local latch can clear. The Agent reports safe outcome codes to its host supervisor and does not own Themis policy,
 * Kleio audit persistence, or Echo logging.</p>
 */
public final class KybernetesAgent implements AutoCloseable {
    private static final System.Logger LOGGER = System.getLogger(KybernetesAgent.class.getName());
    private final SoftwareComponentInstanceReference reference;
    private final String componentId;
    private final AgentControlClient controlClient;
    private final AgentHealthProvider healthProvider;
    private final Function<ComponentIdentity, HostProcessingGate> gateFactory;
    private final Function<Consumer<StateChangeNotice>, AgentStateChangeChannel> channelFactory;
    private final Clock clock;
    private final Duration heartbeatInterval;
    private final Duration observationInterval;
    private final Duration observationLifetime;
    private final Duration permissionPollInterval;
    private final Object lifecycleLock = new Object();
    private final Object pollLock = new Object();
    private final AtomicReference<AgentStatePollResult> lastPoll = new AtomicReference<>();
    private final AtomicReference<AgentUpdateResponse> lastHeartbeat = new AtomicReference<>();
    private final AtomicReference<AgentUpdateResponse> lastObservation = new AtomicReference<>();
    private final AtomicReference<AgentHealthProvider.LocalComponentStatus> lastLocalStatus = new AtomicReference<>();
    private final AtomicReference<ControlDirective> pendingHaltClear = new AtomicReference<>();
    private volatile ComponentIdentity identity;
    private volatile HostProcessingGate gate;
    private volatile ScheduledThreadPoolExecutor scheduler;
    private volatile AgentStateChangeChannel stateChangeChannel;
    private volatile boolean stateChangeChannelDegraded;

    /**
     * Binds local identity, control client, host checks, status source and bounded task intervals. The Central list
     * is validated as a two-member configuration but is not used here to monitor Central peer liveness. Observation
     * lifetime is limited to twice the Agent heartbeat interval.
     *
     * @param reference canonical Calliope instance reference for this host
     * @param componentId target-facing component identifier
     * @param controlClient CP-Mesh registration, update and authority client
     * @param healthProvider local typed health evidence source
     * @param gateFactory creates a fresh host gate for each assigned incarnation
     * @param channelFactory creates the non-authoritative state-change channel
     * @param clock trusted host clock used to timestamp observations
     * @param centralEngineIds exactly two configured CentralEngine identities; validated but not used for peer probing
     * @param centralHeartbeatTimeout positive retained compatibility/configuration value; validated but no liveness
     *                                evaluation uses it
     * @param heartbeatInterval registration lease renewal interval
     * @param observationInterval local component observation interval
     * @param observationLifetime maximum lifetime attached to each observation
     * @param permissionPollInterval authoritative state refresh interval
     * @throws NullPointerException if a required dependency or interval is null
     * @throws IllegalArgumentException if identity, Central membership, or interval bounds are invalid
     */
    public KybernetesAgent(SoftwareComponentInstanceReference reference, String componentId,
                           AgentControlClient controlClient, AgentHealthProvider healthProvider,
                           Function<ComponentIdentity, HostProcessingGate> gateFactory,
                           Function<Consumer<StateChangeNotice>, AgentStateChangeChannel> channelFactory,
                           Clock clock, Set<String> centralEngineIds, Duration centralHeartbeatTimeout,
                           Duration heartbeatInterval, Duration observationInterval,
                           Duration observationLifetime, Duration permissionPollInterval) {
        this.reference = Objects.requireNonNull(reference, "reference");
        this.componentId = requireIdentifier(componentId);
        this.controlClient = Objects.requireNonNull(controlClient, "controlClient");
        this.healthProvider = Objects.requireNonNull(healthProvider, "healthProvider");
        this.gateFactory = Objects.requireNonNull(gateFactory, "gateFactory");
        this.channelFactory = Objects.requireNonNull(channelFactory, "channelFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
        Set<String> configuredCentralIds = Set.copyOf(Objects.requireNonNull(centralEngineIds, "centralEngineIds"));
        if (configuredCentralIds.size() != 2 || configuredCentralIds.stream()
                .anyMatch(value -> value == null || !value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}"))) {
            throw new IllegalArgumentException("exactly two valid Central-engine IDs are required");
        }
        positive(centralHeartbeatTimeout, "centralHeartbeatTimeout");
        this.heartbeatInterval = positive(heartbeatInterval, "heartbeatInterval");
        this.observationInterval = positive(observationInterval, "observationInterval");
        this.observationLifetime = positive(observationLifetime, "observationLifetime");
        this.permissionPollInterval = positive(permissionPollInterval, "permissionPollInterval");
        if (observationLifetime.compareTo(heartbeatInterval.multipliedBy(2)) > 0) {
            throw new IllegalArgumentException("observationLifetime exceeds the bounded heartbeat window");
        }
    }

    /**
     * Registers and starts the periodic HTTPS/JGroups Agent lifecycle. Registration establishes the incarnation
     * before a gate or scheduled tasks are created. If the optional notification channel cannot start, the Agent
     * keeps running its HTTPS polling schedule; an initial HTTP poll is then attempted immediately.
     *
     * @throws IOException if registration transport fails
     * @throws InterruptedException if registration is interrupted
     * @throws IllegalStateException if Central rejects registration
     */
    public void start() throws IOException, InterruptedException {
        synchronized (lifecycleLock) {
            if (scheduler != null) {
                return;
            }
            AgentRegistrationResponse registration = controlClient.register(UUID.randomUUID(), reference, componentId);
            if (registration.status() != AgentRegistrationResponse.Status.ACCEPTED) {
                throw new IllegalStateException("AGENT_REGISTRATION_" + registration.reasonCode());
            }
            identity = registration.identity();
            gate = Objects.requireNonNull(gateFactory.apply(identity), "HostProcessingGate");
            scheduler = new ScheduledThreadPoolExecutor(4, daemonFactory());
            scheduler.setRemoveOnCancelPolicy(true);
            try {
                stateChangeChannel = Objects.requireNonNull(channelFactory.apply(this::onCentralNotice),
                        "AgentStateChangeChannel");
                stateChangeChannel.setControlDirectiveHandler(this::onControlDirective);
                stateChangeChannel.start();
                stateChangeChannelDegraded = false;
            } catch (Exception unavailable) {
                stateChangeChannelDegraded = true;
                LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_NOTICE_CHANNEL_START_FAILED");
                if (unavailable instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                closeChannel();
            }
            schedule(pollTask(), permissionPollInterval);
            schedule(heartbeatTask(), heartbeatInterval);
            schedule(observationTask(), observationInterval);
        }
        pollNow();
    }

    /**
     * Performs the actual host admission check; callers must use this immediately before state-changing work.
     *
     * @param workClass category of work being admitted
     * @return gate decision, or a safe not-registered denial before startup
     * @throws NullPointerException if a registered gate receives a null work class
     */
    public ProcessingDecision admit(ProcessingWorkClass workClass) {
        HostProcessingGate current = gate;
        if (current == null) {
            return new ProcessingDecision(false, "AGENT_NOT_REGISTERED");
        }
        return current.evaluate(workClass);
    }

    /**
     * Returns the current Central-assigned process identity, if registered.
     *
     * @return current incarnation, or empty before successful registration
     */
    public Optional<ComponentIdentity> identity() {
        return Optional.ofNullable(identity);
    }

    /**
     * Exposes only safe periodic outcomes for local supervision.
     *
     * @return latest authority poll result, or empty before the first poll
     */
    public Optional<AgentStatePollResult> lastPollResult() {
        return Optional.ofNullable(lastPoll.get());
    }

    /**
     * Exposes only safe heartbeat result codes for local supervision.
     *
     * @return latest heartbeat or deregistration outcome, or empty before an update
     */
    public Optional<AgentUpdateResponse> lastHeartbeatResult() {
        return Optional.ofNullable(lastHeartbeat.get());
    }

    /** Returns the last bounded Central acknowledgement for the host component observation. */
    public Optional<AgentUpdateResponse> lastObservationResult() {
        return Optional.ofNullable(lastObservation.get());
    }

    /** Returns the last payload-free local availability/capability declaration supplied for observation. */
    public Optional<AgentHealthProvider.LocalComponentStatus> lastLocalHealthStatus() {
        return Optional.ofNullable(lastLocalStatus.get());
    }

    /** Returns the current bounded grant scope without exposing grant identity or policy claims. */
    public String currentGrantScope() {
        HostProcessingGate current = gate;
        return current == null ? "NONE" : current.currentGrantScope();
    }

    /** Reports RUNNING only when the optional state-notice channel started; HTTPS authority polling remains separate. */
    public String lifecycleStatus() {
        if (scheduler == null) {
            return "STOPPED";
        }
        return stateChangeChannelDegraded ? "DEGRADED" : "RUNNING";
    }


    /**
     * Stops local admission, scheduled tasks, notice reception and registration. Local Themis authority is revoked
     * before shutdown, while deregistration is best-effort; an unresolved remote result is exposed as a safe status
     * code rather than treated as proof of Central state.
     */
    @Override
    public void close() {
        ScheduledThreadPoolExecutor activeScheduler;
        ComponentIdentity activeIdentity;
        HostProcessingGate activeGate;
        synchronized (lifecycleLock) {
            activeScheduler = scheduler;
            scheduler = null;
            activeIdentity = identity;
            activeGate = gate;
            if (activeGate != null) {
                activeGate.revokeThemisAuthority();
            }
            closeChannel();
        }
        if (activeScheduler != null) {
            activeScheduler.shutdownNow();
        }
        if (activeIdentity != null) {
            try {
                controlClient.deregister(UUID.randomUUID(), activeIdentity, componentId);
            } catch (IOException failure) {
                LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_DEREGISTRATION_UNRESOLVED");
                lastHeartbeat.set(new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED,
                        "DEREGISTRATION_UNRESOLVED"));
            } catch (InterruptedException interrupted) {
                LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_DEREGISTRATION_INTERRUPTED");
                Thread.currentThread().interrupt();
                lastHeartbeat.set(new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED,
                        "DEREGISTRATION_INTERRUPTED"));
            }
        }
    }

    /**
     * Performs one immediate authoritative poll, normally after a mesh invalidation notice. Only an authoritative
     * response with independent recovery proof may clear the matching local halt or integrity latch. If a valid
     * response's grant is rejected by the still-active halt, clearance is followed by a separate poll; the first
     * response's grant is never reused.
     */
    public void pollNow() {
        synchronized (pollLock) {
            ComponentIdentity currentIdentity = identity;
            HostProcessingGate currentGate = gate;
            if (currentIdentity == null || currentGate == null) {
                return;
            }
            AgentStatePollResult result = controlClient.pollAndApply(currentIdentity, currentGate);
            lastPoll.set(result);
            if (result != null && result.reasonCode().equals("REGISTRATION_NOT_CURRENT")) {
                reRegister(currentIdentity, currentGate);
                return;
            }
            ControlDirective pendingClear = pendingHaltClear.get();
            if (pendingClear != null && pendingClear.action() == ControlDirective.Action.SYSTEM_HALT_CLEAR
                    && result != null && result.authoritative() && result.recoveryVerified()
                    && currentGate.clearLocalSystemHalt(pendingClear.haltEpoch(), pendingClear.controlEpoch(),
                    pendingClear.stateEpoch(), true)
                    && pendingHaltClear.compareAndSet(pendingClear, null)) {
                result = controlClient.pollAndApply(currentIdentity, currentGate);
                lastPoll.set(result);
            }
            if (result != null && result.authoritative() && result.recoveryVerified() && currentGate.isIntegrityHeld()) {
                // Automatic, evidence-verified restoration: a well-formed authoritative response whose Central has
                // verified the complete recovery contract clears the local integrity latch. A further fresh poll is
                // still required to install a new grant; nothing from the earlier response is reused.
                currentGate.clearIntegrityFailure(true);
                lastPoll.set(controlClient.pollAndApply(currentIdentity, currentGate));
            }
        }
    }

    private Runnable pollTask() {
        return () -> safely(this::pollNow);
    }

    private Runnable heartbeatTask() {
        return () -> safely(() -> heartbeatNow());
    }

    private Runnable observationTask() {
        return () -> safely(() -> observeNow());
    }


    /** Renews the current incarnation and starts re-registration only when Central says that registration is stale. */
    private void heartbeatNow() throws IOException, InterruptedException {
        ComponentIdentity currentIdentity = identity;
        HostProcessingGate currentGate = gate;
        if (currentIdentity == null || currentGate == null) {
            return;
        }
        AgentUpdateResponse result = controlClient.heartbeat(currentIdentity);
        lastHeartbeat.set(result);
        if (result.status() == AgentUpdateResponse.Status.REJECTED
                && result.reasonCode().equals("REGISTRATION_NOT_CURRENT")) {
            reRegister(currentIdentity, currentGate);
        }
    }

    /**
     * Re-registers only if the expected identity and gate are still current. A replacement incarnation is rebound to
     * the existing gate, which preserves control and integrity restrictions and requires a fresh authority poll.
     */
    private void reRegister(ComponentIdentity expectedIdentity, HostProcessingGate currentGate) {
        boolean registered = false;
        synchronized (lifecycleLock) {
            if (gate != currentGate || !Objects.equals(identity, expectedIdentity)) {
                return;
            }
            currentGate.beginRejoin();
            try {
                AgentRegistrationResponse replacement = controlClient.register(
                        UUID.randomUUID(), reference, componentId);
                if (replacement.status() != AgentRegistrationResponse.Status.ACCEPTED) {
                    LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_REREGISTRATION_REJECTED");
                    lastHeartbeat.set(new AgentUpdateResponse(AgentUpdateResponse.Status.REJECTED,
                            replacement.reasonCode()));
                    return;
                }
                try {
                    currentGate.rebind(replacement.identity());
                } catch (IllegalArgumentException invalidIdentity) {
                    LOGGER.log(System.Logger.Level.ERROR, "KYBERNETES_AGENT_REPLACEMENT_IDENTITY_INVALID");
                    currentGate.reportIntegrityFailure();
                    lastHeartbeat.set(new AgentUpdateResponse(AgentUpdateResponse.Status.REJECTED,
                            "REPLACEMENT_IDENTITY_INVALID"));
                    return;
                }
                identity = replacement.identity();
                registered = true;
            } catch (InterruptedException interrupted) {
                LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_REREGISTRATION_INTERRUPTED");
                Thread.currentThread().interrupt();
                lastHeartbeat.set(new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED,
                        "REGISTRATION_INTERRUPTED"));
            } catch (IOException | RuntimeException unavailable) {
                LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_REREGISTRATION_UNRESOLVED");
                lastHeartbeat.set(new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED,
                        "REGISTRATION_UNRESOLVED"));
            }
        }
        if (registered) {
            schedulePoll();
        }
    }

    /** Captures one local health report as UNVERIFIED; Central alone qualifies it for readiness. */
    private void observeNow() throws Exception {
        ComponentIdentity currentIdentity = identity;
        if (currentIdentity == null) {
            return;
        }
        AgentHealthProvider.LocalComponentStatus status = healthProvider.observe();
        lastLocalStatus.set(status);
        Instant observedAt = clock.instant();
        ComponentObservation observation = new ComponentObservation(currentIdentity, componentId,
                status.capabilities(), status.availability(), EvidenceQuality.UNVERIFIED,
                observedAt, observedAt.plus(observationLifetime));
        lastObservation.set(controlClient.observe(currentIdentity, observation));
    }

    private void schedulePoll() {
        ScheduledThreadPoolExecutor active = scheduler;
        if (active != null && !active.isShutdown()) {
            active.execute(pollTask());
        }
    }

    /** Treats a state notice as invalidation only; the HTTPS response supplies authority. */
    private void onCentralNotice(StateChangeNotice notice) {
        schedulePoll();
    }

    /** Applies a scoped authenticated HALT locally and defers CLEAR until current HTTPS recovery is verified. */
    private void onControlDirective(ControlDirective directive) {
        if (identity == null || gate == null
                || !reference.solutionName().equals(directive.deploymentScope())) {
            return;
        }
        if (directive.action() == ControlDirective.Action.SYSTEM_HALT) {
            if (gate.latchSystemHalt(directive.haltEpoch(), directive.controlEpoch(), directive.stateEpoch(),
                    directive.issuedAt())) {
                pendingHaltClear.set(null);
                schedulePoll();
            } else if (gate.confirmSystemHalt(directive.haltEpoch(), directive.issuedAt())) {
                pendingHaltClear.set(null);
                // A newer, recent re-publication can refresh bounded essential continuation, never ordinary work.
                schedulePoll();
            }
            return;
        }
        if (gate.isLocallyHalted()) {
            pendingHaltClear.set(directive);
            schedulePoll();
        }
    }

    private void schedule(Runnable action, Duration interval) {
        long period = Math.max(1, interval.toMillis());
        scheduler.scheduleWithFixedDelay(action, period, period, TimeUnit.MILLISECONDS);
    }

    /** Keeps one scheduled-task failure from terminating the executor without echoing arbitrary diagnostics. */
    private void safely(ThrowingAction action) {
        try {
            action.run();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_PERIODIC_TASK_INTERRUPTED");
        } catch (Exception failure) {
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_AGENT_PERIODIC_TASK_FAILED");
        }
    }

    /** Detaches before closing so concurrent callbacks cannot retain a channel after shutdown begins. */
    private void closeChannel() {
        AgentStateChangeChannel channel = stateChangeChannel;
        stateChangeChannel = null;
        if (channel != null) {
            channel.close();
        }
    }

    /** Applies the component identifier grammar shared with target declarations. */
    private static String requireIdentifier(String value) {
        Objects.requireNonNull(value, "componentId");
        if (!value.matches("[a-z][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("componentId is malformed");
        }
        return value;
    }

    /** Rejects a disabled schedule or lease bound rather than silently creating unbounded behavior. */
    private static Duration positive(Duration duration, String name) {
        Objects.requireNonNull(duration, name);
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return duration;
    }

    /** Uses daemon workers so the supervised process, not the Agent scheduler, owns JVM lifetime. */
    private static ThreadFactory daemonFactory() {
        return action -> {
            Thread thread = new Thread(action, "kybernetes-agent-worker");
            thread.setDaemon(true);
            return thread;
        };
    }

    /** Checked action type used by the scheduler wrapper to isolate one periodic failure from other tasks. */
    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}