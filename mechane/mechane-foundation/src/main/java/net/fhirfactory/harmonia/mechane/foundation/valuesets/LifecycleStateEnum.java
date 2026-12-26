/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.valuesets;

/** Common execution phases, independent of the component's assessed operational health. */
public enum LifecycleStateEnum {
    /** No initialisation has completed. */
    UNINITIALISED,
    /** Identity established, configuration and resources being installed. */
    INITIALISING,
    /** Initialisation complete, eligible for first start. */
    INITIALISED,
    /** Acquiring active processing resources. */
    STARTING,
    /** Start completed, subject to separate operational checks. */
    STARTED,
    /** Quiescing processing. */
    STOPPING,
    /** Quiescent and eligible for replacement configuration or restart. */
    STOPPED,
    /** Releasing lifetime resources. */
    SHUTTING_DOWN,
    /** Lifetime ended successfully. */
    SHUTDOWN,
    /** Lifecycle failure, normal work prohibited. */
    FAILED
}
