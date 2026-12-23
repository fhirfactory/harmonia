/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.valuesets;

/**
 * Distinct observations along Logging delivery and persistence. In particular, acceptance, commit, rollback,
 * uncertainty and confirmed loss are not interchangeable results.
 */
public enum DeliveryOutcome {
    ACCEPTED,
    PENDING,
    COMMITTED,
    ROLLED_BACK,
    INDETERMINATE,
    CONFIRMED_LOSS,
    UNCONFIRMED
}