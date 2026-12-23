/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** Bounded per-event in-memory responsibility state shared by the Central admission queue and writer workers. */
final class PendingWrite {
    final LogEvent event;
    final LogEventSourceAttestation sourceAttestation;
    boolean processing;
    boolean terminal;
    boolean released;
    private final EnumSet<DeliveryOutcome> observedOutcomes = EnumSet.of(DeliveryOutcome.PENDING);
    private long attempts;
    private DeliveryOutcome latestOutcome = DeliveryOutcome.PENDING;
    private Instant latestObservedAt;

    /** Creates the active state for an event already admitted under bounded capacity. */
    PendingWrite(LogEvent event, LogEventSourceAttestation sourceAttestation) {
        this.event = event;
        this.sourceAttestation = sourceAttestation;
    }

    /** Records a separate event/transaction result without rewriting earlier uncertainty. */
    synchronized PersistenceAttempt record(UUID attemptId, DeliveryOutcome outcome, Instant at) {
        attempts = Math.incrementExact(attempts);
        observedOutcomes.add(outcome);
        latestOutcome = outcome;
        latestObservedAt = at;
        return new PersistenceAttempt(attemptId, event.eventId(), attempts, outcome, at);
    }

    /** Returns the latest completed attempt time, if this responsibility has reached the persistence boundary. */
    synchronized Optional<Instant> latestObservedAt() {
        return Optional.ofNullable(latestObservedAt);
    }

    /** Returns an immutable active status snapshot. */
    synchronized PersistenceEventStatus snapshot() {
        return new PersistenceEventStatus(event.eventId(), event.originatingNodeId(), attempts, processing,
                latestOutcome, observedOutcomes);
    }
}