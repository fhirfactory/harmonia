/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutorObservation;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;

/**
 * Kybernetes metrics infrastructure shared by the local capabilities.
 * Lifecycle calls must be bounded and throw on incomplete work. Shutdown must
 * accommodate partial initialisation. Providers must safeguard outstanding
 * obligations, including durable retention and recovery where required. Throw
 * on unconfirmed completion even when recovery has been arranged.
 */
public interface MetricsBroker {
    /**
     * Prepare local metric definition registration and early observations before dependent setup.
     * @param configuration resolved local plant settings
     * @throws IllegalStateException if setup cannot be confirmed
     */
    void initialise(ProcessingPlantConfiguration configuration);

    /**
     * Register a category on its first observation and update its current gauges thereafter.
     * Implementations must accept samples without blocking or re-entering execution management.
     * @param observation immutable plant and category counters
     * @throws IllegalStateException if admission cannot be confirmed
     */
    void observeExecutor(ExecutorObservation observation);

    /**
     * Accept an execution observation without blocking. Aggregate transient work by
     * {@link ExecutionObservation#dimensions()}. Never retain a unique transient Instance as a series dimension.
     * @param observation live diagnostic observation without payload or failure text
     * @throws IllegalStateException if admission cannot be confirmed
     */
    void observeExecution(ExecutionObservation observation);

    /**
     * Enable configured collection and reporting for the active run.
     * @throws IllegalStateException if start cannot be confirmed
     */
    void start();

    /**
     * Quiesce reporting while retaining definitions for restart.
     * @throws IllegalStateException if stop cannot be confirmed
     */
    void stop();

    /**
     * Finish outstanding reporting and release metrics before thread management.
     * @throws IllegalStateException if shutdown cannot be confirmed
     */
    void shutdown();
}
