/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/**
 * Overall service status computed from target readiness and required essential-service assessments, distinct from
 * Current-State, Operational-Target-State and processing permission. The current assessor does not inspect the
 * {@link SynkrisisAssessment#controlState()} carried with target readiness, so {@link #OPERATIONAL} can coexist with
 * a global control restriction. This status is not a host processing grant.
 */
public enum OperationalStatus {
    /** No effective operational target is available for assessment. */
    NO_TARGET,
    /** Target requirements are not yet all satisfied, but no confirmed service loss is established. */
    STARTING,
    /** The complete effective target is currently satisfied under authoritative, qualified evidence. */
    OPERATIONAL,
    /** Required service function is impaired while sufficient function survives. */
    DEGRADED,
    /** Synkrisis target readiness is currently not operational after service evidence checks. */
    NOT_OPERATIONAL,
    /** Qualified evidence establishes loss of the relevant logical service, not merely one member or vantage point. */
    DOWN,
    /** Available evidence cannot establish a safe aggregate status. */
    INDETERMINATE
}