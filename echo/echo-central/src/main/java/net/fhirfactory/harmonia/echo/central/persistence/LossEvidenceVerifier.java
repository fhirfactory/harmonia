/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.persistence;

/** Trusted recovery boundary that positively establishes irrecoverability before any event can be released as lost. */
@FunctionalInterface
public interface LossEvidenceVerifier {
    /** Returns true only when the supplied evidence independently establishes permanent unrecoverability. */
    boolean confirmsPermanentLoss(LossEvidence evidence);
}