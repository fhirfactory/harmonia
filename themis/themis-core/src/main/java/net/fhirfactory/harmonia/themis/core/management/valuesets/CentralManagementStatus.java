/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.management.valuesets;

/** Local Central lifecycle classifications aligned with the established Kybernetes status vocabulary. */
public enum CentralManagementStatus {
    STARTING,
    STOPPING,
    FAILED,
    OPERATIONAL,
    INDETERMINATE
}