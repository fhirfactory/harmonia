/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.control;

import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
/**
 * Integration boundary for Kybernetes-owned global hold and system halt requests. Central may request a signal
 * when required evidence or authority is unresolved, but this port neither distributes the signal nor claims
 * that downstream components have received or cleared it.
 */
@FunctionalInterface
public interface ControlSignalSink {
    /** Reopen a retained repository probe before assessing local readiness after restart. */
    default java.util.Optional<java.util.UUID> pendingIntegrityProbe() { return java.util.Optional.empty(); }

    /** Reconcile any separately retained repository integrity observation. Failure withholds local readiness. */
    default boolean reconcileIntegrity() { return true; }

    /**
     * Requests an operational control signal with a bounded non-sensitive reason identifier.
     *
     * @param signal requested global hold or system halt
     * @param reasonCode safe machine-readable reason, without PHI or credentials
     */
    void request(ControlSignal signal, String reasonCode);

    /**
     * Retain one identity when a previously requested transition may already be durable.
     * Existing sinks preserve their original delivery contract. Durable sinks must use
     * the operation identifier for idempotent application.
     */
    default void request(java.util.UUID operation, ControlSignal signal, String reasonCode) {
        java.util.Objects.requireNonNull(operation);
        request(signal, reasonCode);
    }
}
