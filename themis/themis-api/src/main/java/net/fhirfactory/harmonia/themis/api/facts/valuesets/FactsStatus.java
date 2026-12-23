/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.facts.valuesets;

/**
 * Explicit authority status for a trusted fact lookup. {@link #VERIFIED} establishes the returned facts
 * (including an intentionally empty set), while {@link #UNAVAILABLE} and {@link #INVALID} are distinct
 * non-permit conditions that must not be interpreted as universal or absent requirements.
 */
public enum FactsStatus {
    VERIFIED,
    UNAVAILABLE,
    INVALID
}