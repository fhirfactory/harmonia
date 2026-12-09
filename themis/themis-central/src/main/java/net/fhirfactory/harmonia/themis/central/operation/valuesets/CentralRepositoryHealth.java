/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.operation.valuesets;

/** Local store health: integrity requests HOLD_GLOBAL, and unavailability requests SYSTEM_HALT. */
public enum CentralRepositoryHealth {
    AVAILABLE,
    INTEGRITY_FAILURE,
    UNAVAILABLE
}