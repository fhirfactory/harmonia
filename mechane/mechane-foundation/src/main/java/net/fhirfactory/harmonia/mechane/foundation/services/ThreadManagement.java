/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionSubmission;
import net.fhirfactory.harmonia.model.configuration.ExecutionConfiguration;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Shared Mechane-Moirai capability. Only the plant holds the lifecycle view.
 * Each component keeps its execution view private. Neither view exposes JVM workers.
 */
public interface ThreadManagement {
    /**
     * Bind lifecycle control once for this provider. The plant retains the control
     * for cleanup even if incomplete bootstrap subsequently withdraws membership.
     * @param root live root registration
     * @param metrics the exact broker initialised by this plant
     * @param policy local Themis binding, consulted only for cross-owner actions
     * @return exclusive plant lifecycle control
     * @throws SecurityException for an unbound or non-plant caller
     * @throws IllegalStateException if already bound
     */
    Control bindPlant(ComponentCredential root, MetricsBroker metrics, PolicyDecisionPoint policy);

    /**
     * Bind local management without contacting Themis.
     * @param caller live component registration
     * @return local view that rechecks membership on every operation
     * @throws SecurityException for an unbound or expired caller
     */
    Executions forComponent(ComponentCredential caller);

    /** Bounded lifecycle calls reserved to the plant. Incomplete work must throw. */
    interface Control {
        /**
         * Establish independent managed capacity and instrumentation.
         * @param configuration resolved plant settings with explicit execution budgets
         * @throws IllegalStateException for absent budgets or incomplete setup
         */
        void initialise(ProcessingPlantConfiguration configuration);

        /** Enable operational execution without starting registered services automatically. */
        void start();

        /** Quiesce work within configured budgets and retain primary registrations for restart. */
        void stop();

        /** Close metrics admission and quiesce outstanding interactions before broker release. */
        void detachMetrics();

        /** Drain transient work then terminate services. Throw on any unconfirmed termination. */
        void shutdown();
    }

    /**
     * Component-local execution API. Missing authority raises SecurityException.
     * Invalid categories or durations raise IllegalArgumentException. Exhaustion or
     * closed admission raises RejectedExecutionException without retry. Supply non-null
     * inputs. Application code owns cooperative termination and workload recovery.
     */
    interface Executions {
        /**
         * Register primary behaviour without running it.
         * @param settings primary service settings
         * @param task retained service behaviour
         * @return managed Thread Instance for explicit start
         */
        Topic register(ExecutionConfiguration settings, Runnable task);

        /**
         * Start a registered primary or explicitly restart a terminated primary.
         * Restart requires an operational owner. Scheduled services keep their original cadence.
         * @param instance managed Thread Instance
         * @return activation result without authority to mutate the registration
         * @throws IllegalStateException for missing, active or ineligible registrations
         */
        ExecutionSubmission<?> start(Topic instance);

        /**
         * Submit one invocation immediately.
         * @param <V> result type
         * @param settings execution settings
         * @param task application behaviour
         * @return admitted activation
         */
        default <V> ExecutionSubmission<V> submit(ExecutionConfiguration settings, Callable<V> task) {
            return schedule(settings, task, Duration.ZERO);
        }

        /**
         * Submit one invocation without a result value.
         * @param settings execution settings
         * @param task application behaviour
         * @return admitted activation
         */
        default ExecutionSubmission<Void> submit(ExecutionConfiguration settings, Runnable task) {
            return schedule(settings, task, Duration.ZERO);
        }

        /**
         * Schedule one invocation in either category.
         * @param <V> result type
         * @param settings execution settings
         * @param task application behaviour
         * @param delay nonnegative delay before eligibility
         * @return admitted activation
         */
        <V> ExecutionSubmission<V> schedule(ExecutionConfiguration settings, Callable<V> task, Duration delay);

        /**
         * Schedule one invocation without a result value.
         * @param settings execution settings
         * @param task application behaviour
         * @param delay nonnegative delay before eligibility
         * @return admitted activation
         */
        default ExecutionSubmission<Void> schedule(ExecutionConfiguration settings, Runnable task, Duration delay) {
            return schedule(settings, Executors.callable(task, null), delay);
        }

        /**
         * Schedule non-overlapping primary invocations against a fixed timeline.
         * @param settings primary settings
         * @param task service behaviour
         * @param initial nonnegative first delay
         * @param period positive interval between target starts
         * @return activation ending on failure or cancellation
         */
        ExecutionSubmission<Void> scheduleAtFixedRate(ExecutionConfiguration settings, Runnable task,
                                             Duration initial, Duration period);

        /**
         * Schedule non-overlapping primary invocations with a pause after each completion.
         * @param settings primary settings
         * @param task service behaviour
         * @param initial nonnegative first delay
         * @param delay positive pause after completion
         * @return activation ending on failure or cancellation
         */
        ExecutionSubmission<Void> scheduleWithFixedDelay(ExecutionConfiguration settings, Runnable task,
                                                Duration initial, Duration delay);

        /**
         * Read current registration data without executable behaviour or results.
         * @param instance managed Thread Instance
         * @return observation, empty after removal
         */
        Optional<ExecutionObservation> inspect(Topic instance);

        /**
         * Cancel pending work or request cooperative interruption.
         * @param instance managed Thread Instance
         * @return true for a newly issued request, independent of termination confirmation
         */
        boolean cancel(Topic instance);

        /**
         * Remove an inactive primary registration.
         * @param instance managed Thread Instance
         * @throws IllegalStateException if missing, running or transient
         */
        void deregister(Topic instance);
    }
}
