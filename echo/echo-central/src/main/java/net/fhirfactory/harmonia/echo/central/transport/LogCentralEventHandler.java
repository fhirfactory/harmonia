/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;

/** Central application boundary that validates and accepts one event before an ACK can be produced. */
@FunctionalInterface
public interface LogCentralEventHandler {
    /** Returns true only after Themis, independent privacy checks and bounded Central ownership have succeeded. */
    boolean admit(DeliveryDomain domain, LogEvent event, LogEventSourceAttestation sourceAttestation);
}