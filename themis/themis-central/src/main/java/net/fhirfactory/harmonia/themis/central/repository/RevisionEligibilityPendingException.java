/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

/** Prevents a later policy commit while the current committed revision awaits mandatory release evidence. */
public final class RevisionEligibilityPendingException extends RuntimeException {
    private final long revisionNumber;

    /** Identifies the committed revision whose outstanding evidence currently blocks further policy progression. */
    public RevisionEligibilityPendingException(long revisionNumber) {
        super("revision " + revisionNumber + " remains committed but ineligible");
        if (revisionNumber < 1) {
            throw new IllegalArgumentException("pending revision number must be positive");
        }
        this.revisionNumber = revisionNumber;
    }

    /** @return committed revision number awaiting eligibility confirmation */
    public long revisionNumber() {
        return revisionNumber;
    }
}