/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

/** One independent operational channel that reports a qualified permanent-loss record. */
@FunctionalInterface
public interface LossReportChannel {
    /** Returns true only when the PHI-safe report was emitted through this channel. */
    boolean emit(LossReport report);
}