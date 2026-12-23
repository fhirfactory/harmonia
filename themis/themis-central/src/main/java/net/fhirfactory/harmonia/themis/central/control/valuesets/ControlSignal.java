/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.control.valuesets;

/**
 * Existing operational signals Themis may request when authority or evidence is unsafe. The owning Kybernetes
 * control boundary remains responsible for distribution, acknowledgement and release of either signal.
 */
public enum ControlSignal {
    HOLD_GLOBAL,
    SYSTEM_HALT
}