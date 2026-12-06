/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.control;

import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
/**
 * Integration boundary for Kybernetes-owned global hold and system halt requests. Central may request a signal
 * when required evidence or authority is unresolved, but this port neither distributes the signal nor claims
 * that downstream components have received or cleared it.
 */
@FunctionalInterface
public interface ControlSignalSink {
    /**
     * Requests an operational control signal with a bounded non-sensitive reason identifier.
     *
     * @param signal requested global hold or system halt
     * @param reasonCode safe machine-readable reason, without PHI or credentials
     */
    void request(ControlSignal signal, String reasonCode);
}