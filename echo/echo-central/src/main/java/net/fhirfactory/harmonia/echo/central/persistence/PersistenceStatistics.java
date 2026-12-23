/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.util.Map;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Bounded process-local observations that distinguish persistence outcomes from observer or connection-close failures. */
public record PersistenceStatistics(int pendingEvents, int capacityAvailable, Map<DeliveryOutcome, Long> outcomes,
                                    long attemptObserverFailures, long connectionCloseFailures) {
    /** Copies the finite outcome map so callers cannot mutate service counters. */
    public PersistenceStatistics {
        outcomes = Map.copyOf(outcomes);
    }
}