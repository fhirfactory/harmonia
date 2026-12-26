/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.components;

import static net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum.*;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import net.fhirfactory.harmonia.model.operations.SoftwareComponent;

/**
 * Common runtime orchestration for a single component lifetime. Concrete application-scoped
 * beans must use Jakarta CDI Typed to expose only proxyable business interfaces. Inherited
 * final methods require invocation on the actual contextual instance. Composition supplies
 * already available capabilities through the concrete bean's injected constructor.
 *
 * <p>Lifecycle and configuration hooks execute under one component-local lock. Keep hooks
 * bounded, avoid cross-component lock dependencies and never re-enter orchestration.
 * Observations are independent atomic reads. A lifecycle hook failure marks both lifecycle
 * and health FAILED and propagates the primary failure. Invalid requests leave state intact.
 * Successful transitions do not imply readiness, authorisation or operational recovery.</p>
 *
 * @param <C> validated deeply immutable configuration including its assigned Role
 */
public abstract class MechaneSoftwareComponent<C extends SoftwareComponentConfiguration>
        extends SoftwareComponent {
    /** Typed bootstrap lookup supplied by composition. */
    private final ConfigurationServer<C> server;
    /** Local topology authority, shared by actors in this plant. */
    private final ComponentRegistry registry;
    /** Last installed settings, absent until initial application succeeds. */
    private final AtomicReference<C> configuration = new AtomicReference<>();
    /** Local assessment remains available during an in-progress lifecycle operation. */
    private final AtomicReference<OperationalState> operationalState =
            new AtomicReference<>(new OperationalState(OperationalStatusEnum.UNKNOWN));
    /** Only orchestration writes the lifecycle phase. */
    private final AtomicReference<LifecycleStateEnum> lifecycle = new AtomicReference<>(UNINITIALISED);
    /** Serialises writers, including registration and reporting, without a resource timeout. */
    private final ReentrantLock lock = new ReentrantLock();
    /** Published only after registration and revoked before attempting withdrawal. */
    private volatile ComponentCredential credential;
    /** True only during the automatic stop performed by final shutdown. */
    private boolean finalStop;

    /**
     * Opaque, non-serializable local proof of a specific component registration.
     * Treat this reference as private authority. Never export, log or persist it.
     * It grants no cross-component permission and provides no JVM isolation.
     */
    public static final class ComponentCredential {
        private final MechaneSoftwareComponent<?> component;

        private ComponentCredential(MechaneSoftwareComponent<?> component) {
            this.component = component;
        }

        /**
         * Verify continued membership before use.
         * @return exact registered Instance
         * @throws SecurityException once revoked
         */
        public Topic instance() {
            if (component.credential != this) throw new SecurityException("Inactive registration");
            return component.getComponentInstance();
        }

        /** {@return whether the issuing component still holds this exact registration} */
        public boolean isLive() {
            return component.credential == this;
        }

        /**
         * Verify that both registrations belong to the same local registry binding.
         * Equality of caller-controlled component names cannot establish membership.
         * @param other trusted registration in the target plant
         * @return true only for live registrations using the identical registry reference
         */
        public boolean sharesRegistry(ComponentCredential other) {
            return isLive() && other != null && other.isLive()
                    && component.registry == other.component.registry;
        }

        /** {@return whether this registration is the plant root} */
        public boolean isPlant() {
            return component instanceof ProcessingPlant<?>;
        }

        /** {@return whether an active owner has positively assessed itself operational} */
        public boolean permitsRestart() {
            instance();
            var phase = component.getLifecycleState();
            return (phase == INITIALISED || phase == STARTING || phase == STARTED)
                    && component.getOperationalState().status() == OperationalStatusEnum.OPERATIONAL;
        }
    }

    /**
     * Obtain the local capability for direct use with trusted Foundation services.
     * @return private proof of this exact registration
     * @throws IllegalStateException outside registered membership
     */
    protected final ComponentCredential componentCredential() {
        var current = credential;
        if (current == null) throw new IllegalStateException("Component is not registered");
        return current;
    }

    /** Preserve shared execution resources for the ordered shutdown stages. */
    final boolean isFinalStop() {
        return finalStop;
    }

    /** Membership is independent of both successful initialisation and readiness. */
    private boolean registered;
    /** A later withdrawal attempt must not release the same resources twice. */
    private boolean resourcesReleased;

    /**
     * Captures capabilities without resolving configuration or invoking specialisation code.
     * @param server configured lookup for this snapshot type
     * @param registry local plant membership capability
     * @throws NullPointerException if either capability is absent
     */
    protected MechaneSoftwareComponent(ConfigurationServer<C> server, ComponentRegistry registry) {
        this.server = Objects.requireNonNull(server, "server");
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    /** {@return required component kind used for configuration selection} */
    protected abstract Topic specifyComponentConcept();

    /** {@return optional configuration discriminator, never null} */
    protected abstract Optional<Topic> specifyComponentName();

    /**
     * Installs the proposed settings before publication, including at bootstrap. Use the
     * argument for new settings. On failure throw an unchecked exception and ensure unsafe
     * dependent work is inhibited. The framework cannot reverse partial runtime effects.
     * @param proposedConfiguration complete validated snapshot with unchanged Role
     */
    protected abstract void applyConfiguration(C proposedConfiguration);

    /** Allocate lifetime resources after registration. Throw to fail initialisation. */
    protected abstract void initialiseComponent();

    /** Begin or resume processing. Throw to fail the start. */
    protected abstract void startComponent();

    /** Quiesce processing while retaining identity. Throw to fail the stop. */
    protected abstract void stopComponent();

    /** Release lifetime resources even after partial setup or a failed stop. Throw on failure. */
    protected abstract void shutdownComponent();

    /** {@return current orchestration phase, including in-progress transitions} */
    public final LifecycleStateEnum getLifecycleState() {
        return lifecycle.get();
    }

    /** {@return latest local assessment, initially UNKNOWN, regardless of registry availability} */
    public final OperationalState getOperationalState() {
        return operationalState.get();
    }

    /**
     * Publishes a local assessment and reports it while registered. Reporting failure
     * propagates without undoing the local observation.
     * @param state complete disclosure-safe assessment
     * @throws NullPointerException if state is null
     * @throws IllegalStateException after failure or shutdown, or if reporting is unavailable
     */
    protected final void setOperationalState(OperationalState state) {
        Objects.requireNonNull(state, "state");
        lock.lock();
        try {
            if (lifecycle.get() == FAILED || lifecycle.get() == SHUTDOWN
                    || (lifecycle.get() == SHUTTING_DOWN && operationalState.get().status() == OperationalStatusEnum.FAILED)) {
                throw new IllegalStateException("Operational assessment closed");
            }
            publishState(state);
        } finally {
            lock.unlock();
        }
    }

    /** Caller holds the writer lock. Local health remains observable during reporting. */
    private void publishState(OperationalState state) {
        operationalState.set(state);
        if (registered) registry.report(getComponentInstance(), state);
    }

    /**
     * Queries the registry each time so containment changes require no local cache.
     * @return current logical parent Instance, empty if none
     * @throws IllegalStateException outside membership or if the registry is unavailable
     */
    public final Optional<Topic> getParentInstance() {
        lock.lock();
        try {
            if (!registered) throw new IllegalStateException("Component is not registered");
            return registry.parentOf(getComponentInstance());
        } finally {
            lock.unlock();
        }
    }

    /**
     * {@return last successfully applied immutable snapshot, including during replacement}
     * @throws IllegalStateException before the first successful application
     */
    public final C getConfiguration() {
        C current = configuration.get();
        if (current == null) throw new IllegalStateException("Configuration unavailable");
        return current;
    }

    /** {@return true to allow replacement while INITIALISED or STARTED, false by default} */
    public boolean supportsDynamicConfiguration() {
        return false;
    }

    /**
     * Applies and publishes a complete replacement. STOPPED always permits changes.
     * Application exceptions propagate with the previous snapshot still published.
     * @param proposedConfiguration deeply immutable proposed settings
     * @throws NullPointerException for a null proposal
     * @throws IllegalArgumentException if the configured Role or fixed plant participation would change
     * @throws IllegalStateException on recursion or when the phase disallows replacement
     */
    public final void updateConfiguration(C proposedConfiguration) {
        Objects.requireNonNull(proposedConfiguration, "proposedConfiguration");
        enter();
        try {
            LifecycleStateEnum phase = lifecycle.get();
            if (phase != STOPPED && !((phase == INITIALISED || phase == STARTED) && supportsDynamicConfiguration())) {
                throw new IllegalStateException("Configuration change unavailable in " + phase);
            }
            validateReplacement(proposedConfiguration);
            install(proposedConfiguration);
        } finally {
            lock.unlock();
        }
    }

    /** Check lifetime invariants before any proposed settings can take effect. */
    void validateReplacement(C proposed) {
        if (!getComponentRole().getCanonicalNameWithVersion()
                .equals(proposed.getComponentRole().getCanonicalNameWithVersion())) {
            throw new IllegalArgumentException("Configuration would change component Role");
        }
    }

    /** The atomic write is the sole publication point, strictly after successful application. */
    private void install(C proposed) {
        applyConfiguration(proposed);
        configuration.set(proposed);
    }

    /** CDI need not destroy a failed construction. Release partial resources here in that case. */
    @PostConstruct
    private void onCreation() {
        try {
            initialise();
        } catch (RuntimeException | Error failure) {
            preserveFailure(failure, this::shutdown);
            throw failure;
        }
    }

    /** CDI owns bean destruction independently of registry containment. */
    @PreDestroy
    private void onDestruction() {
        shutdown();
    }

    /** Foundation-only extension point for local root bootstrap before normal selection. */
    C resolveInitialConfiguration(Topic concept, Optional<Topic> name) {
        return server.resolve(concept, name);
    }

    /**
     * Resolves the initial snapshot and establishes identity before INITIALISING.
     * Applies settings and registers before specialised setup. Already INITIALISED is a no-op.
     * @throws IllegalStateException for other phases except UNINITIALISED or on recursion
     * @throws NullPointerException if a selector or resolved snapshot is null
     */
    public final void initialise() {
        enter();
        try {
            if (lifecycle.get() == INITIALISED) return;
            requirePhase(UNINITIALISED);
            try {
                Topic concept = Objects.requireNonNull(specifyComponentConcept(), "concept");
                Optional<Topic> name = Objects.requireNonNull(specifyComponentName(), "name");
                C initial = Objects.requireNonNull(resolveInitialConfiguration(concept, name), "configuration");
                Topic role = initial.getComponentRole();
                establishIdentity(concept, role, ComponentInstanceTopics.create(role));
                lifecycle.set(INITIALISING);
                install(initial);
                registry.register(concept, role, getComponentInstance(), operationalState.get());
                registered = true;
                credential = new ComponentCredential(this);
                initialiseComponent();
                lifecycle.set(INITIALISED);
            } catch (RuntimeException | Error failure) {
                fail(INITIALISING, failure);
                preserveFailure(failure, this::withdraw);
                throw failure;
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Starts an INITIALISED or STOPPED component once. Already STARTED is a no-op.
     * @throws IllegalStateException on any other phase or recursion
     */
    public final void start() {
        enter();
        try {
            if (lifecycle.get() == STARTED) return;
            if (lifecycle.get() != STOPPED) requirePhase(INITIALISED);
            transition(STARTING, STARTED, this::startComponent);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Stops a STARTED component without withdrawing membership. Already STOPPED is a no-op.
     * @throws IllegalStateException on any other phase or recursion
     */
    public final void stop() {
        enter();
        try {
            if (lifecycle.get() == STOPPED) return;
            requirePhase(STARTED);
            transition(STOPPING, STOPPED, this::stopComponent);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Stops active work then releases initialised, stopped or partially failed resources.
     * Cleanup and withdrawal are attempted even on a failed automatic stop. The original
     * failure propagates with secondary failures suppressed. Already SHUTDOWN is a no-op.
     * @throws IllegalStateException before initialisation or on recursion
     */
    public final void shutdown() {
        enter();
        try {
            if (lifecycle.get() == SHUTDOWN) return;
            if (lifecycle.get() == UNINITIALISED) throw new IllegalStateException("Component never initialised");
            if (lifecycle.get() == STARTED) {
                try {
                    finalStop = true;
                    transition(STOPPING, STOPPED, this::stopComponent);
                } catch (RuntimeException | Error failure) {
                    preserveFailure(failure, () -> finishShutdown(FAILED));
                    throw failure;
                } finally {
                    finalStop = false;
                }
            }
            finishShutdown(SHUTDOWN);
        } finally {
            lock.unlock();
        }
    }

    /** Report a cleanup failure while membership still exists, then attempt withdrawal. */
    private void finishShutdown(LifecycleStateEnum outcome) {
        lifecycle.set(SHUTTING_DOWN);
        try {
            if (!resourcesReleased) {
                shutdownComponent();
                resourcesReleased = true;
            }
        } catch (RuntimeException | Error failure) {
            fail(SHUTTING_DOWN, failure);
            preserveFailure(failure, this::withdraw);
            throw failure;
        }
        transition(SHUTTING_DOWN, outcome, this::withdraw);
    }

    /** Withdraw only a successfully registered occurrence. */
    private void withdraw() {
        if (registered) {
            credential = null;
            registry.withdraw(getComponentInstance());
            registered = false;
        }
    }

    /** Reject recursion even though the lock permits nested health publication by hooks. */
    private void enter() {
        if (lock.isHeldByCurrentThread()) throw new IllegalStateException("Recursive component operation");
        lock.lock();
    }

    /** Admission errors are caller errors and leave lifecycle and health untouched. */
    private void requirePhase(LifecycleStateEnum expected) {
        if (lifecycle.get() != expected) throw new IllegalStateException("Unexpected phase " + lifecycle.get());
    }

    /** Publish the transient phase before invoking specialised code under the writer lock. */
    private void transition(LifecycleStateEnum active, LifecycleStateEnum complete, Runnable operation) {
        lifecycle.set(active);
        try {
            operation.run();
            lifecycle.set(complete);
        } catch (RuntimeException | Error failure) {
            fail(active, failure);
            throw failure;
        }
    }

    /** Never expose potentially identifying exception text in operational state. */
    private void fail(LifecycleStateEnum phase, Throwable failure) {
        lifecycle.set(FAILED);
        preserveFailure(failure, () -> publishState(new OperationalState(OperationalStatusEnum.FAILED,
                "LIFECYCLE_FAILURE", "Component failed during " + phase)));
    }

    /** Keep the first failure even when reporting or cleanup also fails. */
    private static void preserveFailure(Throwable primary, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException | Error secondary) {
            if (secondary != primary) primary.addSuppressed(secondary);
        }
    }
}
