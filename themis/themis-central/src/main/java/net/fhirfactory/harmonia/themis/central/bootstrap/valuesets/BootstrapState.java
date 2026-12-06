/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.bootstrap.valuesets;

/** Central bootstrap lifecycle; bootstrap authority is unavailable in OPERATIONAL state. */
public enum BootstrapState {
    BOOTSTRAP,
    RECOVERY,
    OPERATIONAL,
    WITHHELD
}