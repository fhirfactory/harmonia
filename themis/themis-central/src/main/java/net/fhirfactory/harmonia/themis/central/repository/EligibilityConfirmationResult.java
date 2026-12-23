/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

/** Durable result of the one-way COMMITTED-to-ELIGIBLE transition. */
public enum EligibilityConfirmationResult {
    CONFIRMED,
    ALREADY_CONFIRMED
}