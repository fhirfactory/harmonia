/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.operational;

/** Receives payload-free outcome observations without becoming part of Echo's delivery or persistence authority. */
@FunctionalInterface
public interface EchoOperationalObserver {
    EchoOperationalObserver NO_OP = observation -> { };

    /** Receives one already-classified operational outcome; implementations must not log payload or PHI. */
    void observe(EchoOperationalObservation observation);
}