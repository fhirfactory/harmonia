/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.audit;

import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
/**
 * Integration port to Kleio's authoritative normal-operation capture boundary. Central calls this after its
 * protected local occurrence journal where policy requires both forms of evidence; a false result means the
 * required authoritative capture is unconfirmed and the governed operation must remain withheld. Local journal
 * custody is not represented as a Kleio AuditEvent.
 */
@FunctionalInterface
public interface MandatoryAuditCapture {
    /**
     * Requests authoritative capture and reports whether durable acceptance was confirmed by Kleio.
     *
     * @param occurrence security-significant occurrence facts to submit through the audit boundary
     * @return {@code true} only when the required authoritative capture is confirmed
     */
    boolean captureConfirmed(Occurrence occurrence);

    /**
     * Reconcile an existing protected journal entry under an independent import grant.
     * An ordinary submission provider has no implicit authority to import. The provider
     * must verify the complete original occurrence against authenticated custody.
     */
    default boolean importConfirmed(Occurrence original) {
        return false;
    }
}
