/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Distinct system-wide restrictions that override ordinary operational readiness. */
public enum ControlState {
    /** No deployment-wide processing restriction is currently recorded. */
    NONE,
    /** Global operational hold; ordinary processing is restricted while control and recovery continue. */
    HOLD_GLOBAL,
    /** Database-independent system halt; only explicitly designated essential work can remain eligible. */
    SYSTEM_HALT
}