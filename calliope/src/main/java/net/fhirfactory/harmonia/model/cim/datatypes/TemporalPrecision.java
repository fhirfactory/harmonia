/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Describes the granularity retained by a FHIR temporal lexical value. */
public enum TemporalPrecision {
    /** Year component only. */
    YEAR,
    /** Year and month components. */
    MONTH,
    /** Complete calendar date. */
    DAY,
    /** Hour component. */
    HOUR,
    /** Minute component. */
    MINUTE,
    /** Second component. */
    SECOND,
    /** Fractional-second component. */
    FRACTION
}