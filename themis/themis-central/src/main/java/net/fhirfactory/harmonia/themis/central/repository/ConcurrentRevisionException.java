/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

/**
 * Optimistic-concurrency conflict indicating that the repository head changed before this candidate could commit.
 * The expected and actual sequence numbers are retained so the caller can reread and reconcile; a blind retry
 * would risk overwriting a concurrent accepted update.
 */
public final class ConcurrentRevisionException extends PolicyRepositoryStoreException {
    private final long expectedRevision;
    private final long actualRevision;

    /**
     * Captures the sequence expected by the candidate and the head observed at commit time.
     *
     * @param expectedRevision revision number supplied for compare-and-set
     * @param actualRevision current repository head when the conflict was detected
     */
    public ConcurrentRevisionException(long expectedRevision, long actualRevision) {
        super("repository head changed before the candidate could commit");
        this.expectedRevision = expectedRevision;
        this.actualRevision = actualRevision;
    }

    /**
     * Returns the revision against which the candidate was prepared.
     *
     * @return caller-supplied expected revision number
     */
    public long expectedRevision() {
        return expectedRevision;
    }

    /**
     * Returns the repository head observed by the transaction that rejected the candidate.
     *
     * @return actual current revision number at conflict detection
     */
    public long actualRevision() {
        return actualRevision;
    }
}