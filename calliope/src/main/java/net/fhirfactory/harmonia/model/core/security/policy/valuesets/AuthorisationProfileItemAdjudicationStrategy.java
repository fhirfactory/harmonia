/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy.valuesets;

/**
 * Closed strategy vocabulary for interpreting one complete profile item. R1/R2 executes additive
 * privilege granting; scoped blocking remains representable for governed content but is explicitly
 * unsupported and must not be reinterpreted as a grant by default.
 */
public enum AuthorisationProfileItemAdjudicationStrategy {
    ADDITIVE_PRIVILEGE_GRANTING,
    SCOPED_PRIVILEGE_BLOCKING
}