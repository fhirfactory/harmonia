/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap.valuesets;

/**
 * Explicit Central lifecycle state controlling access to restricted Bootstrap and Recovery operations. Bootstrap
 * authority is unavailable in OPERATIONAL state; WITHHELD represents a fail-closed condition that requires an
 * independently governed recovery path rather than automatic restart into bootstrap privileges.
 */
public enum BootstrapState {
    BOOTSTRAP,
    RECOVERY,
    OPERATIONAL,
    WITHHELD
}