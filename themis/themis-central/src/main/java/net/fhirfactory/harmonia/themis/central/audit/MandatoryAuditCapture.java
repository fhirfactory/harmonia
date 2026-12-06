/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.audit;


import net.fhirfactory.harmonia.themis.central.journal.Occurrence;

/** Integration port for Kleio's authoritative normal-operation capture boundary. */
@FunctionalInterface
public interface MandatoryAuditCapture {
    /** True only when the required authoritative durable capture was confirmed. */
    boolean captureConfirmed(Occurrence occurrence);
}