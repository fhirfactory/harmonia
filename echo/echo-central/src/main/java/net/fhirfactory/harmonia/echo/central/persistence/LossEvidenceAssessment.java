/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.Objects;

/** Independent verifier result binding a loss basis and reconciliation watermark to one observation. */
public record LossEvidenceAssessment(LossBasis basis, long reconciledThroughAttemptNumber, Instant verifiedAt) {
    /** Rejects incomplete or negative independent assessment facts. */
    public LossEvidenceAssessment {
        Objects.requireNonNull(basis, "basis");
        Objects.requireNonNull(verifiedAt, "verifiedAt");
        if (reconciledThroughAttemptNumber < 0) {
            throw new IllegalArgumentException("reconciliation watermark must not be negative");
        }
    }
}