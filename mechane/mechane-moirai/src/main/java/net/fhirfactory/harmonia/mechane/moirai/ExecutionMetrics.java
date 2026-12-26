/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.moirai;

import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutorObservation;
import net.fhirfactory.harmonia.mechane.foundation.services.MetricsBroker;

/**
 * Synchronous admission to the broker's bounded, non-blocking observation interface.
 * Detach shares this monitor so the last interaction completes before broker release.
 * A rejected observation cannot strand work or provoke an implicit execution retry.
 */
final class ExecutionMetrics {
    private MetricsBroker broker;
    private RuntimeException failure;

    ExecutionMetrics(MetricsBroker broker) {
        this.broker = broker;
    }

    /** Initial registration must succeed before execution becomes available. */
    synchronized void register(ExecutorObservation pool) {
        broker.observeExecutor(pool);
    }

    /** Preserve the first admission failure for explicit lifecycle reporting. */
    synchronized void publish(ExecutorObservation pool, ExecutionObservation execution) {
        if (broker == null) return;
        try {
            broker.observeExecutor(pool);
            if (execution != null) broker.observeExecution(execution);
        } catch (RuntimeException unavailable) {
            if (failure == null) failure = unavailable;
        }
    }

    /** Permanently sever admission before surfacing any unconfirmed observations. */
    synchronized void detach() {
        if (broker == null) return;
        broker = null;
        if (failure != null) throw new IllegalStateException("Execution metrics admission failed", failure);
    }
}
