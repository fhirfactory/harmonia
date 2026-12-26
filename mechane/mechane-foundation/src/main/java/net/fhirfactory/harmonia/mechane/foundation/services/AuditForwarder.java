/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;

/**
 * Kleio capture boundary. Preserve mandatory evidence independently of plant lifecycle outcomes.
 * Lifecycle calls must be bounded and throw on incomplete work. Shutdown must
 * accommodate partial initialisation. Providers must safeguard outstanding
 * obligations, including durable retention and recovery where required. Throw
 * on unconfirmed completion even when recovery has been arranged.
 */
public interface AuditForwarder {
    /**
     * Establish mandatory capture and instrumentation before operational work.
     * @param configuration resolved local plant settings
     * @throws IllegalStateException if setup cannot be confirmed
     */
    void initialise(ProcessingPlantConfiguration configuration);

    /**
     * Complete mandatory capture at stage 02. Safeguard unresolved evidence and signal any incomplete drain.
     * @throws IllegalStateException if shutdown cannot be confirmed
     */
    void shutdown();
}
