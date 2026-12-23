/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

/** Closed bases returned by the independent recovery witness; only verified absence of recoverable copies permits loss. */
public enum LossBasis {
    VERIFIED_NO_RECOVERABLE_COPY,
    RECOVERABLE_COPY_PRESENT,
    RETRY_EXHAUSTION,
    TEMPORARY_INFRASTRUCTURE_IMPAIRMENT,
    MISSING_ROW_ONLY,
    INDETERMINATE_UNRECONCILED
}