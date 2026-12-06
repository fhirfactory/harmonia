/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.facts.valuesets;

/** Explicit fact authority state; VERIFIED with an empty set differs from unavailable. */
public enum FactsStatus {
    VERIFIED,
    UNAVAILABLE,
    INVALID
}