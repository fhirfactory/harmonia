/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.policy.valuesets;

/**
 * Explicit classification of a policy boundary so an absent or empty definition cannot accidentally mean
 * universal. Current R1/R2 execution supports {@link #UNIVERSAL}; {@link #CONSTRAINED} is retained as data
 * until its predicate semantics have an authorised implementation.
 */
public enum BoundaryKind {
    UNIVERSAL,
    CONSTRAINED
}