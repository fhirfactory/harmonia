/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.journal;

import java.util.List;

/** Protected durable Themis source journal for essential bootstrap and recovery only. */
public interface OccurrenceJournal {
    /** Durably appends an occurrence before reporting success. */
    void append(Occurrence occurrence) throws JournalException;

    /** Replays original source occurrences for later authoritative Kleio reconciliation. */
    List<Occurrence> replay() throws JournalException;
}