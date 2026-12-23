/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Result of reconciling current qualified state against an effective operational target. */
public enum SystemReadiness {
    /** No target revision has been activated for reconciliation. */
    NO_TARGET,
    /** The activated target is not currently fully satisfied. */
    STARTING,
    /** Every declared target requirement is currently satisfied by qualified authoritative evidence. */
    OPERATIONAL,
    /** Current evidence establishes that one or more declared requirements cannot be satisfied. */
    NOT_OPERATIONAL,
    /** Missing, stale, conflicting, or non-authoritative evidence prevents a safe readiness conclusion. */
    INDETERMINATE
}