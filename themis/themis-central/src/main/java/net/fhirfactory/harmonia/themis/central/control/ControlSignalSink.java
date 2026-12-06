/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.control;


import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;

/** Integration boundary for Kybernetes-owned global hold and system halt signals. */
@FunctionalInterface
public interface ControlSignalSink {
    /** Requests an operational control signal without claiming Kybernetes distribution or clearance. */
    void request(ControlSignal signal, String reasonCode);
}