/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.valuesets;

/**
 * Bounded diagnostic classifications available to callers. Values describe technical outcomes and intentionally
 * provide no free-form detail field where PHI, credentials or arbitrary exception content could be copied.
 */
public enum LogClassification {
    APPLICATION_EVENT,
    LIFECYCLE,
    DELIVERY_ACCEPTED,
    DELIVERY_PENDING,
    CAPACITY_EXHAUSTED,
    AUTHORIZATION_DENIED,
    UNSAFE_INPUT_SUPPRESSED,
    PERSISTENCE_COMMITTED,
    PERSISTENCE_ROLLED_BACK,
    PERSISTENCE_INDETERMINATE,
    PERMANENT_LOSS_CONFIRMED,
    DEPENDENCY_UNAVAILABLE,
    SHUTDOWN_UNCONFIRMED,
    OPERATIONAL_FAILURE
}