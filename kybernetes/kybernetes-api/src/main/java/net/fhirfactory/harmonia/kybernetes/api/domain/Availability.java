/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Operational availability reported for one currently observed software-component instance. */
public enum Availability {
    /** Fresh evidence establishes that this instance can provide the observed capability. */
    AVAILABLE,
    /** Fresh evidence establishes that this instance cannot provide the observed capability. */
    UNAVAILABLE,
    /** The source cannot establish either functional or unavailable status. */
    UNKNOWN
}