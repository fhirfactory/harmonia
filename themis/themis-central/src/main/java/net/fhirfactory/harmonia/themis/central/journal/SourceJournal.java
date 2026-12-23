/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.journal;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Stamps a local occurrence once at the protected custody boundary. A restart,
 * importer or replacement node cannot relabel earlier occurrences. Replay
 * verifies the entire underlying chain before returning any source evidence.
 */
public final class SourceJournal implements OccurrenceJournal {
    /** The host resolves the exact instance from protected deployment configuration. */
    public interface Identity {
        /** Throw if the configured node does not correspond to this authenticated instance. */
        SoftwareComponentInstanceReference authenticatedOrigin(String node);
    }

    private final FileOccurrenceJournal custody;
    private final SoftwareComponentInstanceReference origin;
    private final Clock clock;

    /** The caller supplies a trusted local identity independently of any subject actor. */
    public SourceJournal(FileOccurrenceJournal custody, SoftwareComponentInstanceReference origin, Clock clock) {
        this.custody = Objects.requireNonNull(custody);
        this.origin = Objects.requireNonNull(origin);
        this.clock = Objects.requireNonNull(clock);
    }

    /** Assign protected source attribution even when the caller needs no immediate result. */
    @Override
    public void append(Occurrence occurrence) throws JournalException {
        appendForCapture(occurrence);
    }

    /** Never let a caller assign its own protected origin or original observation time. */
    @Override
    public Occurrence appendForCapture(Occurrence occurrence) throws JournalException {
        if (occurrence.origin() != null) {
            throw new JournalException("Journal source cannot be reassigned");
        }
        var stamped = new Occurrence(occurrence.occurrenceId(), occurrence.originalTime(),
                occurrence.actorIdentity(), occurrence.context(), occurrence.outcomeCode(), origin, clock.instant());
        custody.append(stamped);
        return stamped;
    }

    /** Legacy entries remain unattributed. No fallback to the identity of this reader is permitted. */
    @Override
    public List<Occurrence> replay() throws JournalException {
        return custody.replay();
    }
}
