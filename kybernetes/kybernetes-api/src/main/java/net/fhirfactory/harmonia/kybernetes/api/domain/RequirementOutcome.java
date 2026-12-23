/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Reconciliation outcome for one administrator-declared component requirement. */
public enum RequirementOutcome {
    /** Fresh, verified instances satisfy the declared minimum for this capability. */
    SATISFIED,
    /** No matching registered instance is present in the qualified Current-State. */
    MISSING,
    /** Matching instances are observed, but their required function is unavailable. */
    UNAVAILABLE,
    /** Some function is available, but fewer instances qualify than the declared minimum. */
    INSUFFICIENT,
    /** Evidence exists but is stale, conflicting, or otherwise not qualified to satisfy the requirement. */
    UNVERIFIED
}