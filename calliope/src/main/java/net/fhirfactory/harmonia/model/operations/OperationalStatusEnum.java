/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

/** Values describing an actor's actual local operational condition. */
public enum OperationalStatusEnum {
    /** The actual condition has not yet been established. */
    UNKNOWN,
    /** Initialisation is in progress or readiness remains under assessment. */
    INITIALISING,
    /** The actor is locally operating as intended. */
    OPERATIONAL,
    /** The actor remains usable with an identified local limitation. */
    DEGRADED,
    /** The actor has encountered a local failure. */
    FAILED,
    /** The actor is completing its termination path. */
    STOPPING,
    /** The actor has completed its termination path. */
    STOPPED
}