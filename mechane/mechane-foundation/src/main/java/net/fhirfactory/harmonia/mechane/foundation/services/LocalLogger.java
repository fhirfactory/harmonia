/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;

/**
 * Independent privacy-checked Local-Logger admission, kept alive by the host until
 * plant destruction completes. Never depends on Echo forwarding or managed threads.
 */
public interface LocalLogger {
    /**
     * Check the local sink before acquiring resources that need final diagnostics.
     * @throws IllegalStateException when safe local admission is unavailable
     */
    void requireAvailable();

    /**
     * Emit a fixed failure event without exception text, payloads or diagnostic context.
     * @param step unconfirmed shutdown obligation
     * @throws IllegalStateException when local admission cannot be confirmed
     */
    void reportShutdownFailure(ShutdownStepEnum step);
}
