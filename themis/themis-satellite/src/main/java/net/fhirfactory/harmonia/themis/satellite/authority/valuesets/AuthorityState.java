/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite.authority.valuesets;

/**
 * Satellite-local authority lifecycle. Only {@link #OPERATIONAL} permits policy evaluation; registration alone is
 * insufficient, and blocked state requires a fresh, verified matching heartbeat and complete snapshot before use.
 */
public enum AuthorityState {
    UNREGISTERED,
    BLOCKED,
    OPERATIONAL
}