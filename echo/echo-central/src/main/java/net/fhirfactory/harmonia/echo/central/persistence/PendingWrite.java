/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.EnumSet;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Bounded per-event in-memory responsibility state shared by the Central admission queue and writer workers. */
final class PendingWrite {
    final LogEvent event;
    boolean processing;
    boolean terminal;
    private final EnumSet<DeliveryOutcome> observedOutcomes = EnumSet.of(DeliveryOutcome.PENDING);
    private long attempts;

    /** Creates the active state for an event already admitted under bounded capacity. */
    PendingWrite(LogEvent event) {
        this.event = event;
    }

    /** Records a separate event/transaction result without rewriting earlier uncertainty. */
    synchronized PersistenceAttempt record(UUID attemptId, DeliveryOutcome outcome, Instant at) {
        attempts = Math.incrementExact(attempts);
        observedOutcomes.add(outcome);
        return new PersistenceAttempt(attemptId, event.eventId(), attempts, outcome, at);
    }

    /** Returns an immutable active status snapshot. */
    synchronized PersistenceEventStatus snapshot() {
        return new PersistenceEventStatus(event.eventId(), attempts, processing, observedOutcomes);
    }
}