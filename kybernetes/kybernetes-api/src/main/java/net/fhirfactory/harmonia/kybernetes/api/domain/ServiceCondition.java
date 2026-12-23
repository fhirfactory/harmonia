/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Qualified functional condition of one bounded service domain. */
public enum ServiceCondition {
    /** All members required by this assessed scope are currently evidenced as functional. */
    AVAILABLE,
    /** Some function survives, but capacity is below the expected member set. */
    DEGRADED,
    /** Independent current evidence establishes that no member in scope is functional. */
    UNAVAILABLE,
    /** Evidence does not safely distinguish availability, degradation, or loss. */
    INDETERMINATE
}