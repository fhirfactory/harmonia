/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.policy.valuesets;

/** Strategies represented by policy content; only additive granting executes in R1/R2. */
public enum AuthorisationProfileItemAdjudicationStrategy {
    ADDITIVE_PRIVILEGE_GRANTING,
    SCOPED_PRIVILEGE_BLOCKING
}