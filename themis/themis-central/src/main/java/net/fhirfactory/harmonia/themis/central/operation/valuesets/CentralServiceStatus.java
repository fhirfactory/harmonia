/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation.valuesets;

/** Kybernetes-aligned lifecycle vocabulary reported by Themis Central without claiming global control authority. */
public enum CentralServiceStatus {
    STARTING,
    STOPPING,
    FAILED,
    OPERATIONAL,
    INDETERMINATE
}