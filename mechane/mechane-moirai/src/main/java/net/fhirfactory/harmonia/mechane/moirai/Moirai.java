/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.moirai;

import static net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionOperationEnum.*;
import static net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum.*;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionSubmission;
import net.fhirfactory.harmonia.mechane.foundation.services.MetricsBroker;
import net.fhirfactory.harmonia.mechane.foundation.services.PolicyDecisionPoint;
import net.fhirfactory.harmonia.mechane.foundation.services.ThreadManagement;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionOperationEnum;
import net.fhirfactory.harmonia.model.configuration.ExecutionConfiguration;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * One standalone Java 21 execution provider per application-scoped plant.
 * The plant retains exclusive lifecycle control. Components receive revocable
 * local views. No component identifier supplied in a request establishes authority.
 * This in-process capability boundary assumes cooperating code in the same JVM.
 * Container-managed execution requires a separately verified runtime binding.
 */
@ApplicationScoped
@Typed(ThreadManagement.class)
public class Moirai implements ThreadManagement {
    private final Map<Topic, ManagedTask<?>> registrations = new ConcurrentHashMap<>();
    private volatile Lifecycle lifecycle;
    private volatile ExecutionPool primary;
    private volatile ExecutionPool transientWork;

    /** Creates an unbound provider without starting any worker. */
    public Moirai() {}

    @Override
    public synchronized Control bindPlant(ComponentCredential root, MetricsBroker metrics, PolicyDecisionPoint policy) {
        if (root == null || !root.isPlant()) throw new SecurityException("Plant registration required");
        if (lifecycle != null) throw new IllegalStateException("Plant already bound");
        lifecycle = new Lifecycle(root, Objects.requireNonNull(metrics), Objects.requireNonNull(policy));
        return lifecycle;
    }

    @Override
    public Executions forComponent(ComponentCredential caller) {
        if (caller == null) throw new SecurityException("Component registration required");
        caller.instance();
        if (lifecycle == null || !lifecycle.initialised) throw new IllegalStateException("Moirai unavailable");
        if (!caller.sharesRegistry(lifecycle.root)) throw new SecurityException("Foreign registry");
        return new Access(caller);
    }

    /** Only ProcessingPlant retains this view, including during cleanup after failed registration. */
    private final class Lifecycle implements Control {
        private final ComponentCredential root;
        private final Topic plant;
        private final ExecutionMetrics metrics;
        private final PolicyDecisionPoint policy;
        private volatile boolean initialised;
        private volatile boolean closing;
        private RuntimeException shutdownFailure;

        Lifecycle(ComponentCredential root, MetricsBroker broker, PolicyDecisionPoint policy) {
            this.root = root;
            this.plant = root.instance();
            this.metrics = new ExecutionMetrics(broker);
            this.policy = policy;
        }

        @Override
        public synchronized void initialise(ProcessingPlantConfiguration configuration) {
            if (primary != null || closing) throw new IllegalStateException("Already initialised or closed");
            var settings = configuration.getMoirai().orElseThrow(
                    () -> new IllegalStateException("Explicit Moirai budgets required"));
            primary = new ExecutionPool(plant, PRIMARY_SERVICES, settings.primaryServices(), registrations, metrics);
            transientWork = new ExecutionPool(plant, TRANSIENT_ACTIVITY, settings.transientActivity(), registrations, metrics);
            // Explicit local services may bootstrap Themis itself. Never start a service implicitly.
            primary.enable();
            initialised = true;
        }

        @Override
        public synchronized void start() {
            if (!initialised || closing) throw new IllegalStateException("Moirai unavailable");
            primary.enable();
            transientWork.enable();
        }

        @Override
        public synchronized void stop() {
            if (!initialised || closing) throw new IllegalStateException("Moirai unavailable");
            transientWork.pause(false);
            primary.pause(false);
            terminateBoth(false);
        }

        @Override
        public void detachMetrics() {
            metrics.detach();
        }

        /** Terminal failure is sticky. ProcessingPlant reports it through Local-Logger at stage 06. */
        @Override
        public synchronized void shutdown() {
            if (shutdownFailure != null) throw shutdownFailure;
            if (closing) return;
            closing = true;
            RuntimeException failure = null;
            try {
                detachMetrics();
            } catch (RuntimeException rejected) {
                failure = rejected;
            }
            try {
                terminateBoth(true);
            } catch (RuntimeException incomplete) {
                if (failure == null) failure = incomplete;
                else failure.addSuppressed(incomplete);
            }
            shutdownFailure = failure;
            if (failure != null) throw failure;
            initialised = false;
        }

        /** Keep primary resources available until the transient drain attempt has finished. */
        private void terminateBoth(boolean terminal) {
            RuntimeException failure = null;
            for (ExecutionPool pool : new ExecutionPool[] {transientWork, primary}) {
                if (pool == null) continue;
                try {
                    if (terminal) pool.pause(true);
                    pool.quiesce(terminal);
                } catch (RuntimeException incomplete) {
                    if (failure == null) failure = incomplete;
                    else failure.addSuppressed(incomplete);
                }
            }
            if (failure != null) throw failure;
        }
    }

    /** The credential never leaves this bound view through its API or observations. */
    private final class Access implements Executions {
        private final ComponentCredential caller;

        Access(ComponentCredential caller) {
            this.caller = caller;
        }

        /** Compare complete versioned identities, since ordinary Topic equality ignores versions. */
        private <V> ManagedTask<V> create(ExecutionConfiguration settings, Callable<V> task,
                                          Duration delay, long interval, boolean rate) {
            if (!caller.instance().getCanonicalNameWithVersion().equals(settings.owner().getCanonicalNameWithVersion())) {
                throw new SecurityException("Execution owner mismatch");
            }
            if (delay.isNegative()) throw new IllegalArgumentException("Negative delay");
            ExecutionPool pool = settings.category() == PRIMARY_SERVICES ? primary : transientWork;
            return new ManagedTask<>(pool, caller, settings, Objects.requireNonNull(task), delay.toNanos(), interval, rate);
        }

        @Override
        public Topic register(ExecutionConfiguration settings, Runnable task) {
            requirePrimary(settings);
            var service = create(settings, Executors.callable(task, null), Duration.ZERO, 0, false);
            primary.register(service);
            return service.instance;
        }

        @Override
        public ExecutionSubmission<?> start(Topic instance) {
            var service = find(instance, START).orElseThrow(() -> new IllegalStateException("Unknown service"));
            return service.pool.activate(service, false);
        }

        @Override
        public <V> ExecutionSubmission<V> schedule(ExecutionConfiguration settings, Callable<V> task, Duration delay) {
            var work = create(settings, task, delay, 0, false);
            return work.pool.activate(work, true);
        }

        @Override
        public ExecutionSubmission<Void> scheduleAtFixedRate(ExecutionConfiguration settings, Runnable task,
                                                      Duration initial, Duration period) {
            return recurring(settings, task, initial, period, true);
        }

        @Override
        public ExecutionSubmission<Void> scheduleWithFixedDelay(ExecutionConfiguration settings, Runnable task,
                                                         Duration initial, Duration delay) {
            return recurring(settings, task, initial, delay, false);
        }

        private ExecutionSubmission<Void> recurring(ExecutionConfiguration settings, Runnable task,
                                            Duration initial, Duration interval, boolean rate) {
            requirePrimary(settings);
            if (!interval.isPositive()) throw new IllegalArgumentException("Positive interval required");
            return primary.activate(create(settings, Executors.callable(task, (Void) null),
                    initial, interval.toNanos(), rate), true);
        }

        private void requirePrimary(ExecutionConfiguration settings) {
            if (settings.category() != PRIMARY_SERVICES) throw new IllegalArgumentException("Primary service required");
        }

        @Override
        public Optional<ExecutionObservation> inspect(Topic instance) {
            return find(instance, INSPECT).map(task -> task.pool.inspect(task));
        }

        @Override
        public boolean cancel(Topic instance) {
            return find(instance, CANCEL).map(task -> task.pool.cancel(task)).orElse(false);
        }

        @Override
        public void deregister(Topic instance) {
            var task = find(instance, DEREGISTER).orElseThrow(() -> new IllegalStateException("Unknown service"));
            task.pool.deregister(task);
        }

        /** No policy call under an executor lock. Check both bindings again after an external decision. */
        private Optional<ManagedTask<?>> find(Topic instance, ExecutionOperationEnum operation) {
            Topic requester = caller.instance();
            var task = registrations.get(instance);
            if (task == null) return Optional.empty();
            if (task.owner != caller) {
                boolean allowed;
                try {
                    allowed = !lifecycle.closing && lifecycle.policy.permitsExecution(requester,
                            task.owner.instance(), task.instance, operation);
                } catch (RuntimeException unavailable) {
                    throw new SecurityException("Execution authorisation unavailable");
                }
                if (!allowed || lifecycle.closing) throw new SecurityException("Execution access denied");
                caller.instance();
                task.owner.instance();
            }
            return Optional.of(task);
        }
    }
}
