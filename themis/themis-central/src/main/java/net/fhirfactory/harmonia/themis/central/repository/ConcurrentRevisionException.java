/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

/** Optimistic revision mismatch; caller must reread and reconcile before retrying. */
public final class ConcurrentRevisionException extends PolicyRepositoryStoreException {
    private final long expectedRevision;
    private final long actualRevision;

    public ConcurrentRevisionException(long expectedRevision, long actualRevision) {
        super("repository head changed before the candidate could commit");
        this.expectedRevision = expectedRevision;
        this.actualRevision = actualRevision;
    }

    public long expectedRevision() {
        return expectedRevision;
    }

    public long actualRevision() {
        return actualRevision;
    }
}