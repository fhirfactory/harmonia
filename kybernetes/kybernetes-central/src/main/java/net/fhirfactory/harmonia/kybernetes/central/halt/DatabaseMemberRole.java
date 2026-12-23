/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

/** Observed PostgreSQL member role from a qualified live probe. */
public enum DatabaseMemberRole {
    /** Probe identified a writable primary. */
    PRIMARY,
    /** Probe identified a readable standby. */
    STANDBY,
    /** Member is fenced from writer use. */
    FENCED,
    /** Probe could not establish a safe role. */
    UNKNOWN
}