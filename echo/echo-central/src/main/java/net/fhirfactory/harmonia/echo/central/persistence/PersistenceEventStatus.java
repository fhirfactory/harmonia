/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Safe active-state view of the outcomes already observed for one admitted event. */
public record PersistenceEventStatus(UUID eventId, long attemptNumber, boolean writing,
                                     Set<DeliveryOutcome> observedOutcomes) {
    /** Copies the finite outcome set so observers cannot mutate active writer state. */
    public PersistenceEventStatus {
        observedOutcomes = Set.copyOf(observedOutcomes);
    }
}