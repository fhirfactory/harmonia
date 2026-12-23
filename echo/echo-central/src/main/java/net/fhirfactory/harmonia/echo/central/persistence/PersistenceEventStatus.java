/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Safe active-state view of the outcomes already observed for one admitted event. */
public record PersistenceEventStatus(UUID eventId, UUID originatingNodeId, long attemptNumber, boolean writing,
                                     DeliveryOutcome latestOutcome, Set<DeliveryOutcome> observedOutcomes) {
    /** Copies the finite outcome set so observers cannot mutate active writer state. */
    public PersistenceEventStatus {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(originatingNodeId, "originatingNodeId");
        Objects.requireNonNull(latestOutcome, "latestOutcome");
        observedOutcomes = Set.copyOf(observedOutcomes);
        if (eventId.version() != 4 || originatingNodeId.version() != 4 || attemptNumber < 0) {
            throw new IllegalArgumentException("persistence status identity or attempt number is invalid");
        }
    }
}