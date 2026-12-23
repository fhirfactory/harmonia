/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.journal;

import java.util.List;
/**
 * Protected durable source journal used only for essential Bootstrap and Recovery evidence. It supports later replay
 * and reconciliation when the authoritative audit system is unavailable; journal custody is not an authoritative
 * Kleio AuditEvent and must never be treated as satisfying that separate capture contract.
 */
public interface OccurrenceJournal {
    /**
     * Persists one occurrence before reporting success; implementations must fail the governed action if durability
     * cannot be confirmed.
     *
     * @param occurrence source occurrence to preserve for reconciliation
     * @throws JournalException if it cannot be durably appended or existing chain integrity fails
     */
    void append(Occurrence occurrence) throws JournalException;

    /** Return exactly the occurrence protected by this append for immediate submission. */
    default Occurrence appendForCapture(Occurrence occurrence) throws JournalException {
        append(occurrence);
        return occurrence;
    }

    /**
     * Replays all verified occurrences in original sequence order for later authoritative reconciliation.
     *
     * @return immutable verified source-occurrence list
     * @throws JournalException if any record or chain authentication check fails
     */
    List<Occurrence> replay() throws JournalException;
}