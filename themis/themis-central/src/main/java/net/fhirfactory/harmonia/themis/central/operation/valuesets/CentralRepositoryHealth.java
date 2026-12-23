/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation.valuesets;

/** Local authority observations remain distinct; only proven corruption or confirmed pair loss request control action. */
public enum CentralRepositoryHealth {
    AVAILABLE,
    INTEGRITY_FAILURE,
    UNAVAILABLE,
    NO_ELIGIBLE_REVISION,
    HA_PAIR_LOST
}