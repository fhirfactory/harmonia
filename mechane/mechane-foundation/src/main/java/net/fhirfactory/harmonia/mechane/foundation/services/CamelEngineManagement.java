/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;

/**
 * Owns one shared CamelContext per plant. Route owners supply definitions through this capability.
 * Lifecycle calls must be bounded and throw on incomplete work. Shutdown must
 * accommodate partial initialisation. Providers must safeguard outstanding
 * obligations, including durable retention and recovery where required. Throw
 * on unconfirmed completion even when recovery has been arranged.
 * @param <R> route representation selected by the engine binding
 */
public interface CamelEngineManagement<R> {
    /**
     * Establish and configure the context, instrumentation and metric definitions. Accept routes without processing.
     * @param configuration resolved local plant settings
     * @throws IllegalStateException if setup cannot be confirmed
     */
    void initialise(ProcessingPlantConfiguration configuration);

    /**
     * Registers a route owned by a contained component on the shared prepared engine.
     * @param definition provider-compatible route definition
     * @throws IllegalStateException when registration cannot be confirmed
     */
    void registerRoute(R definition);

    /**
     * Activate instrumentation on every registered route before admitting traffic.
     * @throws IllegalStateException if activation cannot be confirmed
     */
    void activateRouteInstrumentation();

    /**
     * Start the shared engine only after verifying instrumentation for all registered routes.
     * @throws IllegalStateException if start cannot be confirmed
     */
    void start();

    /**
     * Quiesce processing and retain the context and registered definitions for restart.
     * @throws IllegalStateException if stop cannot be confirmed
     */
    void stop();

    /**
     * Release the shared engine at stage 03 without depending on new Kleio capture.
     * @throws IllegalStateException if shutdown cannot be confirmed
     */
    void shutdown();
}
