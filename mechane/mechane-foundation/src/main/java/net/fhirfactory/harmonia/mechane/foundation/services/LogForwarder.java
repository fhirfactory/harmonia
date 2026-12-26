/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;

/**
 * Echo forwarding only. The independent privacy-checked Local-Logger outlives all seven stages.
 * Lifecycle calls must be bounded and throw on incomplete work. Shutdown must
 * accommodate partial initialisation. Providers must safeguard outstanding
 * obligations, including durable retention and recovery where required. Throw
 * on unconfirmed completion even when recovery has been arranged.
 */
public interface LogForwarder {
    /**
     * Establish protected forwarding and its instrumentation without taking ownership of Local-Logger.
     * @param configuration resolved local plant settings
     * @throws IllegalStateException if setup cannot be confirmed
     */
    void initialise(ProcessingPlantConfiguration configuration);

    /**
     * Submit a fixed failure event through Echo while forwarding remains available.
     * @param step unconfirmed shutdown obligation, excluding any exception text
     * @throws IllegalStateException when safe admission cannot be confirmed
     */
    void reportShutdownFailure(ShutdownStepEnum step);

    /**
     * Drain and release forwarding at stage 05. Leave Local-Logger active for remaining cleanup.
     * @throws IllegalStateException if shutdown cannot be confirmed
     */
    void shutdown();
}
