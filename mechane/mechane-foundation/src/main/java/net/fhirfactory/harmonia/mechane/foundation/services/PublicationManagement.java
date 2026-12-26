/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;

/**
 * Functional publication participation.
 * The Mesh controller owns all infrastructure.
 * Lifecycle calls must be bounded and throw on incomplete work. Shutdown must
 * accommodate partial initialisation. Providers must safeguard outstanding
 * obligations, including durable retention and recovery where required. Throw
 * on unconfirmed completion even when recovery has been arranged.
 */
public interface PublicationManagement {
    /**
     * Prepare publication and its instrumentation without admitting application traffic.
     * @param configuration resolved local plant settings
     * @throws IllegalStateException if setup cannot be confirmed
     */
    void initialise(ProcessingPlantConfiguration configuration);

    /**
     * Enable configured publication with active instrumentation.
     * @throws IllegalStateException if start cannot be confirmed
     */
    void start();

    /**
     * Quiesce publication while retaining restart resources.
     * @throws IllegalStateException if stop cannot be confirmed
     */
    void stop();

    /**
     * Release publication at stage 07 without Moirai executors or Echo forwarding.
     * @throws IllegalStateException if shutdown cannot be confirmed
     */
    void shutdown();
}
