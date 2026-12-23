/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.util.Optional;

/** Trusted recovery boundary that distinguishes permanent loss evidence from recoverable or uncertain states. */
@FunctionalInterface
public interface LossEvidenceVerifier {
    /** Returns independently verified basis and the highest attempt number whose outcome was reconciled. */
    Optional<LossEvidenceAssessment> assess(LossEvidence evidence, PersistenceEventStatus currentState);
}